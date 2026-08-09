package org.beingtech.cowork.rag.ollama;

import java.util.List;

public record OllamaEmbedRequest(
        String model,
        List<String> input
) {
}