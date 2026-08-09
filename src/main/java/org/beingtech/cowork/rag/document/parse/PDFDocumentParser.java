package org.beingtech.cowork.rag.document.parse;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.beingtech.cowork.exception.OperationExecutionException;
import org.beingtech.cowork.rag.document.DocumentPage;
import org.beingtech.cowork.rag.document.chunk.PageChunker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;

@Singleton
public final class PDFDocumentParser implements DocumentParser {
    private final Logger LOGGER =  LoggerFactory.getLogger(PDFDocumentParser.class);

    private final PageChunker pageChunker;

    @Inject
    public PDFDocumentParser(PageChunker pageChunker) {
        this.pageChunker = pageChunker;
    }

    @Override
    public void parse(Path document) {
        LOGGER.info("Parsing PDF: {}", document);
        try (PDDocument pdfDocument = Loader.loadPDF(document.toFile())) {
            PDFTextStripper textStripper = new PDFTextStripper();
            int totalPages = pdfDocument.getNumberOfPages();
            LOGGER.info("Total pages: {}", totalPages);
            for (int pageNumber = 1; pageNumber <= totalPages; pageNumber++) {
                textStripper.setStartPage(pageNumber);
                textStripper.setEndPage(pageNumber);
                String text = textStripper.getText(pdfDocument);
                DocumentPage page = new DocumentPage(
                        document,
                        pageNumber,
                        text
                );
                pageChunker.chunk(page);
                LOGGER.info("Page {} chunked", pageNumber);
            }
        LOGGER.info("Finished parsing PDF: {}", document);
        } catch (IOException e) {
            throw new OperationExecutionException(
                    "Failed to parse PDF: " + document,
                    e);
        }
    }


}