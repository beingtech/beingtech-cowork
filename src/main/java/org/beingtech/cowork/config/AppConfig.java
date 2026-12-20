package org.beingtech.cowork.config;

import com.google.inject.Inject;
import com.google.inject.Singleton;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

@Singleton
public class AppConfig {
    private final PropertiesLoader propertiesLoader;

    @Inject
    public AppConfig(PropertiesLoader propertiesLoader) {
        this.propertiesLoader = propertiesLoader;
    }

    public String getApplicationName() {
        return propertiesLoader.getProperty("app.name");
    }

    public String getLlmModel() {
        return propertiesLoader.getProperty("llm.model");
    }

    public String getLlmHighThroughputModel() {
        return propertiesLoader.getProperty("llm.high-throughput-model");
    }

    public Optional<String> getLlmApiKey() {
        String apiKey = System.getenv("LLM_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            apiKey = System.getenv("GOOGLE_API_KEY");
        }

        return Optional.ofNullable(apiKey)
                .filter(key -> !key.isBlank());
    }

    public String getGithubMcpCommand() {
        return propertiesLoader.getProperty("github.mcp.command");
    }

    public List<String> getGithubMcpArguments(){
        return List.of(propertiesLoader.getProperty("github.mcp.args").split(","));
    }

    public McpTransportType getGithubMcpTransportType() {
        return McpTransportType.from(
                propertiesLoader.getProperty("github.mcp.transport"));
    }

    public String getGithubMcpUrl() {
        return propertiesLoader.getProperty("github.mcp.url");
    }

    public String getOllamaBaseUrl() {
        return propertiesLoader.getProperty("ollama.base-url");
    }

    public String getOllamaEmbeddingModel() {
        return propertiesLoader.getProperty("ollama.embedding-model");
    }

    public int getChunkingMaxSentencesPerChunk() {
        return Integer.parseInt(propertiesLoader.getProperty("rag.chunking.max-sentences-per-chunk"));
    }

    public int getChunkingOverlapSentences() {
        return Integer.parseInt(propertiesLoader.getProperty("rag.chunking.overlap-sentences"));
    }

    public Path getLuceneIndexPath() {
        return Path.of(propertiesLoader.getProperty("rag.lucene.index-path"));
    }

    public Path getDocumentDirectory() {
        return Path.of(propertiesLoader.getProperty("rag.indexing.src"));
    }

    public ApplicationMode getApplicationMode() {
        return ApplicationMode.from(
                propertiesLoader.getProperty("app.mode"));
    }

    public String getHttpServerHost() {
        return propertiesLoader.getProperty("http.server.host");
    }

    public int getHttpServerPort() {
        return Integer.parseInt(
                propertiesLoader.getProperty("http.server.port"));
    }
}
