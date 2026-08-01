package org.beingtech.cowork.agent.github;

import com.google.adk.tools.mcp.McpToolset;
import com.google.adk.tools.mcp.StreamableHttpServerParameters;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.modelcontextprotocol.client.transport.ServerParameters;
import org.beingtech.cowork.config.AppConfig;
import org.beingtech.cowork.config.McpTransportType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Singleton
public class GitHubToolSet {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(GitHubToolSet.class);

    private final McpToolset toolset;

    @Inject
    public GitHubToolSet(AppConfig appConfig) {

        this.toolset = createToolSet(appConfig);
    }

    public McpToolset getToolSet() {
        return toolset;
    }

    private McpToolset createToolSet(AppConfig appConfig) {

        LOGGER.info("GitHub MCP Transport : {}",
                appConfig.getGithubMcpTransportType());

        return switch (appConfig.getGithubMcpTransportType()) {

            case STDIO -> createStdioToolSet(appConfig);

            case STREAMABLE_HTTP -> createStreamableHttpToolSet(appConfig);
        };
    }

    private McpToolset createStdioToolSet(AppConfig appConfig) {

        LOGGER.info("GitHub MCP Command : {}", appConfig.getGithubMcpCommand());
        LOGGER.info("GitHub MCP Arguments : {}", appConfig.getGithubMcpArguments());

        ServerParameters serverParameters = ServerParameters.builder(
                        appConfig.getGithubMcpCommand())
                .args(appConfig.getGithubMcpArguments())
                .build();

        LOGGER.info("GitHub MCP ToolSet configured using STDIO.");

        return new McpToolset(serverParameters);
    }

    private McpToolset createStreamableHttpToolSet(AppConfig appConfig) {

        LOGGER.info("GitHub MCP URL : {}", appConfig.getGithubMcpUrl());

        StreamableHttpServerParameters connectionParameters =
                StreamableHttpServerParameters.builder()
                        .url(appConfig.getGithubMcpUrl())
                        .build();

        LOGGER.info("GitHub MCP ToolSet configured using Streamable HTTP.");

        return new McpToolset(connectionParameters);
    }

    public void close() {

        LOGGER.info("Closing McpToolset...");

        toolset.close();

        LOGGER.info("McpToolset closed.");
    }
}