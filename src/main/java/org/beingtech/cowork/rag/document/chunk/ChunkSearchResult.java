package org.beingtech.cowork.rag.document.chunk;

public record ChunkSearchResult(
        PageChunk chunk,
        float score
) {
}
