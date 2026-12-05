package com.example.todo;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class TodoService {
    public record Filter(
            Boolean completed,
            Priority priority,
            boolean dueToday,
            boolean overdue
    ) {
        public static Filter none() {
            return new Filter(null, null, false, false);
        }

        public boolean matches(Todo todo, LocalDate today) {
            if (completed != null && todo.completed() != completed) {
                return false;
            }
            if (priority != null && todo.priority() != priority) {
                return false;
            }
            if (dueToday) {
                if (todo.dueDate() == null || !todo.dueDate().equals(today)) {
                    return false;
                }
            }
            if (overdue) {
                if (todo.completed() || todo.dueDate() == null || !todo.dueDate().isBefore(today)) {
                    return false;
                }
            }
            return true;
        }
    }

    private final TodoRepository repository;

    public TodoService(TodoRepository repository) {
        this.repository = repository;
    }

    public Todo add(String title) throws IOException {
        return add(title, Priority.MEDIUM, null);
    }

    public Todo add(String title, Priority priority, LocalDate dueDate) throws IOException {
        String trimmed = title == null ? "" : title.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Todo title cannot be empty.");
        }
        List<Todo> todos = repository.loadAll();
        int nextId = todos.stream().mapToInt(Todo::id).max().orElse(0) + 1;
        Todo created = new Todo(nextId, trimmed, false, Instant.now(), priority, dueDate);
        todos.add(created);
        repository.saveAll(todos);
        return created;
    }

    public List<Todo> list() throws IOException {
        return repository.loadAll();
    }

    public List<Todo> list(Filter filter, LocalDate today) throws IOException {
        Filter active = filter == null ? Filter.none() : filter;
        LocalDate referenceDate = today == null ? LocalDate.now() : today;
        return repository.loadAll().stream()
                .filter(todo -> active.matches(todo, referenceDate))
                .toList();
    }

    public Optional<Todo> edit(int id, String newTitle, Priority newPriority, boolean updateDueDate, LocalDate newDueDate) throws IOException {
        String resolvedTitle = null;
        if (newTitle != null) {
            String trimmed = newTitle.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("Todo title cannot be empty.");
            }
            resolvedTitle = trimmed;
        }

        List<Todo> todos = repository.loadAll();
        for (int i = 0; i < todos.size(); i++) {
            Todo current = todos.get(i);
            if (current.id() == id) {
                LocalDate resolvedDue = updateDueDate ? newDueDate : current.dueDate();
                Todo updated = current.withDetails(resolvedTitle, newPriority, resolvedDue);
                todos.set(i, updated);
                repository.saveAll(todos);
                return Optional.of(updated);
            }
        }
        return Optional.empty();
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