package org.beingtech.cowork.rag.document.store;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.KnnFloatVectorField;
import org.apache.lucene.document.StoredField;
import org.apache.lucene.index.*;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.KnnFloatVectorQuery;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.TopDocs;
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
import java.util.List;

@Singleton
public final class LuceneVectorStore implements VectorStore, AutoCloseable {

    private final Directory directory;

    private final IndexWriter indexWriter;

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
    public List<ChunkSearchResult> search(float[] queryEmbedding, int topK) {
        try {
            IndexSearcher searcher = new IndexSearcher(DirectoryReader.open(indexWriter));
            KnnFloatVectorQuery query = new KnnFloatVectorQuery(
                            RAGConstants.Lucene.EMBEDDING,
                            queryEmbedding,
                            topK
                    );

            TopDocs topDocs = searcher.search(query, topK);
            List<ChunkSearchResult> results = new ArrayList<>();
            StoredFields storedFields = searcher.storedFields();
            for (ScoreDoc scoreDoc : topDocs.scoreDocs) {
                Document document = storedFields.document(scoreDoc.doc);
                PageChunk chunk = createPageChunk(document);
                results.add(
                        new ChunkSearchResult(
                                chunk,
                                scoreDoc.score
                        )
                );
            }

            return results;

        } catch (IOException e) {
            throw new OperationExecutionException(
                    "Failed to search vector store.",
                    e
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