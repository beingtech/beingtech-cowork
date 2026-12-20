package org.beingtech.cowork.rag.document.store;

import com.google.inject.ImplementedBy;
import org.beingtech.cowork.rag.document.chunk.ChunkSearchResult;
import org.beingtech.cowork.rag.embedding.ChunkEmbedding;

import java.util.List;

@ImplementedBy(LuceneVectorStore.class)
public interface  VectorStore {
    void store(List<ChunkEmbedding> embeddings);
    List<ChunkSearchResult> search(String query, float[] queryEmbedding, int topK);
}
