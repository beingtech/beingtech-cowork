
package org.beingtech.cowork.registry;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.beingtech.cowork.agent.HelloWorldAgent;
import org.beingtech.cowork.agent.github.GitHubAssistant;
import org.beingtech.cowork.agent.rag.JimCorbettAgent;
import org.beingtech.cowork.agent.adversarial.SnowflakeAdversarialQueryGeneratorAgent;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Singleton
public class AgentRegistry {

    private final Map<String, AgentDefinition> agents;

    @Inject
    public AgentRegistry(
            HelloWorldAgent helloWorldAgent,
            GitHubAssistant gitHubAssistant,
            JimCorbettAgent jimCorbettAgent,
            SnowflakeAdversarialQueryGeneratorAgent snowflakeAgent) {

        Map<String, AgentDefinition> registry = new LinkedHashMap<>();

        register(registry, new AgentDefinition(
                "hello-world",
                "Hello World",
                "A basic conversational agent.",
                "General",
                helloWorldAgent.getAgent()
        ));

        register(registry, new AgentDefinition(
                "github-assistant",
                "GitHub Assistant",
                "Interact with GitHub repositories and resources.",
                "Development",
                gitHubAssistant.getAgent()
        ));

        register(registry, new AgentDefinition(
                "jim-corbett",
                "Jim Corbett Assistant",
                "Answer questions using the Jim Corbett knowledge base.",
                "Knowledge",
                jimCorbettAgent.getAgent()
        ));

        register(registry, new AgentDefinition(
                "snowflake-adversarial",
                "Snowflake Adversarial Assistant",
                "Generate and evaluate Snowflake SQL queries.",
                "Development",
                snowflakeAgent.getAgent()
        ));

        this.agents = Collections.unmodifiableMap(registry);
    }

    private void register(
            Map<String, AgentDefinition> registry,
            AgentDefinition definition) {

        if (registry.putIfAbsent(definition.id(), definition) != null) {
            throw new IllegalStateException(
                    "Duplicate agent ID: " + definition.id());
        }
    }

    public List<AgentDefinition> getAllAgents() {
        return List.copyOf(agents.values());
    }

    public AgentDefinition getAgent(String agentId) {
        AgentDefinition definition = agents.get(agentId);

        if (definition == null) {
            throw new IllegalArgumentException(
                    "Unknown agent: " + agentId);
        }

        return definition;
    }
}
