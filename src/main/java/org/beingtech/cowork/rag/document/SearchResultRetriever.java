package org.beingtech.cowork.rag.document;


import com.google.inject.ImplementedBy;
import org.beingtech.cowork.rag.document.chunk.ChunkSearchResult;

import java.util.List;

@ImplementedBy(DefaultSearchResultRetriever.class)
public interface SearchResultRetriever {
    List<ChunkSearchResult> retrieve(String query, int topK);
}
