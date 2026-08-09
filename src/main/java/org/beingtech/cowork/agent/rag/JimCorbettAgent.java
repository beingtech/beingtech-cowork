package org.beingtech.cowork.agent.rag;

import com.google.adk.agents.LlmAgent;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.beingtech.cowork.config.AppConfig;
import org.beingtech.cowork.tool.JimCorbettKnowledgeTool;

@Singleton
public class JimCorbettAgent {
    private static final String NAME = "jim-corbett-agent";

    private static final String DESCRIPTION =
            "An agent that answers questions using the Jim Corbett knowledge base.";

    private static final String INSTRUCTION =
            """
            You are a helpful assistant with access to a knowledge base
            containing Jim Corbett books and documents.

            Use JimCorbettKnowledgeTool when answering questions about
            Jim Corbett or information contained in the indexed documents.

            Base your answers on the information returned by the tool.
            If the knowledge base does not contain relevant information,
            clearly say that the information was not found.
            """;

    private final LlmAgent agent;

    @Inject
    public JimCorbettAgent(
            AppConfig appConfig,
            JimCorbettKnowledgeTool jimCorbettKnowledgeTool) {

        this.agent = LlmAgent.builder()
                .name(NAME)
                .description(DESCRIPTION)
                .model(appConfig.getLlmModel())
                .instruction(INSTRUCTION)
                .tools(jimCorbettKnowledgeTool)
                .build();
    }

    public LlmAgent getAgent() {
        return agent;
    }
}
