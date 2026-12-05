# Java CLI Todo

A zero-dependency command-line todo application built with standard Java, persisted in a UTF-8 (no BOM) pipe-delimited file (`data/todos.txt`).

## Commands & Options

### `add`
Create a new task with optional priority (`low`, `medium`, `high`; default `medium`) and optional due date (`YYYY-MM-DD`):

```powershell
todo add <task title> [--priority low|medium|high] [--due YYYY-MM-DD]
```

Examples:
```powershell
todo add Prepare demo --priority high --due 2026-12-05
todo add Review notes --priority low
```

### `list`
List tasks with optional status, priority, and date filters:

```powershell
todo list [--pending | --completed] [--priority low|medium|high | --high | --medium | --low] [--due-today | --overdue]
```

Examples:
```powershell
todo list
todo list --high --pending
todo list --due-today
todo list --overdue
```

### `edit`
Update a task's title, priority, or due date by ID (or clear its due date with `--clear-due`):

```powershell
todo edit <id> [--title <new title>] [--priority low|medium|high] [--due YYYY-MM-DD | --clear-due]
```

Examples:
```powershell
todo edit 2 --title "Finalize demo deck" --priority high
todo edit 3 --due 2026-12-10
todo edit 3 --clear-due
```

### `done` and `delete`
Mark a task complete or remove it by ID:

```powershell
todo done <id>
todo delete <id>
```

## Compile, Package, and Run (PowerShell)

```powershell
$sources = Get-ChildItem -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $sources
New-Item -ItemType Directory -Force -Path dist | Out-Null
jar cfe dist\todo.jar com.example.todo.Main -C out .
java -jar dist\todo.jar list
```

## Tests & CI

Run JUnit 5 tests locally using `junit-platform-console-standalone.jar` in `lib\`:

```powershell
$mainSources = Get-ChildItem -Path "src" -Recurse -Filter *.java | ForEach-Object { $_.FullName }
$testSources = Get-ChildItem -Path "test" -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $mainSources
javac -cp "out;lib\junit-platform-console-standalone.jar" -d test-out $testSources
java -jar "lib\junit-platform-console-standalone.jar" execute --class-path "out;test-out" --scan-class-path
```

GitHub Actions runs compilation, JUnit 5 tests, and JAR packaging automatically on pushes and pull requests to `main` via `.github/workflows/ci.yml`.
