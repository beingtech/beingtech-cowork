package org.beingtech.cowork.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;

@Singleton
public class JsonMapper {

    private final ObjectMapper objectMapper;

    @Inject
    public JsonMapper() {
        this.objectMapper = new ObjectMapper();
    }

    public String write(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to serialize JSON", e);
        }
    }

    public <T> T read(String json, Class<T> type) {
        try {
            return objectMapper.readValue(json, type);
        } catch (Exception e) {
            throw new IllegalArgumentException("Unable to deserialize JSON", e);
        }
    }
}