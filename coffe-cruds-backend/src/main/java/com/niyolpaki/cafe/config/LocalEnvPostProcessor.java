package com.niyolpaki.cafe.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Carga .env.local al arrancar en la máquina de desarrollo.
 * No reemplaza variables que ya existan en el entorno.
 */
public class LocalEnvPostProcessor implements EnvironmentPostProcessor, Ordered {

    static final String DEV_JWT_SECRET = "local-dev-niyolpaki-cafe-jwt-secret-key";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        Path file = findEnvFile();
        if (file == null) {
            return;
        }
        Map<String, Object> loaded = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : parse(file).entrySet()) {
            if (environment.getProperty(entry.getKey()) == null) {
                loaded.put(entry.getKey(), entry.getValue());
            }
        }
        if (environment.getProperty("JWT_SECRET_KEY") == null && !loaded.containsKey("JWT_SECRET_KEY")) {
            loaded.put("JWT_SECRET_KEY", DEV_JWT_SECRET);
        }
        loaded.forEach((key, value) -> {
            if (System.getProperty(key) == null) {
                System.setProperty(key, String.valueOf(value));
            }
        });
        if (!loaded.isEmpty()) {
            environment.getPropertySources().addFirst(new MapPropertySource("localEnvFile", loaded));
        }
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    static Path findEnvFile() {
        Path fromWorkDir = searchUp(Path.of(System.getProperty("user.dir", ".")));
        if (fromWorkDir != null) {
            return fromWorkDir;
        }
        try {
            Path code = Path.of(LocalEnvPostProcessor.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            return searchUp(code);
        } catch (Exception ex) {
            return null;
        }
    }

    private static Path searchUp(Path start) {
        Path dir = start.toAbsolutePath();
        for (int depth = 0; depth < 6 && dir != null; depth++) {
            Path candidate = dir.resolve(".env.local");
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
            dir = dir.getParent();
        }
        return null;
    }

    static Map<String, String> parse(Path file) {
        Map<String, String> values = new LinkedHashMap<>();
        try {
            for (String line : Files.readAllLines(file)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#") || !trimmed.contains("=")) {
                    continue;
                }
                int split = trimmed.indexOf('=');
                String key = trimmed.substring(0, split).trim();
                String value = stripQuotes(trimmed.substring(split + 1).trim());
                if (!key.isEmpty()) {
                    values.put(key, value);
                }
            }
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo leer " + file, ex);
        }
        return values;
    }

    private static String stripQuotes(String value) {
        if (value.length() >= 2) {
            char start = value.charAt(0);
            char end = value.charAt(value.length() - 1);
            if ((start == '"' && end == '"') || (start == '\'' && end == '\'')) {
                return value.substring(1, value.length() - 1);
            }
        }
        return value;
    }
}
