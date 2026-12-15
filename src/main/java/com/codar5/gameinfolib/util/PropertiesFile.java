package com.codar5.gameinfolib.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

public final class PropertiesFile {

    private final File file;

    public PropertiesFile(File file) {
        this.file = file;
    }

    public PropertiesFile(String path) {
        this(new File(path));
    }

    public File file() {
        return this.file;
    }

    public boolean exists() {
        return this.file.exists();
    }

    public Properties load() {
        Properties properties = new Properties();
        if (!this.file.exists()) {
            save(properties);
            return properties;
        }
        try (InputStream input = new FileInputStream(this.file)) {
            properties.load(input);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return properties;
    }

    public void save(Properties properties) {
        File parent = this.file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (OutputStream output = new FileOutputStream(this.file)) {
            properties.store(output, null);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static boolean getBoolean(Properties properties, String key, boolean fallback) {
        return Boolean.parseBoolean(properties.getProperty(key, Boolean.toString(fallback)));
    }

    public static int getInt(Properties properties, String key, int fallback) {
        try {
            return Integer.parseInt(properties.getProperty(key, Integer.toString(fallback)));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
