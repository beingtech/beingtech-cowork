
package org.beingtech.cowork.service;

import com.google.adk.events.Event;
import com.google.adk.runner.Runner;
import com.google.adk.sessions.BaseSessionService;
import com.google.adk.sessions.Session;
import com.google.genai.types.Content;
import com.google.genai.types.Part;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import org.beingtech.cowork.config.AppConfig;
import org.beingtech.cowork.plugin.AdkTracingPlugin;
import org.beingtech.cowork.registry.AgentDefinition;
import org.beingtech.cowork.registry.AgentRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@Singleton
public class AgentExecutionService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(AgentExecutionService.class);

    private final Map<String, Runner> runners;
    private final BaseSessionService sessionService;
    private final AppConfig appConfig;

    @Inject
    public AgentExecutionService(
            AgentRegistry agentRegistry,
            BaseSessionService sessionService,
            AppConfig appConfig,
            AdkTracingPlugin adkTracingPlugin) {

        this.sessionService = sessionService;
        this.appConfig = appConfig;

        Map<String, Runner> runnerMap = new LinkedHashMap<>();

        for (AgentDefinition definition : agentRegistry.getAllAgents()) {

            Runner runner = Runner.builder()
                    .agent(definition.agent())
                    .appName(appConfig.getApplicationName())
                    .sessionService(sessionService)
                    .plugins(adkTracingPlugin)
                    .build();

            runnerMap.put(definition.id(), runner);

            LOGGER.info("Initialized Runner for agent: {} ({})",
                    definition.name(), definition.id());
        }

        this.runners = Collections.unmodifiableMap(runnerMap);
    }

    public Runner getRunner(String agentId) {
        Runner runner = runners.get(agentId);

        if (runner == null) {
            throw new IllegalArgumentException(
                    "No Runner registered for agent: " + agentId);
        }

        return runner;
    }

    public Single<Session> getOrCreateSession(
            String userId,
            String agentId) {

        getRunner(agentId);

        String sessionId = createSessionId(agentId);
        String appName = appConfig.getApplicationName();

        return sessionService
                .getSession(appName, userId, sessionId, Optional.empty())
                .switchIfEmpty(
                        sessionService
                                .createSession(appName, userId, null, sessionId)
                                .toMaybe()
                )
                .toSingle();
    }

    private String createSessionId(String agentId) {
        return "agent-" + agentId;
    }

    public Flowable<Event> execute(
            String userId,
            String agentId,
            String message) {

        Runner runner = getRunner(agentId);

        Content userMessage = Content.fromParts(
                Part.fromText(message));

        LOGGER.info("Executing agent: {}, user: {}",
                agentId, userId);

        return getOrCreateSession(userId, agentId)
                .flatMapPublisher(session ->
                        runner.runAsync(
                                session.sessionKey(),
                                userMessage));
    }

    public Completable close() {
        LOGGER.info("Closing {} agent runners", runners.size());

        return Completable.mergeDelayError(
                runners.values().stream()
                        .map(Runner::close)
                        .toList()
        );
    }
}
