package org.beingtech.cowork.rag.embedding;

import org.beingtech.cowork.rag.document.chunk.PageChunk;

public record ChunkEmbedding(
        PageChunk chunk,
        float[] embedding
) {
}