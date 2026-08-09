package org.beingtech.cowork.agent.adversarial.worker;

import com.google.adk.agents.LlmAgent;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.beingtech.cowork.config.AppConfig;

@Singleton
public class QueryCriticAgent {

    private static final String NAME = "query-critic";

    private static final String DESCRIPTION =
            "Critically evaluates a generated Snowflake SQL query "
                    + "for correctness, performance, and potential improvements.";

    private static final String INSTRUCTION = """
            You are a intelligent critical reviewer of Snowflake SQL queries.
            
            Analyze the generated query against the original problem
            statement.
            
            Look for:
            - Incorrect or missing logic
            - Incorrect joins or filtering
            - Incorrect aggregation
            - Unnecessary complexity
            - Snowflake-specific issues
            - Performance problems
            - Opportunities for improvement
            - Edge cases that could produce incorrect results or increase the query runtime
            
            Do not rewrite the query.
            Do not generate an alternative query.
            
            Clearly explain every significant problem you find.
            
            If the query is correct and you cannot identify a meaningful
            problem, explicitly state that the query appears correct.
            
            Generated query:
            {generated_query}
            """;

    private final LlmAgent agent;

    @Inject
    public QueryCriticAgent(AppConfig appConfig) {
        this.agent = LlmAgent.builder()
                .name(NAME)
                .description(DESCRIPTION)
                .model(appConfig.getLlmModel())
                .instruction(INSTRUCTION)
                .outputKey("critics")
                .build();
    }

    public LlmAgent getAgent() {
        return agent;
    }
}
