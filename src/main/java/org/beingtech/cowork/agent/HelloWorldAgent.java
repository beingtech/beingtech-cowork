package org.beingtech.cowork.agent;

import com.google.adk.agents.LlmAgent;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.beingtech.cowork.config.AppConfig;
import org.beingtech.cowork.tool.CurrentTimeTool;

@Singleton
public class HelloWorldAgent {

    private final LlmAgent agent;
    private static final String NAME = "hello-world-agent";
    private static final String DESCRIPTION = "A simple agent for learning Google ADK.";
    private static final String INSTRUCTION = "You are a helpful AI assistant.";

    @Inject
    public HelloWorldAgent(AppConfig appConfig, CurrentTimeTool currentTimeTool) {
        this.agent = buildAgent(appConfig, currentTimeTool);
    }

    public LlmAgent getAgent() {
        return agent;
    }

    private LlmAgent buildAgent(AppConfig appConfig, CurrentTimeTool currentTimeTool) {

        return LlmAgent.builder()
                .name(NAME)
                .description(DESCRIPTION)
                .model(appConfig.getLlmModel())
                .instruction(INSTRUCTION)
                .tools(currentTimeTool)
                .build();
    }
}