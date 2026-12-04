package com.example.todo;

import java.io.IOException;
import java.time.Instant;
import java.util.List;

public class TodoService {
    private final TodoRepository repository;

    public TodoService(TodoRepository repository) {
        this.repository = repository;
    }

    public Todo add(String title) throws IOException {
        String trimmed = title == null ? "" : title.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Todo title cannot be empty.");
        }
        List<Todo> todos = repository.loadAll();
        int nextId = todos.stream().mapToInt(Todo::id).max().orElse(0) + 1;
        Todo created = new Todo(nextId, trimmed, false, Instant.now());
        todos.add(created);
        repository.saveAll(todos);
        return created;
    }

    public List<Todo> list() throws IOException {
        return repository.loadAll();
    }

    public boolean complete(int id) throws IOException {
        List<Todo> todos = repository.loadAll();
        for (int i = 0; i < todos.size(); i++) {
            Todo current = todos.get(i);
            if (current.id() == id) {
                todos.set(i, current.withCompleted(true));
                repository.saveAll(todos);
                return true;
            }
        }
        return false;
    }

    public boolean delete(int id) throws IOException {
        List<Todo> todos = repository.loadAll();
        boolean removed = todos.removeIf(todo -> todo.id() == id);
        if (removed) {
            repository.saveAll(todos);
        }
        return removed;
    }
}
