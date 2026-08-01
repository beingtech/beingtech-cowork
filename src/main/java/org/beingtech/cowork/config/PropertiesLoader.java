package org.beingtech.cowork.config;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

@Singleton
public class PropertiesLoader {
    private static final Logger LOGGER = LoggerFactory.getLogger(PropertiesLoader.class);
    private static final String FILE_NAME = "config.properties";
    private final Properties properties;

    @Inject
    public PropertiesLoader(){
        this.properties = load();
    }

    public Properties getProperties() {
        return properties;
    }

    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    private Properties load() {
        Properties properties = new Properties();
        try (InputStream inputStream =
                     getClass().getClassLoader().getResourceAsStream(FILE_NAME)) {
            if (inputStream == null) {
                LOGGER.error("Failed to load properties file {}", FILE_NAME);
                throw new IllegalStateException(FILE_NAME + " not found.");
            }
            properties.load(inputStream);
            return properties;
        }
        catch (IOException e) {
            LOGGER.error("Error loading properties from {}", FILE_NAME, e);
            throw new IllegalStateException("Failed to load configuration from " + FILE_NAME, e);
        }
    }
}
