package com.example.todo;

public enum Priority {
    LOW,
    MEDIUM,
    HIGH;

    public static Priority parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return MEDIUM;
        }
        return switch (raw.trim().toUpperCase()) {
            case "LOW", "L" -> LOW;
            case "MEDIUM", "MED", "M" -> MEDIUM;
            case "HIGH", "H" -> HIGH;
            default -> throw new IllegalArgumentException(
                    "Invalid priority '" + raw + "' (use low, medium, or high)."
            );
        };
    }
}