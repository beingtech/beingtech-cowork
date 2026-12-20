package org.beingtech.cowork.server.handler;


import com.google.inject.Singleton;
import org.beingtech.cowork.registry.AgentDefinition;
import org.beingtech.cowork.registry.AgentRegistry;
import org.beingtech.cowork.server.JsonMapper;

import com.google.inject.Inject;
import org.eclipse.jetty.io.Content;
import org.eclipse.jetty.server.Handler;
import org.eclipse.jetty.server.Request;
import org.eclipse.jetty.server.Response;
import org.eclipse.jetty.util.Callback;

import java.util.List;
import java.util.Map;


@Singleton
public class AgentListHandler extends Handler.Abstract.NonBlocking {

    private final AgentRegistry agentRegistry;
    private final JsonMapper jsonMapper;

    @Inject
    public AgentListHandler(
            AgentRegistry agentRegistry,
            JsonMapper jsonMapper) {
        this.agentRegistry = agentRegistry;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public boolean handle(Request request, Response response, Callback callback)
            throws Exception {

        if (!request.getMethod().equals("GET")) {
            response.setStatus(405);
            response.getHeaders().put("Allow", "GET");
            Content.Sink.write(
                    response,
                    true,
                    "Method Not Allowed",
                    callback);
            return true;
        }

        List<AgentDefinition> agents = agentRegistry.getAllAgents();

        String json = jsonMapper.write(Map.of("agents", agents));

        response.setStatus(200);
        response.getHeaders().put("Content-Type", "application/json");

        Content.Sink.write(response, true, json, callback);

        return true;
    }
}