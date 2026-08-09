package org.beingtech.cowork.rag.document.chunk;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.apache.commons.lang3.StringUtils;
import org.beingtech.cowork.config.AppConfig;
import org.beingtech.cowork.rag.document.DocumentPage;
import org.beingtech.cowork.rag.embedding.EmbeddingGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;

@Singleton
public final class SlidingWindowSentencePageChunker implements PageChunker {
    private final Logger LOGGER = LoggerFactory.getLogger(SlidingWindowSentencePageChunker.class);
    private final int maxSentencesPerChunk;
    private final int overlapSentences;
    private final int step;
    private final EmbeddingGenerator embeddingGenerator;

    @Inject
    public SlidingWindowSentencePageChunker(AppConfig appConfig, EmbeddingGenerator embeddingGenerator) {
        this.maxSentencesPerChunk = appConfig.getChunkingMaxSentencesPerChunk();
        this.overlapSentences = appConfig.getChunkingOverlapSentences();
        this.embeddingGenerator = embeddingGenerator;

        if (maxSentencesPerChunk <= 0) {
            throw new IllegalArgumentException("Maximum sentences per chunk must be greater than zero.");
        }

        if (overlapSentences < 0) {
            throw new IllegalArgumentException("Overlap sentences cannot be negative.");
        }

        if (overlapSentences >= maxSentencesPerChunk) {
            throw new IllegalArgumentException("Overlap sentences must be smaller than maximum sentences per chunk.");
        }
        this.step = maxSentencesPerChunk - overlapSentences;
    }

    @Override
    public void chunk(DocumentPage page) {
        List<String> sentences = splitIntoSentences(page.getText());
        if (sentences.isEmpty()) {
            LOGGER.debug("Empty sentences.");
            return;
        }
        List<PageChunk> pageChunks = createChunks(page, sentences);
        embeddingGenerator.generate(pageChunks);
    }

    private List<PageChunk> createChunks(DocumentPage page, List<String> sentences) {

        List<PageChunk> chunks = new ArrayList<>();
        int chunkNumber = 0;

        for (int start = 0; start < sentences.size(); start += step) {

            int end = Math.min(start + maxSentencesPerChunk, sentences.size());

            String text = String.join(" ", sentences.subList(start, end));

            chunks.add(new PageChunk(page.getDocumentPath(), page.getPageNumber(), chunkNumber++, text));
        }
        return chunks;
    }

    private List<String> splitIntoSentences(String text) {

        List<String> sentences = new ArrayList<>();

        BreakIterator iterator = BreakIterator.getSentenceInstance(Locale.ENGLISH);

        iterator.setText(text);

        int start = iterator.first();

        for (int end = iterator.next();
             end != BreakIterator.DONE;
             start = end, end = iterator.next()) {

            String sentence = text.substring(start, end).trim();
            if (!sentence.isEmpty()) {
                sentences.add(sentence);
            }
        }

        return sentences;
    }

}
