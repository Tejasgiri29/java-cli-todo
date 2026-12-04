package com.example.todo;

import java.time.Instant;

public record Todo(int id, String title, boolean completed, Instant createdAt) {
    public Todo withCompleted(boolean done) {
        return new Todo(id, title, done, createdAt);
    }

    public String toLine() {
        String safeTitle = title.replace("|", "/").replace("\n", " ").replace("\r", " ");
        return id + "|" + completed + "|" + createdAt.toString() + "|" + safeTitle;
    }

    public static Todo fromLine(String line) {
        String[] parts = line.split("\\|", 4);
        if (parts.length < 4) {
            throw new IllegalArgumentException("Malformed todo line: " + line);
        }
        int id = Integer.parseInt(parts[0]);
        boolean completed = Boolean.parseBoolean(parts[1]);
        Instant createdAt = Instant.parse(parts[2]);
        String title = parts[3];
        return new Todo(id, title, completed, createdAt);
    }
}
