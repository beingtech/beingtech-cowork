package org.beingtech.cowork.rag.document.parse;

import com.google.inject.ImplementedBy;

import java.nio.file.Path;

@ImplementedBy(PDFDocumentParser.class)
public interface DocumentParser {
    void parse(Path document);
}
