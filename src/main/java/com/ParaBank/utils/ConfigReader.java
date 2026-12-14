package com.ParaBank.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Reads values from config.properties. */
public class ConfigReader {

	private static final Properties PROPERTIES = load();

	private static Properties load() {
		Properties properties = new Properties();
		try (InputStream file = ConfigReader.class.getResourceAsStream("/config.properties")) {
			properties.load(file);
		} catch (IOException e) {
			throw new IllegalStateException("Could not read config.properties", e);
		}
		return properties;
	}

	/** A value given on the command line (-Dbrowser=edge) wins over the one in the file. */
	public static String get(String key) {
		String value = System.getProperty(key, PROPERTIES.getProperty(key));
		if (value == null) {
			throw new IllegalArgumentException("No such setting: " + key);
		}
		return value.trim();
	}
}
