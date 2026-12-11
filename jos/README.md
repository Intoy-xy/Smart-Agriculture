# Jos’s farm operations module

This is the farm operations menu for Team 10’s Smart Agriculture simulator. It runs on its own for practice. For team integration, create one `FarmMenu` with the main menu’s scanner and output stream and reuse it each time the user enters farm operations. Option `0` returns control to the caller.

## Run on Windows

From the folder containing `jos`, use PowerShell with JDK 11 or later.

```powershell
javac --release 11 -d build (Get-ChildItem -Path jos -Filter '*.java').FullName
java -cp build jos.FarmMenu
java -cp build jos.FarmOperationsTest
```

The menu starts with empty queues and stock. Tasks, requests, and stock stay in memory for the session. Processing a supply request removes it from the waiting queue. Use the stock menu to record a separate stock adjustment.

## Where to make a live change

| Example problem | Where to start | What to check afterward |
|---|---|---|
| Let users enter priorities up to 10 | `FarmOperations.java` in `MAX_PRIORITY` | Add priority 10 and reject 11. The menu prompt uses the same constant. |
| Make priority 1 the most urgent | `FarmOperations.java` in `TASK_ORDER` | Remove `.reversed()` and check that priority 1 comes out first. Check that equal priorities still use arrival order. |
| Raise supply capacity from 10 to 20 | `FarmMenu.java` in `SUPPLY_QUEUE_CAPACITY` | Add requests until the queue is full. Process one, add one, then check the order. |
| Change how requests move through the array | `SupplyQueue.java` in `enqueue` and `dequeue` | Explain which index holds the oldest request. Run the test case that wraps back to the start of the array. |
| Change which stock edits can be undone | `FarmOperations.java` in `setStockQuantity` and `undoLastStockAdjustment` | Change the same item twice, then undo twice. Check that undo itself leaves no new entry. |
| Add a menu command | `FarmMenu.java` in `printOptions` and the `switch` in `run` | Check the command number, what it does, and how it handles invalid input. |

Update the matching check in `FarmOperationsTest.java` if the professor asks you to change a rule. For a rehearsal, add **Water seedlings** at priority 1 and **Repair pump** at priority 5. Take the next task, then confirm the pump comes first. Request **Seeds**, then **Gloves**. Process both and check that Seeds comes first. Set Seeds stock to **10**, change it to **4**, undo, then show stock and verify **10**.

## Reasons for the three structures

- The task `PriorityQueue` chooses by urgency. Adding or taking a task costs O(log n) for n waiting tasks.
- The circular supply queue serves the oldest request first. Adding and taking a request both cost O(1). Its array uses space proportional to the configured capacity.
- The custom `UndoStack<T>` stores values of the type chosen when you create it, such as `String`, `Integer`, or `StockChange`. `FarmOperations` uses `UndoStack<StockChange>` to save the stock item key and its previous quantity. `pop()` returns the most recent value, or `null` when empty. Popping costs O(1). Pushing costs amortized O(1) and O(n) when the array grows.
