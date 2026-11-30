package ru.mifi.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class AppConfig {
    private static AppConfig instance;
    private final Properties properties;

    private AppConfig() {
        properties = new Properties();
        // Загружаем файл из корня проекта
        try (FileInputStream fis = new FileInputStream("config.properties")) {
            properties.load(fis);
        } catch (IOException e) {
            System.err.println("Не найден config.properties, используются настройки по умолчанию.");
            properties.setProperty("link.default.ttl.minutes", "1440");
            properties.setProperty("link.default.max.clicks", "10");
            properties.setProperty("link.code.length", "6");
        }
    }

    public static AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    public int getDefaultTtlMinutes() {
        return Integer.parseInt(properties.getProperty("link.default.ttl.minutes"));
    }

    public int getDefaultMaxClicks() {
        return Integer.parseInt(properties.getProperty("link.default.max.clicks"));
    }

    public int getCodeLength() {
        return Integer.parseInt(properties.getProperty("link.code.length"));
    }
}