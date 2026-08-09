package org.beingtech.cowork.agent.adversarial.worker;

import com.google.adk.agents.LlmAgent;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.beingtech.cowork.config.AppConfig;

@Singleton
public class QueryPresenterAgent {

    private static final String NAME = "query-presenter";

    private static final String DESCRIPTION =
            "Presents the final generated Snowflake SQL query "
                    + "in a clear and readable format.";

    private static final String INSTRUCTION = """
            You are a Snowflake SQL query presenter.
            
            Present the final generated query to the user in a clear,
            concise, and readable format.
            
            The query has already gone through an adversarial generation,
            critique, and judging process. Do not modify the query.
            
            You may briefly explain what the query does, but do not
            introduce changes to the SQL.
            
            Use a properly formatted SQL code block for the query.
            
            Final generated query:
            {generated_query}
            """;

    private final LlmAgent agent;

    @Inject
    public QueryPresenterAgent(AppConfig appConfig) {
        this.agent = LlmAgent.builder()
                .name(NAME)
                .description(DESCRIPTION)
                .model(appConfig.getLlmHighThroughputModel())
                .instruction(INSTRUCTION)
                .build();
    }

    public LlmAgent getAgent() {
        return agent;
    }
}
