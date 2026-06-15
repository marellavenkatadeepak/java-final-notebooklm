package com.groqchat.model;

import java.util.Objects;

/**
 * Immutable representation of a single chat message (role + content).
 * Roles: "system" | "user" | "assistant"
 */
public final class Message {

    private final String role;
    private final String content;

    public Message(String role, String content) {
        this.role    = Objects.requireNonNull(role,    "role must not be null");
        this.content = Objects.requireNonNull(content, "content must not be null");
    }

    public static Message system(String content)    { return new Message("system",    content); }
    public static Message user(String content)      { return new Message("user",      content); }
    public static Message assistant(String content) { return new Message("assistant", content); }

    public String getRole()    { return role; }
    public String getContent() { return content; }

    @Override
    public String toString() {
        return "[" + role.toUpperCase() + "]: " + content;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Message m)) return false;
        return role.equals(m.role) && content.equals(m.content);
    }

    @Override
    public int hashCode() { return Objects.hash(role, content); }
}
