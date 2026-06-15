package com.groqchat.config;

import io.github.cdimascio.dotenv.Dotenv;
import io.github.cdimascio.dotenv.DotenvException;

/**
 * Centralized application configuration.
 * Reads from .env file or system environment variables.
 * Priority: System Env > .env file > defaults.
 */
public final class AppConfig {

    // ---- Groq API settings ----
    public static final String GROQ_API_URL   = "https://api.groq.com/openai/v1/chat/completions";
    public static final int    CONNECT_TIMEOUT = 10;  // seconds
    public static final int    READ_TIMEOUT    = 60;  // seconds

    // ---- Model defaults ----
    public static final String DEFAULT_MODEL       = "llama-3.3-70b-versatile";
    public static final double DEFAULT_TEMPERATURE = 0.7;
    public static final int    DEFAULT_MAX_TOKENS  = 1024;

    // ---- History ----
    public static final int MAX_HISTORY_TURNS = 20; // keeps last N user+assistant pairs

    private final String  apiKey;
    private final String  model;
    private final double  temperature;
    private final int     maxTokens;

    private AppConfig(String apiKey, String model, double temperature, int maxTokens) {
        this.apiKey      = apiKey;
        this.model       = model;
        this.temperature = temperature;
        this.maxTokens   = maxTokens;
    }

    /**
     * Factory method – loads config from environment.
     * @throws IllegalStateException if GROQ_API_KEY is missing
     */
    public static AppConfig load() {
        Dotenv dotenv;
        try {
            dotenv = Dotenv.configure().ignoreIfMissing().load();
        } catch (DotenvException e) {
            dotenv = Dotenv.configure().ignoreIfMissing().load();
        }

        String apiKey = resolve(dotenv, "GROQ_API_KEY", null);
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                "GROQ_API_KEY is not set.\n" +
                "  → Add it to a .env file: GROQ_API_KEY=gsk_...\n" +
                "  → Or export it:          set GROQ_API_KEY=gsk_..."
            );
        }

        String model       = resolve(dotenv, "GROQ_MODEL",       DEFAULT_MODEL);
        double temperature = Double.parseDouble(resolve(dotenv, "GROQ_TEMPERATURE", String.valueOf(DEFAULT_TEMPERATURE)));
        int    maxTokens   = Integer.parseInt(resolve(dotenv, "GROQ_MAX_TOKENS",   String.valueOf(DEFAULT_MAX_TOKENS)));

        return new AppConfig(apiKey, model, temperature, maxTokens);
    }

    private static String resolve(Dotenv dotenv, String key, String fallback) {
        // System env takes priority
        String val = System.getenv(key);
        if (val != null && !val.isBlank()) return val;
        // .env file second
        val = dotenv.get(key);
        if (val != null && !val.isBlank()) return val;
        return fallback;
    }

    // ---- Getters ----
    public String  getApiKey()     { return apiKey; }
    public String  getModel()      { return model; }
    public double  getTemperature(){ return temperature; }
    public int     getMaxTokens()  { return maxTokens; }
}
