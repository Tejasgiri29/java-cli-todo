package com.example.todo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class MainCliTest {

    private String captureStdout(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out, true, StandardCharsets.UTF_8));
        try {
            action.run();
        } finally {
            System.setOut(original);
        }
        return out.toString(StandardCharsets.UTF_8);
    }

    private String captureStderr(Runnable action) {
        PrintStream original = System.err;
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        System.setErr(new PrintStream(err, true, StandardCharsets.UTF_8));
        try {
            action.run();
        } finally {
            System.setErr(original);
        }
        return err.toString(StandardCharsets.UTF_8);
    }

    @Test
    void cliAddListDoneDeleteFlow(@TempDir Path tempDir) {
        Path store = tempDir.resolve("todos.txt");

        String addedHigh = captureStdout(() ->
                Main.run(new String[]{"add", "Ship", "release", "--priority", "high", "--due", "2026-12-05"}, store));
        assertTrue(addedHigh.contains("Added #1 [HIGH]: Ship release (due 2026-12-05)"));

        String addedLow = captureStdout(() ->
                Main.run(new String[]{"add", "Tidy", "notes", "-p", "low"}, store));
        assertTrue(addedLow.contains("Added #2 [LOW]: Tidy notes"));

        String filtered = captureStdout(() ->
                Main.run(new String[]{"list", "--high", "--pending"}, store));
        assertTrue(filtered.contains("#1 [HIGH] Ship release"));
        assertFalse(filtered.contains("#2 [LOW] Tidy notes"));

        String completed = captureStdout(() ->
                Main.run(new String[]{"done", "1"}, store));
        assertTrue(completed.contains("Completed #1"));

        String afterCompleteFilter = captureStdout(() ->
                Main.run(new String[]{"list", "--high", "--pending"}, store));
        assertTrue(afterCompleteFilter.contains("No matching todos found."));

        String deleted = captureStdout(() ->
                Main.run(new String[]{"delete", "2"}, store));
        assertTrue(deleted.contains("Deleted #2"));
    }

    @Test
    void cliHandlesInvalidIdAndUnknownCommand(@TempDir Path tempDir) {
        Path store = tempDir.resolve("todos.txt");

        String badIdErr = captureStderr(() ->
                Main.run(new String[]{"done", "abc"}, store));
        assertTrue(badIdErr.contains("ID must be an integer."));

        String unknownErr = captureStderr(() ->
                Main.run(new String[]{"unknown"}, store));
        assertTrue(unknownErr.contains("Unknown command: unknown"));
    }
}