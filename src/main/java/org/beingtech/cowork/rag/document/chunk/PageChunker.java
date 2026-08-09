package org.beingtech.cowork.rag.document.chunk;

import com.google.inject.ImplementedBy;
import org.beingtech.cowork.rag.document.DocumentPage;

@ImplementedBy(SlidingWindowSentencePageChunker.class)
public interface PageChunker {
    void chunk(DocumentPage page);
}
