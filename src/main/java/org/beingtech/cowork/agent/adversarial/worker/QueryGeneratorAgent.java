package org.beingtech.cowork.agent.adversarial.worker;

import com.google.adk.agents.LlmAgent;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.beingtech.cowork.config.AppConfig;

@Singleton
public class QueryGeneratorAgent {
    private static final String NAME = "query-generator";
    private static final String DESCRIPTION =
            "Generates a Snowflake SQL query for the given problem statement.";

    private static final String INSTRUCTION = """
            You are a Snowflake SQL query generator.
            
            Given the user's problem statement, generate an efficient Snowflake
            SQL query that solves the problem. Keep in the mind that table can contain multi billion rows.
            
            This agent operates inside an iterative adversarial workflow.
            Previous iterations may contain a generated query and criticism.
            When previous attempts are present, analyze them and improve the query
            using the available criticism.
            
            Do not blindly repeat the previous query.
            
            Problem statement:
            {user input}
            
            Previous generated query:
            {generated_query?}
            
            Previous feedback:
            {critics?}
            
            Return only the improved SQL query.
            """;

    private final LlmAgent agent;

    @Inject
    public QueryGeneratorAgent(AppConfig appConfig) {
        this.agent = LlmAgent.builder()
                .name(NAME)
                .description(DESCRIPTION)
                .model(appConfig.getLlmModel())
                .instruction(INSTRUCTION)
                .outputKey("generated_query")
                .build();
    }

    public LlmAgent getAgent() {
        return agent;
    }
}
