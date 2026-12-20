package org.beingtech.cowork.rag.document.store;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.*;
import org.apache.lucene.index.*;
import org.apache.lucene.search.*;
import org.apache.lucene.search.similarities.BM25Similarity;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.beingtech.cowork.config.AppConfig;
import org.beingtech.cowork.exception.OperationExecutionException;
import org.beingtech.cowork.rag.RAGConstants;
import org.beingtech.cowork.rag.document.chunk.ChunkSearchResult;
import org.beingtech.cowork.rag.document.chunk.PageChunk;
import org.beingtech.cowork.rag.embedding.ChunkEmbedding;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.lucene.queryparser.classic.QueryParser;

@Singleton
public final class LuceneVectorStore implements VectorStore, AutoCloseable {

    private final Directory directory;

    private final IndexWriter indexWriter;
    private static final int RRF_K = 60;

    @Inject
    public LuceneVectorStore(AppConfig appConfig) {
        try {
            this.directory = FSDirectory.open(appConfig.getLuceneIndexPath());
            IndexWriterConfig config = new IndexWriterConfig();
            this.indexWriter = new IndexWriter(directory, config);
        } catch (IOException e) {
            throw new OperationExecutionException("Failed to initialize Lucene vector store.", e);
        }
    }

    @Override
    public void store(List<ChunkEmbedding> chunkEmbeddings) {
        try {
            for (ChunkEmbedding chunkEmbedding : chunkEmbeddings) {
                indexWriter.addDocument(createDocument(chunkEmbedding));
            }
            indexWriter.commit();
        } catch (IOException e) {
            throw new OperationExecutionException("Failed to store chunk embeddings.", e);
        }
    }

    @Override
    public List<ChunkSearchResult> search(
            String queryText,
            float[] queryEmbedding,
            int topK) {
        if (queryText == null || queryText.isBlank()) {
            throw new IllegalArgumentException(
                    "Search query cannot be empty."
            );
        }

        if (topK <= 0) {
            throw new IllegalArgumentException("topK must be greater than zero.");
        }

        try (DirectoryReader reader = DirectoryReader.open(indexWriter);
             StandardAnalyzer analyzer = new StandardAnalyzer()) {

            IndexSearcher searcher = new IndexSearcher(reader);
            searcher.setSimilarity(new BM25Similarity());

            // 1. Vector search
            KnnFloatVectorQuery vectorQuery = new KnnFloatVectorQuery(
                    RAGConstants.Lucene.EMBEDDING,
                    queryEmbedding,
                    topK
            );

            TopDocs vectorResults = searcher.search(vectorQuery, topK);

            // 2. Keyword search
            QueryParser parser = new QueryParser(
                    RAGConstants.Lucene.SEARCHABLE_TEXT,
                    analyzer
            );

            Query keywordQuery = createKeywordQuery(parser, queryText);

            TopDocs keywordResults = searcher.search(keywordQuery, topK);

            // 3. Combine rankings using Reciprocal Rank Fusion
            Map<Integer, Double> fusedScores = new LinkedHashMap<>();

            addRankedResults(fusedScores, vectorResults);
            addRankedResults(fusedScores, keywordResults);

            // 4. Sort by fused score and create results
            return fusedScores.entrySet()
                    .stream()
                    .sorted(Map.Entry.<Integer, Double>comparingByValue().reversed())
                    .limit(topK)
                    .map(entry -> {
                        try {
                            Document document = searcher.storedFields()
                                    .document(entry.getKey());

                            PageChunk chunk = createPageChunk(document);

                            return new ChunkSearchResult(
                                    chunk,
                                    entry.getValue().floatValue()
                            );

                        } catch (IOException e) {
                            throw new OperationExecutionException(
                                    "Failed to retrieve a search result.", e
                            );
                        }
                    })
                    .toList();

        } catch (IOException | org.apache.lucene.queryparser.classic.ParseException e) {
            throw new OperationExecutionException(
                    "Failed to perform hybrid search.", e
            );
        }
    }

    private Query createKeywordQuery(
            QueryParser parser,
            String queryText)
            throws org.apache.lucene.queryparser.classic.ParseException {

        String query = queryText.trim();

        if (query.isEmpty()) {
            throw new IllegalArgumentException("Search query cannot be empty.");
        }

        // Explicitly quoted input requests phrase matching.
        if (query.length() >= 2
                && query.startsWith("\"")
                && query.endsWith("\"")) {

            String phrase = query.substring(1, query.length() - 1);

            return parser.parse(
                    "\"" + QueryParser.escape(phrase) + "\""
            );
        }

        // Ordinary input performs analyzed keyword matching.
        return parser.parse(QueryParser.escape(query));
    }

    private void addRankedResults(
            Map<Integer, Double> fusedScores,
            TopDocs results) {

        for (int rank = 0; rank < results.scoreDocs.length; rank++) {

            int documentId = results.scoreDocs[rank].doc;

            double rrfScore = 1.0 / (RRF_K + rank + 1);

            fusedScores.merge(
                    documentId,
                    rrfScore,
                    Double::sum
            );
        }
    }

    private PageChunk createPageChunk(Document document) {
        return new PageChunk(
                Path.of(document.get(RAGConstants.Lucene.DOCUMENT_PATH)),
                Integer.parseInt(
                        document.get(RAGConstants.Lucene.PAGE_NUMBER)
                ),
                Integer.parseInt(
                        document.get(RAGConstants.Lucene.CHUNK_NUMBER)
                ),
                document.get(RAGConstants.Lucene.TEXT)
        );
    }

    private Document createDocument(ChunkEmbedding chunkEmbedding) {

        PageChunk chunk = chunkEmbedding.chunk();
        Document document = new Document();
        document.add(new StoredField(RAGConstants.Lucene.DOCUMENT_PATH, chunk.getDocument().toString()));
        document.add(new StoredField(RAGConstants.Lucene.PAGE_NUMBER, chunk.getPageNumber()));
        document.add(new StoredField(RAGConstants.Lucene.CHUNK_NUMBER, chunk.getChunkNumber()));
        document.add(new StoredField(RAGConstants.Lucene.TEXT, chunk.getText()));
        document.add(new TextField(RAGConstants.Lucene.SEARCHABLE_TEXT, chunk.getText(), Field.Store.NO));
        document.add(new KnnFloatVectorField(RAGConstants.Lucene.EMBEDDING, chunkEmbedding.embedding(), VectorSimilarityFunction.COSINE));
        return document;
    }

    @Override
    public void close() {
        try {
            indexWriter.close();
            directory.close();
        } catch (IOException e) {
            throw new OperationExecutionException("Failed to close Lucene vector store.", e);
        }
    }
}