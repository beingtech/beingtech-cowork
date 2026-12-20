package org.beingtech.cowork.rag;

public final class RAGConstants {

    private RAGConstants() {
    }

    public static final class Lucene {

        public static final String DOCUMENT_PATH = "documentPath";
        public static final String PAGE_NUMBER = "pageNumber";
        public static final String CHUNK_NUMBER = "chunkNumber";
        public static final String TEXT = "text";
        public static final String EMBEDDING = "embedding";
        public static final String PDF_EXTENSION = ".pdf";
        public static final String SEARCHABLE_TEXT = "searchableText";

        private Lucene() {
        }
    }
}