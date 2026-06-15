package com.groqchat.web;

import com.groqchat.client.GroqApiClient;
import com.groqchat.config.AppConfig;
import com.groqchat.exception.GroqApiException;
import com.groqchat.service.ChatService;
import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.json.JavalinJackson;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Javalin-based web server.
 *
 * Routes:
 *   GET  /              → serves the chat UI (index.html)
 *   POST /api/chat      → accepts {sessionId, message}, returns {reply, usage}
 *   POST /api/reset     → clears history for a session
 *   GET  /api/health    → health check
 *
 * Session management:
 *   Each browser tab gets its own sessionId (UUID) managed client-side.
 *   Each session has its own ChatService instance with independent history.
 */
public class WebServer {

    private static final int PORT = 7070;

    private final AppConfig config;
    private final GroqApiClient apiClient;
    // sessionId → its own ChatService (own conversation history)
    private final ConcurrentHashMap<String, ChatService> sessions = new ConcurrentHashMap<>();

    public WebServer(AppConfig config, GroqApiClient apiClient) {
        this.config    = config;
        this.apiClient = apiClient;
    }

    public void start() {
        Javalin app = Javalin.create(cfg -> {
            cfg.staticFiles.add("/public");           // serves index.html from resources/public
            cfg.jsonMapper(new JavalinJackson());
            cfg.bundledPlugins.enableCors(cors -> cors.addRule(r -> r.anyHost()));
        });

        app.get("/api/health", ctx -> ctx.json(Map.of(
                "status", "ok",
                "model", config.getModel()
        )));

        app.post("/api/chat", this::handleChat);
        app.post("/api/reset", this::handleReset);

        app.start(PORT);

        System.out.println("\n  ✅ Web UI running at: http://localhost:" + PORT);
        System.out.println("  📌 Press Ctrl+C to stop\n");
    }

    // ---- Handlers ----

    private void handleChat(Context ctx) {
        var req = ctx.bodyAsClass(ChatApiRequest.class);
        if (req.message() == null || req.message().isBlank()) {
            ctx.status(400).json(Map.of("error", "message must not be blank"));
            return;
        }

        String sessionId = (req.sessionId() == null || req.sessionId().isBlank())
                ? UUID.randomUUID().toString()
                : req.sessionId();

        ChatService service = sessions.computeIfAbsent(sessionId,
                id -> new ChatService(apiClient, config));

        try {
            long start = System.currentTimeMillis();
            String reply = service.chat(req.message());
            long elapsed = System.currentTimeMillis() - start;

            var usage = service.getLastUsage();
            ctx.json(new ChatApiResponse(
                    sessionId,
                    reply,
                    elapsed,
                    usage != null ? usage.getPromptTokens()     : 0,
                    usage != null ? usage.getCompletionTokens() : 0
            ));
        } catch (GroqApiException e) {
            ctx.status(e.isRetryable() ? 429 : 500)
               .json(Map.of("error", e.getMessage()));
        }
    }

    private void handleReset(Context ctx) {
        var req = ctx.bodyAsClass(ResetRequest.class);
        if (req.sessionId() != null) {
            ChatService svc = sessions.get(req.sessionId());
            if (svc != null) svc.resetHistory();
        }
        ctx.json(Map.of("status", "cleared"));
    }

    // ---- DTO records ----

    record ChatApiRequest(String sessionId, String message) {}
    record ResetRequest(String sessionId) {}
    record ChatApiResponse(
            String sessionId,
            String reply,
            long elapsedMs,
            int promptTokens,
            int completionTokens
    ) {}
}
