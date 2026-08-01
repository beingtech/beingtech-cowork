package org.beingtech.cowork;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.beingtech.cowork.chat.ChatSession;
import org.beingtech.cowork.config.AppConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Singleton
public class CoworkApplication {
    private static final Logger LOGGER = LoggerFactory.getLogger(CoworkApplication.class);
    private final AppConfig appConfig;
    private final ChatSession chatSession;
    @Inject
    public CoworkApplication(AppConfig appConfig, ChatSession chatSession) {
        this.appConfig = appConfig;
        this.chatSession = chatSession;
    }

    public void start() {
        LOGGER.info("Starting {}", appConfig.getApplicationName());
        LOGGER.info("LLM Model : {}", appConfig.getLlmModel());
        if (appConfig.getLlmApiKey().isPresent()) {
            LOGGER.info("LLM API Key : Configured");
        } else {
            LOGGER.warn("LLM API Key : Not configured");
        }

        chatSession.start();
    }
}
