package org.beingtech.cowork.rag.document;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.beingtech.cowork.rag.document.chunk.ChunkSearchResult;
import org.beingtech.cowork.rag.document.store.VectorStore;
import org.beingtech.cowork.rag.embedding.EmbeddingGenerator;
import org.beingtech.cowork.rag.ollama.OllamaClient;

import java.util.List;

@Singleton
public final class DefaultSearchResultRetriever implements SearchResultRetriever {

    private final OllamaClient ollamaClient;
    private final VectorStore vectorStore;

    @Inject
    public DefaultSearchResultRetriever(OllamaClient ollamaClient, VectorStore vectorStore) {
        this.ollamaClient = ollamaClient;
        this.vectorStore = vectorStore;
    }

    @Override
    public List<ChunkSearchResult> retrieve(String query, int topK) {
        float[] queryEmbedding = ollamaClient.embed(query);
        return vectorStore.search(query, queryEmbedding, topK);
    }
}
