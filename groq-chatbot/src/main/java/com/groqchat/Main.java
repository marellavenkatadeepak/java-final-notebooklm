package com.groqchat;

import com.groqchat.client.GroqApiClient;
import com.groqchat.config.AppConfig;
import com.groqchat.web.WebServer;

/**
 * Application entry point — starts the web server.
 */
public class Main {

    public static void main(String[] args) {
        try {
            AppConfig config = AppConfig.load();

            // GroqApiClient is kept alive for the server's lifetime
            GroqApiClient apiClient = new GroqApiClient(config);

            WebServer server = new WebServer(config, apiClient);
            server.start();

            // Block forever (Javalin manages its own thread pool)
            Thread.currentThread().join();

        } catch (IllegalStateException e) {
            System.err.println("\n  ✗ Configuration Error:\n  " + e.getMessage() + "\n");
            System.exit(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.err.println("\n  ✗ Fatal Error: " + e.getMessage());
            e.printStackTrace(System.err);
            System.exit(2);
        }
    }
}
