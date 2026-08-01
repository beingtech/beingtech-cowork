package org.beingtech.cowork.plugin.formatter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.google.inject.Singleton;

@Singleton
public class JsonFormatter {
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .findAndRegisterModules();

    private static final ObjectWriter PRETTY =
            MAPPER.writerWithDefaultPrettyPrinter();

    public static String format(Object object) {
        try {
            return PRETTY.writeValueAsString(object);
        } catch (Exception ex) {
            return String.valueOf(object);
        }
    }

    private JsonFormatter() {
    }
}
