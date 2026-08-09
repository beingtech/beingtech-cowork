package org.beingtech.cowork.rag.document.load;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.beingtech.cowork.config.AppConfig;
import org.beingtech.cowork.exception.OperationExecutionException;
import org.beingtech.cowork.rag.RAGConstants;
import org.beingtech.cowork.rag.document.parse.DocumentParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

@Singleton
public final class DirectoryDocumentLoader implements DocumentLoader {
    private final Logger LOGGER = LoggerFactory.getLogger(DirectoryDocumentLoader.class);

    private final Path documentDirectory;

    private final DocumentParser documentParser;

    @Inject
    public DirectoryDocumentLoader(AppConfig appConfig,
                                   DocumentParser documentParser) {

        this.documentDirectory = appConfig.getDocumentDirectory();
        this.documentParser = documentParser;
    }

    @Override
    public void loadDocuments() {
        try (Stream<Path> documents = Files.walk(documentDirectory)) {
            LOGGER.info("Loading documents from: {}", documentDirectory);
            documents.filter(Files::isRegularFile)
                    .filter(this::isSupportedDocument)
                    .forEach(documentParser::parse);
            LOGGER.info("Finished loading documents from: {}", documentDirectory);
        } catch (IOException e) {
            throw new OperationExecutionException("Failed to load documents from: " + documentDirectory, e);
        }
    }

    private boolean isSupportedDocument(Path path) {
        return path.toString()
                .toLowerCase()
                .endsWith(RAGConstants.Lucene.PDF_EXTENSION);
    }
}
