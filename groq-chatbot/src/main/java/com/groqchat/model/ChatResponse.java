package com.groqchat.model;

import java.util.List;

/**
 * Maps the JSON response from Groq's /chat/completions endpoint.
 * Only the fields we actually use are declared; Gson ignores the rest.
 */
public final class ChatResponse {

    private String        id;
    private String        model;
    private List<Choice>  choices;
    private Usage         usage;

    // ---- Inner classes ----

    public static final class Choice {
        private int     index;
        private Message message;
        private String  finish_reason;

        public int     getIndex()        { return index; }
        public Message getMessage()      { return message; }
        public String  getFinishReason() { return finish_reason; }
    }

    public static final class Usage {
        private int prompt_tokens;
        private int completion_tokens;
        private int total_tokens;

        public int getPromptTokens()     { return prompt_tokens; }
        public int getCompletionTokens() { return completion_tokens; }
        public int getTotalTokens()      { return total_tokens; }

        @Override
        public String toString() {
            return String.format("tokens used → prompt:%d  completion:%d  total:%d",
                    prompt_tokens, completion_tokens, total_tokens);
        }
    }

    // ---- Convenience helpers ----

    /** Returns the content of the first choice's message, or empty string. */
    public String firstContent() {
        if (choices == null || choices.isEmpty()) return "";
        Message msg = choices.get(0).getMessage();
        return msg == null ? "" : msg.getContent();
    }

    public String  getId()     { return id; }
    public String  getModel()  { return model; }
    public List<Choice> getChoices() { return choices; }
    public Usage   getUsage()  { return usage; }
}
