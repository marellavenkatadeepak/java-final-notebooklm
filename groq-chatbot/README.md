# 🤖 Groq AI Chatbot (Java)

The default entry point serves the browser UI at `http://localhost:7070` through Javalin. Run these commands from `groq-chatbot/`. See the [root guide](../README.md) for verification steps.

## 🚀 Quick Start

### Prerequisites

- Java 17+ ([Download Temurin](https://adoptium.net/temurin/releases/?version=17))
- Maven 3.8+ ([Download](https://maven.apache.org/download.cgi))
- A Groq API key ([console.groq.com/keys](https://console.groq.com/keys))

### 1. Configure your API key

```bash
# Copy the example env file
copy .env.example .env

# Edit .env and set your key:
# GROQ_API_KEY=gsk_your_key_here
```

### 2. Build

```bash
mvn clean package
```

This produces a fat JAR: `target/groq-chatbot-1.0.0.jar`

### 3. Run

**Windows (one-click):**
```
run.bat
```

**Cross-platform:**
```bash
java -jar target/groq-chatbot-1.0.0.jar
```

---

## Optional console implementation

These commands belong to `ChatConsole`. The packaged application starts the web server.

| Command | Description |
|---------|-------------|
| `/help` | Show available commands |
| `/reset` | Clear conversation history |
| `/usage` | Show token usage from last call |
| `/model` | Display active model name |
| `/exit` | Quit the chatbot |

---

## ⚙️ Configuration (`.env`)

| Variable | Default | Description |
|----------|---------|-------------|
| `GROQ_API_KEY` | *(required)* | Your Groq API key |
| `GROQ_MODEL` | `llama3-8b-8192` | Model to use |
| `GROQ_TEMPERATURE` | `0.7` | Creativity (0.0–1.0) |
| `GROQ_MAX_TOKENS` | `1024` | Max tokens per response |

**Available models:**

| Model | Speed | Quality |
|-------|-------|---------|
| `llama3-8b-8192` | ⚡ Fastest | Good |
| `llama3-70b-8192` | 🚀 Fast | Better |
| `mixtral-8x7b-32768` | 🏎️ Fast | Great reasoning |
| `gemma-7b-it` | ⚡ Fast | Good |

---

## 🏗️ Architecture

```
Main.java
  └─ AppConfig        (reads .env → typed config)
  └─ GroqApiClient    (OkHttp + Gson HTTP client)
  └─ WebServer        (browser UI, health, chat and reset endpoints)
```

**Package structure:**
```
com.groqchat/
├── Main.java
├── web/WebServer.java
├── config/AppConfig.java
├── model/
│   ├── Message.java
│   ├── ChatRequest.java
│   └── ChatResponse.java
├── client/GroqApiClient.java
├── service/ChatService.java
├── exception/GroqApiException.java
└── ui/ChatConsole.java
```

---

## 🧪 Running Tests

```bash
mvn test
```

---

## 🔒 Security Notes

- `.env` is in `.gitignore` — **never committed**
- Use `.env.example` as the template in version control
- Rotate your API key at [console.groq.com](https://console.groq.com) if ever exposed
