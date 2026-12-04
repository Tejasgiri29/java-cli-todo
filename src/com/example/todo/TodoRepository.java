package com.example.todo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class TodoRepository {
    private final Path filePath;

    public TodoRepository(Path filePath) {
        this.filePath = filePath;
    }

    public List<Todo> loadAll() throws IOException {
        if (Files.notExists(filePath)) {
            return new ArrayList<>();
        }
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        List<Todo> todos = new ArrayList<>();
        for (String line : lines) {
            if (!line.isBlank()) {
                todos.add(Todo.fromLine(line));
            }
        }
        return todos;
    }

    public void saveAll(List<Todo> todos) throws IOException {
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        List<String> lines = todos.stream().map(Todo::toLine).toList();
        Files.write(
                filePath,
                lines,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING
        );
    }
}
