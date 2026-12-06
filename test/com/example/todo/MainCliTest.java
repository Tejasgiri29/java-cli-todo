package com.example.todo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;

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
    void cliAddEditListDoneDeleteFlow(@TempDir Path tempDir) {
        Path store = tempDir.resolve("todos.txt");
        String todayStr = LocalDate.now().toString();
        String yesterdayStr = LocalDate.now().minusDays(1).toString();
        String tomorrowStr = LocalDate.now().plusDays(1).toString();

        String addedToday = captureStdout(() ->
                Main.run(new String[]{"add", "Ship", "release", "--priority", "high", "--due", todayStr}, store));
        assertTrue(addedToday.contains("Added #1 [HIGH]: Ship release (due " + todayStr + ")"));

        String addedOverdue = captureStdout(() ->
                Main.run(new String[]{"add", "Past", "due", "task", "--priority", "medium", "--due", yesterdayStr}, store));
        assertTrue(addedOverdue.contains("Added #2 [MEDIUM]: Past due task (due " + yesterdayStr + ")"));

        String addedFuture = captureStdout(() ->
                Main.run(new String[]{"add", "Future", "task", "--priority", "low", "--due", tomorrowStr}, store));
        assertTrue(addedFuture.contains("Added #3 [LOW]: Future task (due " + tomorrowStr + ")"));

        String dueTodayOut = captureStdout(() ->
                Main.run(new String[]{"list", "--due-today"}, store));
        assertTrue(dueTodayOut.contains("#1 [HIGH] Ship release"));
        assertFalse(dueTodayOut.contains("#2 [MEDIUM] Past due task"));
        assertFalse(dueTodayOut.contains("#3 [LOW] Future task"));

        String overdueOut = captureStdout(() ->
                Main.run(new String[]{"list", "--overdue"}, store));
        assertTrue(overdueOut.contains("#2 [MEDIUM] Past due task"));
        assertFalse(overdueOut.contains("#1 [HIGH] Ship release"));
        assertFalse(overdueOut.contains("#3 [LOW] Future task"));

        String sortedByDue = captureStdout(() ->
                Main.run(new String[]{"list", "--sort", "due"}, store));
        assertTrue(sortedByDue.indexOf("#2 [MEDIUM] Past due task") < sortedByDue.indexOf("#1 [HIGH] Ship release"));
        assertTrue(sortedByDue.indexOf("#1 [HIGH] Ship release") < sortedByDue.indexOf("#3 [LOW] Future task"));

        String edited = captureStdout(() ->
                Main.run(new String[]{"edit", "1", "--title", "Ship v1.1", "--priority", "low", "--due", "2026-12-12"}, store));
        assertTrue(edited.contains("Updated #1 [LOW]: Ship v1.1 (due 2026-12-12)"));

        String clearedDue = captureStdout(() ->
                Main.run(new String[]{"edit", "1", "--clear-due"}, store));
        assertTrue(clearedDue.contains("Updated #1 [LOW]: Ship v1.1"));
        assertFalse(clearedDue.contains("(due "));

        String filtered = captureStdout(() ->
                Main.run(new String[]{"list", "--low", "--pending"}, store));
        assertTrue(filtered.contains("#1 [LOW] Ship v1.1"));

        String completedOverdue = captureStdout(() ->
                Main.run(new String[]{"done", "2"}, store));
        assertTrue(completedOverdue.contains("Completed #2"));

        String overdueAfterDone = captureStdout(() ->
                Main.run(new String[]{"list", "--overdue"}, store));
        assertTrue(overdueAfterDone.contains("No matching todos found."));

        String deleted = captureStdout(() ->
                Main.run(new String[]{"delete", "3"}, store));
        assertTrue(deleted.contains("Deleted #3"));
    }

    @Test
    void cliHandlesEditErrorsAndInvalidId(@TempDir Path tempDir) {
        Path store = tempDir.resolve("todos.txt");
        Main.run(new String[]{"add", "Sample task"}, store);

        String noFlagsErr = captureStderr(() ->
                Main.run(new String[]{"edit", "1"}, store));
        assertTrue(noFlagsErr.contains("Specify at least one change"));

        String missingTaskErr = captureStderr(() ->
                Main.run(new String[]{"edit", "99", "--priority", "high"}, store));
        assertTrue(missingTaskErr.contains("Todo not found: #99"));

        String badIdErr = captureStderr(() ->
                Main.run(new String[]{"done", "abc"}, store));
        assertTrue(badIdErr.contains("ID must be an integer."));

        String unknownErr = captureStderr(() ->
                Main.run(new String[]{"unknown"}, store));
        assertTrue(unknownErr.contains("Unknown command: unknown"));
    }
}