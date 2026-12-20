
package org.beingtech.cowork.server;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.beingtech.cowork.config.AppConfig;
import org.beingtech.cowork.server.handler.AgentHandler;
import org.beingtech.cowork.server.handler.AgentListHandler;
import org.beingtech.cowork.server.handler.HealthHandler;
import org.eclipse.jetty.http.pathmap.PathSpec;
import org.eclipse.jetty.server.Handler;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.eclipse.jetty.server.handler.PathMappingsHandler;
import org.eclipse.jetty.server.handler.ResourceHandler;
import org.eclipse.jetty.util.resource.ResourceFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Singleton
public class HttpServer {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(HttpServer.class);

    private final Server server;

    @Inject
    public HttpServer(
            AppConfig appConfig,
            HealthHandler healthHandler, AgentListHandler agentListHandler, AgentHandler agentHandler) {

        String host = appConfig.getHttpServerHost();
        int port = appConfig.getHttpServerPort();

        server = new Server();

        ServerConnector connector = new ServerConnector(server);
        connector.setHost(host);
        connector.setPort(port);

        server.addConnector(connector);

        PathMappingsHandler pathMappings = new PathMappingsHandler();

        pathMappings.addMapping(
                PathSpec.from("/api/health"),
                healthHandler);

        pathMappings.addMapping(
                PathSpec.from("/api/agents"),
                agentListHandler);

        pathMappings.addMapping(
                PathSpec.from("/api/agents/*"),
                agentHandler);

        pathMappings.addMapping(
                PathSpec.from("/*"), createWebHandler());

        server.setHandler(pathMappings);

        LOGGER.info("HTTP Server configured on {}:{}", host, port);
    }

    private Handler createWebHandler() {

        ResourceHandler resourceHandler = new ResourceHandler();

        resourceHandler.setBaseResource(
                ResourceFactory.of(resourceHandler)
                        .newClassLoaderResource("web/"));

        resourceHandler.setWelcomeFiles(List.of("index.html"));
        resourceHandler.setDirAllowed(false);

        ResourceHandler.ResourceContext resourceContext =
                new ResourceHandler.ResourceContext();

        resourceContext.setContextPath("/");
        resourceContext.setHandler(resourceHandler);

        return resourceContext;
    }

    public void start() {
        try {
            server.start();
            LOGGER.info("HTTP Server started successfully");
        } catch (Exception e) {
            LOGGER.error("Failed to start HTTP Server", e);
            throw new IllegalStateException(
                    "Unable to start HTTP Server", e);
        }
    }

    public void stop() {
        try {
            server.stop();
            LOGGER.info("HTTP Server stopped");
        } catch (Exception e) {
            LOGGER.error("Failed to stop HTTP Server", e);
            throw new IllegalStateException(
                    "Unable to stop HTTP Server", e);
        }
    }
}
