# Groq AI Chatbot - Project Details

## 1. Overview
The **Groq AI Chatbot** is a production-grade Java application that serves as the official AI assistant for BMS Institute of Technology and Management (BMSIT) students. It uses the **Groq API** to deliver blazing fast inference with various models like `llama3`, `mixtral`, and `gemma`.

The application features a hybrid architecture, supporting both a polished ANSI CLI interface and a modern Web UI.

## 2. System Architecture

The application is built with a clean, layered architecture:

- **Config Layer**: `AppConfig` handles loading environment variables from the `.env` file into a strongly typed configuration object.
- **Client Layer**: `GroqApiClient` is a lightweight HTTP client using `OkHttp` and `Gson` to communicate directly with the Groq REST API.
- **Service Layer**: `ChatService` orchestrates the conversation. It maintains state (a sliding window of conversation history) and constructs the final prompt sent to the LLM.
- **UI/Presentation Layer**:
  - **Web Interface**: `WebServer` uses Javalin to serve a beautiful, responsive frontend built with Vanilla JS, CSS, and HTML. It exposes REST APIs (`/api/chat`, `/api/reset`, `/api/health`) consumed by the frontend.
  - **CLI Interface**: `ChatConsole` provides an interactive REPL with ANSI colors, slash commands, and token usage statistics.

## 3. Technology Stack
- **Java 17+**: Core programming language.
- **Maven**: Build and dependency management.
- **Javalin**: Lightweight web framework for serving the Web UI and API.
- **OkHttp**: For making asynchronous HTTP calls to the Groq API.
- **Gson**: JSON serialization and deserialization.
- **Vanilla JS/CSS/HTML**: Frontend interface with no heavy frameworks, customized with CSS variables and animations.
- **Marked.js & Highlight.js**: Client-side rendering of Markdown and syntax highlighting.
- **JUnit 5 & Mockito**: For unit testing.

## 4. State Management and Data Flow
- **Web Sessions**: The frontend generates a unique `sessionId` (UUID) per browser tab. The `WebServer` maintains a `ConcurrentHashMap` mapping each `sessionId` to a dedicated `ChatService` instance.
- **History Management**: To stay within the LLM's context window, `ChatService` implements a sliding window algorithm (keeping the last 20 turns) while prepending a fixed `SYSTEM_PROMPT` containing instructions and context about BMSIT.
- **Token Usage**: Each request returns token usage statistics (prompt vs. completion tokens) which are tracked and displayed in both the CLI and Web UI to monitor API costs.

## 5. Quiz Generator Feature
The chatbot includes an automatic quiz generation capability. Users can invoke this by:
1. Typing `/quiz <topic>` in the chat or CLI.
2. Clicking the **"🎯 Generate a Quiz"** suggestion in the Web UI.

When invoked, the system bypasses normal chat rules and sends a specialized prompt to generate a highly structured 5-question multiple-choice quiz, complete with an answer key at the end.

## 6. Setup and Configuration
Configuration is managed via a `.env` file located in the project root:
- `GROQ_API_KEY`: Your authentication token from the Groq console.
- `GROQ_MODEL`: Model ID to use (e.g., `llama3-8b-8192`).
- `GROQ_TEMPERATURE`: Creativity parameter between 0.0 and 1.0.
- `GROQ_MAX_TOKENS`: The maximum number of tokens allowed per response.

The build process is automated using Maven: `mvn clean package`. The resulting fat JAR can be run directly via `java -jar target/groq-chatbot-1.0.0.jar` or using the provided `run.bat` helper script.
