package com.groqchat.model;

import java.util.List;

/**
 * Payload sent to Groq's /chat/completions endpoint.
 * Field names match the JSON contract exactly (Gson serialises them as-is).
 */
public final class ChatRequest {

    private final String        model;
    private final List<Message> messages;
    private final double        temperature;
    private final int           max_tokens;   // snake_case = JSON key
    private final boolean       stream;

    public ChatRequest(String model, List<Message> messages,
                       double temperature, int maxTokens, boolean stream) {
        this.model       = model;
        this.messages    = List.copyOf(messages);
        this.temperature = temperature;
        this.max_tokens  = maxTokens;
        this.stream      = stream;
    }

    // Getters (used by Gson reflectively – kept for clarity)
    public String        getModel()       { return model; }
    public List<Message> getMessages()    { return messages; }
    public double        getTemperature() { return temperature; }
    public int           getMaxTokens()   { return max_tokens; }
    public boolean       isStream()       { return stream; }
}
