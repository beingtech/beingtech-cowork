package org.beingtech.cowork.agent.adversarial;

import com.google.adk.agents.BaseAgent;
import com.google.adk.agents.LoopAgent;
import com.google.adk.agents.SequentialAgent;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.beingtech.cowork.agent.adversarial.worker.QueryCriticAgent;
import org.beingtech.cowork.agent.adversarial.worker.QueryGeneratorAgent;
import org.beingtech.cowork.agent.adversarial.worker.QueryJudgeAgent;
import org.beingtech.cowork.agent.adversarial.worker.QueryPresenterAgent;

@Singleton
public class SnowflakeAdversarialQueryGeneratorAgent {

    private static final String NAME =
            "snowflake-adversarial-query-generator";

    private static final String DESCRIPTION =
            "Generates and adversarially evaluates Snowflake SQL queries "
                    + "for a given problem statement.";

    private final BaseAgent agent;

    @Inject
    public SnowflakeAdversarialQueryGeneratorAgent(
            QueryGeneratorAgent queryGeneratorAgent,
            QueryCriticAgent queryCriticAgent,
            QueryJudgeAgent queryJudgeAgent,
            QueryPresenterAgent queryPresenterAgent) {

        LoopAgent adversarialQueryLoop = LoopAgent.builder()
                .name("adversarial-query-loop")
                .description(
                        "Iteratively generates, critiques, and evaluates "
                                + "a Snowflake SQL query.")
                .subAgents(
                        queryGeneratorAgent.getAgent(),
                        queryCriticAgent.getAgent(),
                        queryJudgeAgent.getAgent())
                .maxIterations(2)
                .build();

        this.agent = SequentialAgent.builder()
                .name(NAME)
                .description(DESCRIPTION)
                .subAgents(
                        adversarialQueryLoop,
                        queryPresenterAgent.getAgent())
                .build();
    }

    public BaseAgent getAgent() {
        return agent;
    }
}
