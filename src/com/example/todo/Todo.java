package com.example.todo;

import java.time.Instant;
import java.time.LocalDate;

public record Todo(
        int id,
        String title,
        boolean completed,
        Instant createdAt,
        Priority priority,
        LocalDate dueDate
) {
    public Todo {
        priority = priority == null ? Priority.MEDIUM : priority;
    }

    public Todo withCompleted(boolean done) {
        return new Todo(id, title, done, createdAt, priority, dueDate);
    }

    public Todo withDetails(String newTitle, Priority newPriority, LocalDate newDueDate) {
        return new Todo(
                id,
                newTitle != null ? newTitle : title,
                completed,
                createdAt,
                newPriority != null ? newPriority : priority,
                newDueDate
        );
    }

    public String toLine() {
        String safeTitle = title.replace("|", "/").replace("\n", " ").replace("\r", " ");
        String dueStr = dueDate == null ? "NONE" : dueDate.toString();
        return id + "|" + completed + "|" + createdAt.toString() + "|" + priority.name() + "|" + dueStr + "|" + safeTitle;
    }

    public static Todo fromLine(String line) {
        String[] parts = line.split("\\|", 6);
        if (parts.length == 4) {
            int id = Integer.parseInt(parts[0]);
            boolean completed = Boolean.parseBoolean(parts[1]);
            Instant createdAt = Instant.parse(parts[2]);
            String title = parts[3];
            return new Todo(id, title, completed, createdAt, Priority.MEDIUM, null);
        }
        if (parts.length < 6) {
            throw new IllegalArgumentException("Malformed todo line: " + line);
        }
        int id = Integer.parseInt(parts[0]);
        boolean completed = Boolean.parseBoolean(parts[1]);
        Instant createdAt = Instant.parse(parts[2]);
        Priority priority = Priority.parse(parts[3]);
        LocalDate dueDate = "NONE".equalsIgnoreCase(parts[4].trim()) || parts[4].isBlank()
                ? null
                : LocalDate.parse(parts[4].trim());
        String title = parts[5];
        return new Todo(id, title, completed, createdAt, priority, dueDate);
    }
}