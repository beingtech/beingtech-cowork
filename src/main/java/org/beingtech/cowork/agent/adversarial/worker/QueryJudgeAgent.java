package org.beingtech.cowork.agent.adversarial.worker;

import com.google.adk.agents.LlmAgent;
import com.google.adk.tools.ExitLoopTool;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.beingtech.cowork.config.AppConfig;

@Singleton
public class QueryJudgeAgent {

    private static final String NAME = "query-judge";

    private static final String DESCRIPTION =
            "Evaluates the generated Snowflake query and determines "
                    + "whether further refinement is required.";

    private static final String INSTRUCTION = """
        You are the final judge in an adversarial Snowflake SQL
        query generation process.

        Review all of the following:
        1. The original user problem.
        2. The generated SQL query.
        3. The criticism produced by the critic.

        Determine whether the generated query correctly solves the
        user's problem and whether any meaningful issues remain.

        You must produce a clear verdict and explain the reasoning
        behind your decision.

        Your verdict must be one of:

        ACCEPT
        The query correctly solves the problem and no meaningful
        improvements are required.

        REJECT
        The query has one or more meaningful problems that require
        another generation and critique iteration.

        If your verdict is ACCEPT:
        - Explain why the query is acceptable.
        - Consider the critic's feedback before making your decision.
        - After recording your verdict and reasoning, call the
          exitLoop tool to terminate the refinement loop.

        If your verdict is REJECT:
        - Clearly explain the problems that require correction.
        - Do not call the exitLoop tool.
        - The workflow will continue with another iteration.

        Do not rewrite the query.
        Do not generate an alternative query.

        Generated query:
        {generated_query}

        Critic feedback:
        {critics}
        """;

    private final LlmAgent agent;

    @Inject
    public QueryJudgeAgent(AppConfig appConfig) {

        this.agent = LlmAgent.builder()
                .name(NAME)
                .description(DESCRIPTION)
                .model(appConfig.getLlmHighThroughputModel())
                .instruction(INSTRUCTION)
                .outputKey("judge_verdict")
                .tools(ExitLoopTool.INSTANCE)
                .build();
    }

    public LlmAgent getAgent() {
        return agent;
    }
}
