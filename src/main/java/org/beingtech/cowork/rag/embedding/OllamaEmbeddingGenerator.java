package org.beingtech.cowork.rag.embedding;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.beingtech.cowork.rag.document.chunk.PageChunk;
import org.beingtech.cowork.rag.document.store.VectorStore;
import org.beingtech.cowork.rag.ollama.OllamaClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

@Singleton
public class OllamaEmbeddingGenerator implements EmbeddingGenerator {
    private static final Logger LOG = LoggerFactory.getLogger(OllamaEmbeddingGenerator.class);
    private final OllamaClient ollamaClient;
    private final VectorStore vectorStore;

    @Inject
    public OllamaEmbeddingGenerator(OllamaClient client, VectorStore vectorStore) {
        this.ollamaClient = client;
        this.vectorStore = vectorStore;
    }

    @Override
    public void generate(List<PageChunk> chunks) {

        List<String> texts = chunks.stream()
                .map(PageChunk::getText)
                .toList();

        List<float[]> embeddings = ollamaClient.embed(texts);

        List<ChunkEmbedding> result = new ArrayList<>(chunks.size());

        for (int i = 0; i < chunks.size(); i++) {
            result.add(new ChunkEmbedding(
                    chunks.get(i),
                    embeddings.get(i)
            ));
        }

        vectorStore.store(result);
    }
}
