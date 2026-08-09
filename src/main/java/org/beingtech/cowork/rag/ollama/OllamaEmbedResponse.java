package org.beingtech.cowork.rag.ollama;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
@JsonIgnoreProperties(ignoreUnknown = true)
public record OllamaEmbedResponse(
        String model,
        List<List<Float>> embeddings
) {
}