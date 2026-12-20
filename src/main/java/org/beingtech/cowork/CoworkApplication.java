
package org.beingtech.cowork;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import org.beingtech.cowork.chat.ChatSession;
import org.beingtech.cowork.config.AppConfig;
import org.beingtech.cowork.config.ApplicationMode;
import org.beingtech.cowork.server.HttpServer;
import org.beingtech.cowork.service.AgentExecutionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Singleton
public class CoworkApplication {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(CoworkApplication.class);

    private final AppConfig appConfig;
    private final Provider<ChatSession> chatSessionProvider;
    private Provider<HttpServer> httpServerProvider;
    private final Provider<AgentExecutionService> agentExecutionServiceProvider;

    @Inject
    public CoworkApplication(
            AppConfig appConfig,
            Provider<ChatSession> chatSessionProvider,
            Provider<AgentExecutionService> agentExecutionServiceProvider,
            Provider<HttpServer> httpServerProvider) {

        this.appConfig = appConfig;
        this.chatSessionProvider = chatSessionProvider;
        this.agentExecutionServiceProvider = agentExecutionServiceProvider;
        this.httpServerProvider = httpServerProvider;
    }

    public void start() {

        LOGGER.info("Starting {}", appConfig.getApplicationName());
        LOGGER.info("LLM Model : {}", appConfig.getLlmModel());

        if (appConfig.getLlmApiKey().isPresent()) {
            LOGGER.info("LLM API Key : Configured");
        } else {
            LOGGER.warn("LLM API Key : Not configured");
        }

        ApplicationMode mode = appConfig.getApplicationMode();

        LOGGER.info("Application Mode : {}", mode);

        switch (mode) {
            case CLI -> startCliMode();
            case BROWSER -> startBrowserMode();
        }
    }

    private void startCliMode() {
        LOGGER.info("Starting CLI application");
        chatSessionProvider.get().start();
    }

    private void startBrowserMode() {
        LOGGER.info("Starting Browser application");

        agentExecutionServiceProvider.get();
        httpServerProvider.get().start();

        LOGGER.info("Agent execution service initialized");
        LOGGER.info("Browser server integration is pending");
    }
}
