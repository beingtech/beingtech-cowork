package org.beingtech.cowork.server.handler;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.beingtech.cowork.registry.AgentDefinition;
import org.beingtech.cowork.registry.AgentRegistry;
import org.beingtech.cowork.server.JsonMapper;
import com.google.adk.events.Event;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Notification;
import io.reactivex.rxjava3.core.Single;
import org.beingtech.cowork.service.AgentExecutionService;
import org.eclipse.jetty.io.Content;
import org.eclipse.jetty.server.Handler;
import org.eclipse.jetty.server.Request;
import org.eclipse.jetty.server.Response;
import org.eclipse.jetty.util.Callback;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Singleton
public class AgentHandler extends Handler.Abstract {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(AgentHandler.class);

    private static final String PATH_PREFIX = "/api/agents/";
    private static final String CHAT_SUFFIX = "/chat";

    // Temporary identity until authentication is implemented.
    private static final String USER_ID = "browser-user";

    private final AgentRegistry agentRegistry;
    private final AgentExecutionService executionService;
    private final JsonMapper jsonMapper;

    @Inject
    public AgentHandler(
            AgentRegistry agentRegistry,
            AgentExecutionService executionService,
            JsonMapper jsonMapper) {

        this.agentRegistry = agentRegistry;
        this.executionService = executionService;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public boolean handle(
            Request request,
            Response response,
            Callback callback) throws Exception {

        String path = request.getHttpURI().getPath();

        boolean chatRequest = path.endsWith(CHAT_SUFFIX);

        String agentId = chatRequest
                ? path.substring(
                PATH_PREFIX.length(),
                path.length() - CHAT_SUFFIX.length())
                : path.substring(PATH_PREFIX.length());

        // Reject malformed paths.
        if (agentId.isBlank()
                || agentId.contains("/")
                || agentId.contains("\\")) {
            return writeResponse(
                    response, callback, 404, "Agent Not Found");
        }

        // Verify that the agent exists.
        AgentDefinition agent;

        try {
            agent = agentRegistry.getAgent(agentId);
        } catch (IllegalArgumentException e) {
            return writeResponse(
                    response, callback, 404, "Agent Not Found");
        }

        if (chatRequest) {
            if (!"POST".equals(request.getMethod())) {
                response.getHeaders().put("Allow", "POST");
                return writeResponse(
                        response, callback, 405, "Method Not Allowed");
            }

            return handleChat(request, response, callback, agentId);
        }

        if (!"GET".equals(request.getMethod())) {
            response.getHeaders().put("Allow", "GET");
            return writeResponse(
                    response, callback, 405, "Method Not Allowed");
        }

        return handleDetails(response, callback, agent);
    }

    private boolean handleDetails(
            Response response,
            Callback callback,
            AgentDefinition agent) {

        String json = jsonMapper.write(agent);

        response.setStatus(200);
        response.getHeaders().put("Content-Type", "application/json");

        Content.Sink.write(response, true, json, callback);

        return true;
    }

    private boolean handleChat(
            Request request,
            Response response,
            Callback callback,
            String agentId) throws Exception {

        String requestBody =
                Content.Source.asString(request, StandardCharsets.UTF_8);

        Map<?, ?> payload;

        try {
            payload = jsonMapper.read(requestBody, Map.class);
        } catch (IllegalArgumentException e) {
            return writeResponse(
                    response, callback, 400, "Invalid JSON");
        }

        Object messageValue = payload == null
                ? null
                : payload.get("message");

        if (!(messageValue instanceof String message)
                || message.isBlank()) {

            return writeResponse(
                    response, callback, 400, "Message is required");
        }

        response.setStatus(200);
        response.getHeaders().put(
                "Content-Type", "text/event-stream; charset=utf-8");
        response.getHeaders().put("Cache-Control", "no-cache");
        response.getHeaders().put("X-Accel-Buffering", "no");

        Flowable<Event> events = Flowable.defer(
                () -> executionService.execute(
                        USER_ID, agentId, message));

        events
                .materialize()
                .takeUntil((Notification<Event> notification) ->
                        notification.isOnError())
                .concatMapSingle(notification ->
                        writeNotification(
                                new SseNotification(response, notification)))
                .ignoreElements()
                .subscribe(
                        callback::succeeded,
                        callback::failed);
        return true;
    }

    private record SseNotification(
            Response response,
            Notification<Event> notification) {
    }

    private Single<Boolean> writeNotification(
            SseNotification sseNotification) {

        Response response = sseNotification.response();
        Notification<Event> notification = sseNotification.notification();

        if (notification.isOnNext()) {
            Event event = notification.getValue();

            List<String> toolCalls = event.functionCalls()
                    .stream()
                    .map(call -> call.name().orElse(null))
                    .filter(Objects::nonNull)
                    .toList();

            boolean isToolEvent =
                    !event.functionCalls().isEmpty()
                            || !event.functionResponses().isEmpty();

            Map<String, Object> eventData = Map.of(
                    "author", event.author(),
                    "text", isToolEvent ? "" : event.stringifyContent(),
                    "partial", event.partial().orElse(false),
                    "turnComplete", event.turnComplete().orElse(false),
                    "toolCalls", toolCalls
            );

            return writeSse(
                    response,
                    "adk-event",
                    jsonMapper.write(eventData),
                    false);
        }

        if (notification.isOnError()) {
            LOGGER.error(
                    "Agent execution failed",
                    notification.getError());

            return writeSse(
                    response,
                    "error",
                    "{\"message\":\"Agent execution failed\"}",
                    true);
        }

        return writeSse(
                response,
                "complete",
                "{}",
                true);
    }

    private Single<Boolean> writeSse(
            Response response,
            String eventName,
            String data,
            boolean last) {

        String frame = "event: " + eventName
                + "\ndata: " + data + "\n\n";

        return Single.create(emitter ->
                Content.Sink.write(
                        response,
                        last,
                        frame,
                        new Callback() {
                            @Override
                            public void succeeded() {
                                emitter.onSuccess(Boolean.TRUE);
                            }

                            @Override
                            public void failed(Throwable failure) {
                                emitter.onError(failure);
                            }
                        }));
    }

    private boolean writeResponse(
            Response response,
            Callback callback,
            int status,
            String message) {

        response.setStatus(status);
        response.getHeaders().put(
                "Content-Type", "text/plain; charset=utf-8");

        Content.Sink.write(response, true, message, callback);

        return true;
    }
}