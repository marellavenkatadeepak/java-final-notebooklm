package com.groqchat.ui;

import com.groqchat.exception.GroqApiException;
import com.groqchat.service.ChatService;

import java.util.Scanner;

/**
 * Interactive CLI front-end for the chatbot.
 *
 * Commands (typed as the user input):
 *   /exit   → quit
 *   /reset  → clear conversation history
 *   /usage  → show token usage from last request
 *   /model  → show active model
 *   /quiz   → generate a quiz on a topic
 *   /help   → show available commands
 */
public class ChatConsole {

    // ANSI escape codes for a polished terminal look
    private static final String RESET  = "\u001B[0m";
    private static final String BOLD   = "\u001B[1m";
    private static final String CYAN   = "\u001B[36m";
    private static final String GREEN  = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED    = "\u001B[31m";
    private static final String DIM    = "\u001B[2m";
    private static final String BLUE   = "\u001B[34m";

    private final ChatService chatService;
    private final String      modelName;

    public ChatConsole(ChatService chatService, String modelName) {
        this.chatService = chatService;
        this.modelName   = modelName;
    }

    /** Starts the interactive REPL loop. Blocks until user types /exit. */
    public void start() {
        printBanner();

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print(CYAN + BOLD + "\n You  " + RESET + DIM + "› " + RESET);
            System.out.flush();

            if (!scanner.hasNextLine()) break;   // EOF / piped input ended
            String input = scanner.nextLine().trim();

            if (input.isBlank()) continue;

            // Handle slash commands
            if (input.startsWith("/")) {
                if (handleCommand(input)) continue;
                else break;  // /exit returned false
            }

            // Regular chat
            try {
                System.out.println(DIM + "\n  ⟳  Thinking..." + RESET);

                long start  = System.currentTimeMillis();
                String reply = chatService.chat(input);
                long   elapsed = System.currentTimeMillis() - start;

                System.out.println(GREEN + BOLD + "\n 🤖 Groq " + RESET + DIM + "› " + RESET);
                printWrapped(reply, "    ");
                System.out.printf(DIM + "\n    ─── %.2fs · %s%n" + RESET,
                        elapsed / 1000.0, usageSummary());

            } catch (GroqApiException e) {
                System.err.println(RED + "\n  ✗ API Error: " + e.getMessage() + RESET);
                if (e.isRetryable()) {
                    System.err.println(YELLOW + "  → This is a transient error. Try again in a moment." + RESET);
                }
            } catch (Exception e) {
                System.err.println(RED + "\n  ✗ Unexpected error: " + e.getMessage() + RESET);
            }
        }

        printGoodbye();
    }

    // ---- Command handling ----

    /** Returns false when the loop should exit. */
    private boolean handleCommand(String cmd) {
        return switch (cmd.toLowerCase()) {
            case "/exit", "/quit", "/bye" -> {
                yield false;
            }
            case "/reset", "/clear" -> {
                chatService.resetHistory();
                System.out.println(YELLOW + "\n  ✓ Conversation history cleared." + RESET);
                yield true;
            }
            case "/usage" -> {
                var usage = chatService.getLastUsage();
                if (usage == null) {
                    System.out.println(DIM + "\n  No requests made yet." + RESET);
                } else {
                    System.out.println(DIM + "\n  " + usage + RESET);
                }
                yield true;
            }
            case "/model" -> {
                System.out.println(DIM + "\n  Active model: " + BLUE + modelName + RESET);
                yield true;
            }
            case "/help" -> {
                printHelp();
                yield true;
            }
            default -> {
                System.out.println(YELLOW + "\n  Unknown command. Type /help for options." + RESET);
                yield true;
            }
        };
    }

    // ---- Print helpers ----

    private void printBanner() {
        System.out.println();
        System.out.println(CYAN + BOLD + "  ╔══════════════════════════════════════╗" + RESET);
        System.out.println(CYAN + BOLD + "  ║        Groq AI Chatbot  🚀           ║" + RESET);
        System.out.println(CYAN + BOLD + "  ╚══════════════════════════════════════╝" + RESET);
        System.out.println(DIM  + "  Model  : " + RESET + BLUE + modelName + RESET);
        System.out.println(DIM  + "  Commands: /help  /reset  /quiz  /usage  /exit" + RESET);
        System.out.println(DIM  + "  ──────────────────────────────────────" + RESET);
    }

    private void printHelp() {
        System.out.println();
        System.out.println(BOLD + "  Available commands:" + RESET);
        System.out.println(DIM  + "  /help   " + RESET + "→ Show this help message");
        System.out.println(DIM  + "  /reset  " + RESET + "→ Clear conversation history");
        System.out.println(DIM  + "  /usage  " + RESET + "→ Show token usage from last call");
        System.out.println(DIM  + "  /model  " + RESET + "→ Show the active model name");
        System.out.println(DIM  + "  /quiz   " + RESET + "→ Generate a 5-question quiz on a topic");
        System.out.println(DIM  + "  /exit   " + RESET + "→ Quit the chatbot");
    }

    private void printGoodbye() {
        System.out.println();
        System.out.println(CYAN + BOLD + "  Goodbye! 👋" + RESET);
        System.out.println();
    }

    /** Prints text with a given indent prefix, preserving existing newlines. */
    private void printWrapped(String text, String indent) {
        for (String line : text.split("\n")) {
            System.out.println(indent + line);
        }
    }

    private String usageSummary() {
        var usage = chatService.getLastUsage();
        if (usage == null) return "";
        return String.format("↑%d ↓%d tokens", usage.getPromptTokens(), usage.getCompletionTokens());
    }
}
