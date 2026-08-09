package org.beingtech.cowork.rag.embedding;

import com.google.inject.ImplementedBy;
import org.beingtech.cowork.rag.document.chunk.PageChunk;

import java.util.List;

@ImplementedBy(OllamaEmbeddingGenerator.class)
public interface  EmbeddingGenerator {
    void generate(List<PageChunk> chunks);
}
