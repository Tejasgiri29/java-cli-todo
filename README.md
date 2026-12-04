# Java CLI Todo

A zero-dependency command-line todo application built with standard Java.

## Compile & Run (PowerShell)

```powershell
$sources = Get-ChildItem -Recurse -Filter *.java \vert{} ForEach-Object {$_.FullName }
javac -d out $sources
java -cp out com.example.todo.Main add Buy groceries
java -cp out com.example.todo.Main list
java -cp out com.example.todo.Main done 1
java -cp out com.example.todo.Main delete 1
```