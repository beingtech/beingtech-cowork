package org.beingtech.cowork.rag;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import org.beingtech.cowork.CoworkModule;
import org.beingtech.cowork.rag.document.load.DocumentLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DocumentIndexer {
    private static final Logger LOGGER = LoggerFactory.getLogger(DocumentIndexer.class);
    private final DocumentLoader documentLoader;

    @Inject
    public DocumentIndexer(DocumentLoader documentLoader) {
        this.documentLoader = documentLoader;
    }

    public static void main(String[] args) {

        Injector injector = Guice.createInjector(new CoworkModule());

        LOGGER.info("Starting Documents Indexing...");
        DocumentIndexer documentIndexer = injector.getInstance(DocumentIndexer.class);
        documentIndexer.index();
        LOGGER.info("Finished Documents Indexing.");
    }

    public void index() {
        documentLoader.loadDocuments();
    }
}
