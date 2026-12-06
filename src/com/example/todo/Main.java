package com.example.todo;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Main {
    private static final Path DEFAULT_STORE = Path.of("data", "todos.txt");

    public static void main(String[] args) {
        run(args, DEFAULT_STORE);
    }

    public static void run(String[] args, Path storePath) {
        if (args == null || args.length == 0) {
            printUsage();
            return;
        }

        TodoService service = new TodoService(new TodoRepository(storePath));
        String command = args[0].toLowerCase();

        try {
            switch (command) {
                case "add" -> handleAdd(service, args);
                case "list" -> handleList(service, args);
                case "edit" -> handleEdit(service, args);
                case "done" -> {
                    int id = parseId(args);
                    if (id < 0) return;
                    if (service.complete(id)) {
                        System.out.println("Completed #" + id);
                    } else {
                        System.err.println("Todo not found: #" + id);
                    }
                }
                case "delete" -> {
                    int id = parseId(args);
                    if (id < 0) return;
                    if (service.delete(id)) {
                        System.out.println("Deleted #" + id);
                    } else {
                        System.err.println("Todo not found: #" + id);
                    }
                }
                default -> {
                    System.err.println("Unknown command: " + command);
                    printUsage();
                }
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static void handleAdd(TodoService service, String[] args) throws Exception {
        Priority priority = Priority.MEDIUM;
        LocalDate dueDate = null;
        List<String> titleParts = new ArrayList<>();

        for (int i = 1; i < args.length; i++) {
            String token = args[i];
            switch (token.toLowerCase()) {
                case "--priority", "-p" -> {
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("Missing value after " + token);
                    }
                    priority = Priority.parse(args[++i]);
                }
                case "--due", "-d" -> {
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("Missing date (YYYY-MM-DD) after " + token);
                    }
                    dueDate = parseDate(args[++i]);
                }
                default -> titleParts.add(token);
            }
        }

        String title = String.join(" ", titleParts);
        Todo created = service.add(title, priority, dueDate);
        String dueInfo = created.dueDate() != null ? " (due " + created.dueDate() + ")" : "";
        System.out.println("Added #" + created.id() + " [" + created.priority() + "]: " + created.title() + dueInfo);
    }

    private static void handleList(TodoService service, String[] args) throws Exception {
        Boolean completed = null;
        Priority priority = null;
        boolean dueToday = false;
        boolean overdue = false;
        TodoService.SortBy sortBy = TodoService.SortBy.ID;

        for (int i = 1; i < args.length; i++) {
            String token = args[i].toLowerCase();
            switch (token) {
                case "--pending" -> completed = false;
                case "--completed" -> completed = true;
                case "--due-today" -> dueToday = true;
                case "--overdue" -> overdue = true;
                case "--priority", "-p" -> {
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("Missing value after " + token);
                    }
                    priority = Priority.parse(args[++i]);
                }
                case "--sort", "-s" -> {
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("Missing value after " + token);
                    }
                    sortBy = TodoService.SortBy.parse(args[++i]);
                }
                case "--high" -> priority = Priority.HIGH;
                case "--medium" -> priority = Priority.MEDIUM;
                case "--low" -> priority = Priority.LOW;
                default -> throw new IllegalArgumentException("Unknown list filter: " + args[i]);
            }
        }

        TodoService.Filter filter = new TodoService.Filter(completed, priority, dueToday, overdue);
        List<Todo> todos = service.list(filter, LocalDate.now(), sortBy);
        if (todos.isEmpty()) {
            System.out.println("No matching todos found.");
            return;
        }
        for (Todo todo : todos) {
            String box = todo.completed() ? "[x]" : "[ ]";
            String duePart = todo.dueDate() != null ? " | due: " + todo.dueDate() : "";
            System.out.printf("%s #%d [%s] %s%s%n", box, todo.id(), todo.priority(), todo.title(), duePart);
        }
    }

    private static void handleEdit(TodoService service, String[] args) throws Exception {
        int id = parseId(args);
        if (id < 0) return;

        String newTitle = null;
        Priority newPriority = null;
        boolean updateDueDate = false;
        LocalDate newDueDate = null;
        boolean hasAnyChange = false;

        for (int i = 2; i < args.length; i++) {
            String token = args[i];
            switch (token.toLowerCase()) {
                case "--title", "-t" -> {
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("Missing value after " + token);
                    }
                    newTitle = args[++i];
                    hasAnyChange = true;
                }
                case "--priority", "-p" -> {
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("Missing value after " + token);
                    }
                    newPriority = Priority.parse(args[++i]);
                    hasAnyChange = true;
                }
                case "--due", "-d" -> {
                    if (i + 1 >= args.length) {
                        throw new IllegalArgumentException("Missing date (YYYY-MM-DD) after " + token);
                    }
                    newDueDate = parseDate(args[++i]);
                    updateDueDate = true;
                    hasAnyChange = true;
                }
                case "--clear-due" -> {
                    newDueDate = null;
                    updateDueDate = true;
                    hasAnyChange = true;
                }
                default -> throw new IllegalArgumentException("Unknown edit option: " + args[i]);
            }
        }

        if (!hasAnyChange) {
            throw new IllegalArgumentException("Specify at least one change: --title, --priority, --due, or --clear-due.");
        }

        Optional<Todo> updatedOpt = service.edit(id, newTitle, newPriority, updateDueDate, newDueDate);
        if (updatedOpt.isPresent()) {
            Todo updated = updatedOpt.get();
            String dueInfo = updated.dueDate() != null ? " (due " + updated.dueDate() + ")" : "";
            System.out.println("Updated #" + updated.id() + " [" + updated.priority() + "]: " + updated.title() + dueInfo);
        } else {
            System.err.println("Todo not found: #" + id);
        }
    }

    private static LocalDate parseDate(String raw) {
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date '" + raw + "'. Use YYYY-MM-DD format.");
        }
    }

    private static int parseId(String[] args) {
        if (args.length < 2) {
            System.err.println("Error: provide a numeric task ID.");
            printUsage();
            return -1;
        }
        try {
            return Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            System.err.println("Error: ID must be an integer.");
            return -1;
        }
    }

    private static void printUsage() {
        System.out.println("""
                Usage:
                  todo add <task title> [--priority low|medium|high] [--due YYYY-MM-DD]
                  todo list [--pending|--completed] [--priority low|medium|high|--high|--medium|--low] [--due-today|--overdue] [--sort id|priority|due]
                  todo edit <id> [--title <new title>] [--priority low|medium|high] [--due YYYY-MM-DD | --clear-due]
                  todo done <id>
                  todo delete <id>
                """);
    }
}