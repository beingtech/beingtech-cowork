package org.beingtech.cowork.rag.document.load;

import com.google.inject.ImplementedBy;

@ImplementedBy(DirectoryDocumentLoader.class)
public interface DocumentLoader {
    void loadDocuments();
}