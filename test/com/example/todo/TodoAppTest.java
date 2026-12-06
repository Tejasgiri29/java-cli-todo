package com.example.todo;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TodoAppTest {

    @TempDir
    Path tempDir;

    @Test
    void todoRoundTripAndSanitization() {
        Instant created = Instant.parse("2026-12-05T10:15:30Z");
        LocalDate due = LocalDate.of(2026, 12, 10);
        Todo original = new Todo(1, "Fix | bug\nnow", false, created, Priority.HIGH, due);

        String line = original.toLine();
        Todo parsed = Todo.fromLine(line);

        assertEquals(1, parsed.id());
        assertEquals("Fix / bug now", parsed.title());
        assertFalse(parsed.completed());
        assertEquals(created, parsed.createdAt());
        assertEquals(Priority.HIGH, parsed.priority());
        assertEquals(due, parsed.dueDate());
    }

    @Test
    void todoParsesLegacyFourFieldLine() {
        String legacy = "4|true|2026-12-01T08:00:00Z|Legacy item";
        Todo parsed = Todo.fromLine(legacy);

        assertEquals(4, parsed.id());
        assertEquals("Legacy item", parsed.title());
        assertTrue(parsed.completed());
        assertEquals(Priority.MEDIUM, parsed.priority());
        assertNull(parsed.dueDate());
    }

    @Test
    void serviceAddCompleteDeleteAndFilters(@TempDir Path dir) throws Exception {
        Path store = dir.resolve("todos.txt");
        TodoService service = new TodoService(new TodoRepository(store));

        LocalDate today = LocalDate.of(2026, 12, 6);
        Todo t1 = service.add("Write tests", Priority.HIGH, today);
        Todo t2 = service.add("Pay bill", Priority.MEDIUM, today.minusDays(2));
        Todo t3 = service.add("Read book", Priority.LOW, null);
        Todo t4 = service.add("Plan sprint", Priority.MEDIUM, today.plusDays(3));

        assertEquals(1, t1.id());
        assertEquals(2, t2.id());
        assertEquals(3, t3.id());
        assertEquals(4, t4.id());

        List<Todo> dueToday = service.list(new TodoService.Filter(null, null, true, false), today);
        assertEquals(1, dueToday.size());
        assertEquals("Write tests", dueToday.get(0).title());

        List<Todo> overdue = service.list(new TodoService.Filter(null, null, false, true), today);
        assertEquals(1, overdue.size());
        assertEquals("Pay bill", overdue.get(0).title());

        assertTrue(service.complete(t2.id()));
        assertTrue(service.list(new TodoService.Filter(null, null, false, true), today).isEmpty());

        assertTrue(service.complete(t1.id()));
        assertEquals(2, service.list(new TodoService.Filter(true, null, false, false), today).size());
        assertEquals(2, service.list(new TodoService.Filter(false, null, false, false), today).size());

        assertTrue(service.delete(t3.id()));
        List<Todo> remaining = service.list();
        assertEquals(3, remaining.size());
        assertFalse(remaining.stream().anyMatch(t -> t.id() == t3.id()));
    }

    @Test
    void serviceSortingByPriorityAndDueDate(@TempDir Path dir) throws Exception {
        Path store = dir.resolve("todos.txt");
        TodoService service = new TodoService(new TodoRepository(store));

        LocalDate base = LocalDate.of(2026, 12, 10);
        service.add("No due low", Priority.LOW, null);
        service.add("Later med", Priority.MEDIUM, base.plusDays(4));
        service.add("Soon high", Priority.HIGH, base.plusDays(1));
        service.add("Mid med", Priority.MEDIUM, base.plusDays(2));

        List<Todo> byPriority = service.list(TodoService.Filter.none(), base, TodoService.SortBy.PRIORITY);
        assertEquals(List.of("Soon high", "Later med", "Mid med", "No due low"),
                byPriority.stream().map(Todo::title).toList());

        List<Todo> byDue = service.list(TodoService.Filter.none(), base, TodoService.SortBy.DUE);
        assertEquals(List.of("Soon high", "Mid med", "Later med", "No due low"),
                byDue.stream().map(Todo::title).toList());
    }

    @Test
    void serviceRejectsBlankTitle(@TempDir Path dir) {
        TodoService service = new TodoService(new TodoRepository(dir.resolve("todos.txt")));
        assertThrows(IllegalArgumentException.class, () -> service.add("   "));
    }
}