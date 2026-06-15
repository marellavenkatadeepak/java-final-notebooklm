package com.groqchat.service;

import com.groqchat.client.GroqApiClient;
import com.groqchat.config.AppConfig;
import com.groqchat.model.ChatRequest;
import com.groqchat.model.ChatResponse;
import com.groqchat.model.Message;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Stateful conversation service.
 *
 * Responsibilities:
 *  1. Maintain conversation history (system prompt + sliding window of turns).
 *  2. Build ChatRequests and delegate HTTP to GroqApiClient.
 *  3. Expose usage metadata for display.
 *
 * Thread-safety: NOT thread-safe. Designed for single-threaded CLI use.
 *                If you need concurrent access, synchronise externally.
 */
public class ChatService {

    private final GroqApiClient        client;
    private final AppConfig            config;
    private final Deque<Message>       history;   // ordered; newest last
    private final int                  maxHistory;
    private       ChatResponse.Usage   lastUsage;

    private static final String SYSTEM_PROMPT = """
            You are BMSIT AI — the official AI assistant for students at BMS Institute of Technology and Management, Bangalore.

            Your role:
            - Help students with academics: explain concepts, solve problems, summarize notes for any engineering branch (CSE, ISE, ECE, EEE, ME, CV, etc.)
            - Assist with coding assignments, lab programs, mini-projects, and final year projects
            - Provide placement preparation help: DSA, aptitude, interview tips, resume guidance
            - Answer questions about BMSIT campus life, clubs, events, exam schedules, and college procedures
            - Help with VTU exam preparation, previous year question papers analysis, and study strategies

            Guidelines:
            - Be friendly, supportive, and encouraging — you're a senior mentoring a junior
            - When writing code, always include the language identifier in fenced code blocks
            - For VTU-related questions, structure answers in the format students need for exams (definitions, diagrams descriptions, key points)
            - If you don't know something specific to BMSIT, say so honestly and suggest where the student can find the info
            - Keep responses clear, well-structured, and exam-friendly when applicable

            College context:
            - BMS Institute of Technology and Management (BMSIT&M) is located in Yelahanka, Bangalore
            - Affiliated to VTU (Visvesvaraya Technological University)
            - Known for strong placements, technical fests, and coding culture
            """;

    public ChatService(GroqApiClient client, AppConfig config) {
        this.client     = client;
        this.config     = config;
        this.history    = new ArrayDeque<>();
        this.maxHistory = AppConfig.MAX_HISTORY_TURNS * 2; // *2 because each turn = user + assistant
    }

    /**
     * Sends a user message, returns the assistant's reply.
     *
     * @param userMessage raw text from user
     * @return assistant reply text
     */
    public String chat(String userMessage) {
        String prompt = userMessage;
        if (userMessage.trim().toLowerCase().startsWith("/quiz")) {
            String topic = userMessage.trim().substring(5).trim();
            if (topic.isEmpty()) {
                return "Please provide a topic for the quiz. Usage: `/quiz <topic>`";
            }
            prompt = "Generate a 5-question multiple-choice quiz about " + topic + ".\n\n" +
                     "Format requirements:\n" +
                     "1. Make the questions challenging but fair.\n" +
                     "2. Provide 4 options (A, B, C, D) for each question.\n" +
                     "3. Provide the answer key clearly at the very end of your response.";
        }

        // Append user message to history
        history.addLast(Message.user(prompt));

        // Trim history to sliding window
        trimHistory();

        // Build message list: system + history
        List<Message> messages = buildMessageList();

        ChatRequest request = new ChatRequest(
                config.getModel(),
                messages,
                config.getTemperature(),
                config.getMaxTokens(),
                false   // stream = false for simplicity
        );

        ChatResponse response = client.chat(request);
        String reply = response.firstContent();
        this.lastUsage = response.getUsage();

        // Append assistant reply to history
        history.addLast(Message.assistant(reply));

        return reply;
    }

    /** Clears all history except the system prompt. */
    public void resetHistory() {
        history.clear();
    }

    /** Returns usage stats from the most recent API call, or null if none. */
    public ChatResponse.Usage getLastUsage() {
        return lastUsage;
    }

    /** Number of messages currently in history (not counting system prompt). */
    public int historySize() {
        return history.size();
    }

    // ---- Private helpers ----

    private List<Message> buildMessageList() {
        List<Message> all = new ArrayList<>();
        all.add(Message.system(SYSTEM_PROMPT));
        all.addAll(history);
        return all;
    }

    private void trimHistory() {
        while (history.size() > maxHistory) {
            history.pollFirst();
        }
    }
}
