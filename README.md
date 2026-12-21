# Java NotebookLM · Groq chatbot

A browser-based chat application with a Java 17 backend. The [entry point](groq-chatbot/src/main/java/com/groqchat/Main.java) starts Javalin on port 7070. The repository name refers to the course project. It does not imply integration with Google NotebookLM.

```mermaid
flowchart LR
    Browser --> Server[Javalin]
    Server --> Client[Groq API client]
    Client --> Groq
```

## Run locally

Install JDK 17 and Maven 3.8+ and obtain a Groq API key. From the repository root, locate `groq-chatbot/` and copy `.env.example` to `.env`. Set `GROQ_API_KEY` locally. Keep this file private.

```sh
cd groq-chatbot
mvn clean package
java -jar target/groq-chatbot-1.0.0.jar
```

Open `http://localhost:7070`. Check `GET /api/health`, send a short message and reset the conversation. The health endpoint alone cannot establish provider availability.

## Tests and scope

Run `mvn test` in `groq-chatbot/`. [MessageTest](groq-chatbot/src/test/java/com/groqchat/model/MessageTest.java) checks the message model. Live replies require network access and provider quota. See the [configuration guide](groq-chatbot/README.md).

Individual project by Marella Venkata Deepak.
