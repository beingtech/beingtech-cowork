package org.beingtech.cowork.agent.github;

import com.google.adk.agents.LlmAgent;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.beingtech.cowork.config.AppConfig;

@Singleton
public class GitHubAssistant {

    private final LlmAgent agent;
    private static final String NAME = "github-assistant";
    private static final String DESCRIPTION = "GitHub assistant capable of managing GitHub repositories using MCP tools.";
    private final GitHubToolSet toolset;

    @Inject
    public GitHubAssistant(AppConfig appConfig, GitHubToolSet gitHubToolSet) {
        this.toolset  = gitHubToolSet;
        this.agent = LlmAgent.builder()
                .name(NAME)
                .description(DESCRIPTION)
                .model(appConfig.getLlmModel())
                .instruction("""
                        You are a GitHub assistant.

                        You have access to GitHub tools through MCP.

                        Always use the available tools when interacting with GitHub.
                        Never invent repository information.
                        If a tool is available, prefer using it over guessing.
                        """)
                .tools(gitHubToolSet.getToolSet())
                .build();
    }

    public void close(){
        this.toolset.close();
    }

    public LlmAgent getAgent() {
        return agent;
    }
}
