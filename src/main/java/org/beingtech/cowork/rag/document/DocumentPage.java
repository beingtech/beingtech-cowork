package org.beingtech.cowork.rag.document;

import java.nio.file.Path;

public final class DocumentPage {

    private final Path documentPath;
    private final int pageNumber;
    private final String text;

    public DocumentPage(Path documentPath, int pageNumber, String text) {
        this.documentPath = documentPath;
        this.pageNumber = pageNumber;
        this.text = text;
    }

    public Path getDocumentPath() {
        return documentPath;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public String getText() {
        return text;
    }
}