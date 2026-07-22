package com.qkart.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads values from src/main/resources/config.properties.
 * Used to keep the URL, browser and test data out of the code.
 */
public class ConfigReader {

    private static final Properties PROPERTIES = new Properties();

    // Static block loads the file once when the class is first used.
    static {
        try (InputStream input =
                     ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {

            if (input == null) {
                throw new RuntimeException("config.properties not found on the classpath");
            }
            PROPERTIES.load(input);

        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    /** Return the value for a key, or throw if it is missing. */
    public static String get(String key) {
        String value = PROPERTIES.getProperty(key);
        if (value == null) {
            throw new RuntimeException("Key '" + key + "' not present in config.properties");
        }
        return value.trim();
    }

    /** Return the value for a key as an int. */
    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }
}
