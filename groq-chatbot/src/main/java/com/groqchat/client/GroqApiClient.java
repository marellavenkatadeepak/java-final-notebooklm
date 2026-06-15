package com.groqchat.client;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.groqchat.config.AppConfig;
import com.groqchat.exception.GroqApiException;
import com.groqchat.model.ChatRequest;
import com.groqchat.model.ChatResponse;
import okhttp3.*;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Thin HTTP client wrapping the Groq REST API.
 *
 * Design decisions:
 *  - OkHttp chosen for its mature connection pooling & timeout control.
 *  - Gson handles serialisation; FieldNamingPolicy maps camelCase ↔ snake_case.
 *  - Client is intentionally NOT a singleton; callers control its lifetime.
 */
public class GroqApiClient implements AutoCloseable {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient http;
    private final Gson         gson;
    private final String       apiKey;
    private final String       baseUrl;

    public GroqApiClient(AppConfig config) {
        this(config.getApiKey(), AppConfig.GROQ_API_URL,
             AppConfig.CONNECT_TIMEOUT, AppConfig.READ_TIMEOUT);
    }

    /** Package-private constructor for testing with a mock server URL. */
    GroqApiClient(String apiKey, String baseUrl, int connectTimeoutSec, int readTimeoutSec) {
        this.apiKey  = apiKey;
        this.baseUrl = baseUrl;
        this.http = new OkHttpClient.Builder()
                .connectTimeout(connectTimeoutSec, TimeUnit.SECONDS)
                .readTimeout(readTimeoutSec,    TimeUnit.SECONDS)
                .writeTimeout(30,               TimeUnit.SECONDS)
                .build();
        this.gson = new GsonBuilder()
                .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
                .create();
    }

    /**
     * Sends a chat-completion request synchronously.
     *
     * @param request the fully built {@link ChatRequest}
     * @return parsed {@link ChatResponse}
     * @throws GroqApiException on non-2xx or network failures
     */
    public ChatResponse chat(ChatRequest request) {
        String json = gson.toJson(request);

        Request httpRequest = new Request.Builder()
                .url(baseUrl)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .post(RequestBody.create(json, JSON))
                .build();

        try (Response response = http.newCall(httpRequest).execute()) {
            String body = response.body() != null ? response.body().string() : "";

            if (!response.isSuccessful()) {
                throw new GroqApiException(response.code(), body);
            }

            return gson.fromJson(body, ChatResponse.class);

        } catch (IOException e) {
            throw new GroqApiException("Network error communicating with Groq API", e);
        }
    }

    @Override
    public void close() {
        http.dispatcher().executorService().shutdown();
        http.connectionPool().evictAll();
    }
}
