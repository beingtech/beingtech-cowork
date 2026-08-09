package org.beingtech.cowork.rag.ollama;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.beingtech.cowork.config.AppConfig;
import org.beingtech.cowork.exception.OperationExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Singleton
public class OllamaClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(OllamaClient.class);

    private static final String EMBED_ENDPOINT = "/api/embed";
    private static final Duration REQUEST_TIMEOUT = Duration.ofMinutes(2);

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final AppConfig appConfig;

    @Inject
    public OllamaClient(ObjectMapper objectMapper,
                        AppConfig appConfig) {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = objectMapper;
        this.appConfig = appConfig;
    }

    public float[] embed(String text) {
        return embed(List.of(text)).getFirst();
    }

    public List<float[]> embed(List<String> texts) {

        HttpRequest request = createRequest(texts);

        HttpResponse<String> response = execute(request);

        return parseResponse(response.body(), texts.size());
    }

    private HttpRequest createRequest(List<String> texts) {

        try {
            OllamaEmbedRequest request = new OllamaEmbedRequest(
                    appConfig.getOllamaEmbeddingModel(),
                    texts
            );

            String requestBody = objectMapper.writeValueAsString(request);

            return HttpRequest.newBuilder()
                    .uri(URI.create(appConfig.getOllamaBaseUrl() + EMBED_ENDPOINT))
                    .header("Content-Type", "application/json")
                    .timeout(REQUEST_TIMEOUT)
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))
                    .build();

        } catch (IOException e) {

            throw new OperationExecutionException(
                    "Failed to serialize Ollama embed request.", e);
        }
    }

    private HttpResponse<String> execute(HttpRequest request) {

        try {

            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new OperationExecutionException(
                        "Ollama returned HTTP "
                                + response.statusCode()
                                + ": "
                                + response.body());
            }

            return response;

        } catch (IOException e) {

            throw new OperationExecutionException(
                    "Failed to communicate with Ollama.", e);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new OperationExecutionException(
                    "Ollama request interrupted.", e);
        }
    }

    private List<float[]> parseResponse(String responseBody,
                                        int expectedEmbeddingCount) {

        try {

            OllamaEmbedResponse response =
                    objectMapper.readValue(responseBody, OllamaEmbedResponse.class);

            validate(response, expectedEmbeddingCount);

            List<float[]> embeddings = extractEmbeddings(response.embeddings());

            return embeddings;

        } catch (IOException e) {

            throw new OperationExecutionException(
                    "Failed to parse Ollama response.", e);
        }
    }

    private void validate(OllamaEmbedResponse response,
                          int expectedEmbeddingCount) {

        if (response == null) {
            throw new OperationExecutionException(
                    "Received null response from Ollama.");
        }

        if (response.embeddings() == null) {
            throw new OperationExecutionException(
                    "Ollama response does not contain embeddings.");
        }

        if (response.embeddings().size() != expectedEmbeddingCount) {
            throw new OperationExecutionException(
                    "Expected "
                            + expectedEmbeddingCount
                            + " embedding(s) but received "
                            + response.embeddings().size() + ".");
        }
    }

    private List<float[]> extractEmbeddings(List<List<Float>> embeddings) {

        List<float[]> result = new ArrayList<>(embeddings.size());

        for (List<Float> embedding : embeddings) {

            float[] vector = new float[embedding.size()];

            for (int i = 0; i < embedding.size(); i++) {
                vector[i] = embedding.get(i);
            }

            result.add(vector);
        }

        return result;
    }
}