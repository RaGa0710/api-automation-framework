package com.example.api.utils;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

/** Reads JSON test data from src/test/resources into POJOs, so values can be changed before sending. */
public final class TestDataReader {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private TestDataReader() {
    }

    public static <T> T read(String classpathPath, Class<T> type) {
        try (InputStream in = TestDataReader.class.getClassLoader().getResourceAsStream(classpathPath)) {
            if (in == null) {
                throw new IllegalArgumentException("Test data file not found: src/test/resources/" + classpathPath);
            }
            return MAPPER.readValue(in, type);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read test data " + classpathPath, e);
        }
    }
}
