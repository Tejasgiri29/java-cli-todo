package com.example.todo;

import java.nio.file.Path;
import java.util.List;

public class Main {
    private static final Path DEFAULT_STORE = Path.of("data", "todos.txt");

    public static void main(String[] args) {
        if (args.length == 0) {
            printUsage();
            return;
        }

        TodoService service = new TodoService(new TodoRepository(DEFAULT_STORE));
        String command = args[0].toLowerCase();

        try {
            switch (command) {
                case "add" -> {
                    if (args.length < 2) {
                        System.err.println("Error: provide a task title.");
                        printUsage();
                        return;
                    }
                    String title = String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length));
                    Todo created = service.add(title);
                    System.out.println("Added #" + created.id() + ": " + created.title());
                }
                case "list" -> {
                    List<Todo> todos = service.list();
                    if (todos.isEmpty()) {
                        System.out.println("No todos found.");
                        return;
                    }
                    for (Todo todo : todos) {
                        String box = todo.completed() ? "[x]" : "[ ]";
                        System.out.printf("%s #%d - %s%n", box, todo.id(), todo.title());
                    }
                }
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
                  todo add <task title>
                  todo list
                  todo done <id>
                  todo delete <id>
                """);
    }
}
