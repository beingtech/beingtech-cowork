package org.beingtech.cowork.rag.document.chunk;

import java.nio.file.Path;

public final class PageChunk {

    private final Path document;

    private final int pageNumber;

    private final int chunkNumber;

    private final String text;

    public PageChunk(Path document,
                     int pageNumber,
                     int chunkNumber,
                     String text) {
        this.document = document;
        this.pageNumber = pageNumber;
        this.chunkNumber = chunkNumber;
        this.text = text;
    }

    public Path getDocument() {
        return document;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public int getChunkNumber() {
        return chunkNumber;
    }

    public String getText() {
        return text;
    }
}