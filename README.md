# Smart Agriculture Farm Operations and Distribution System

Team 10’s Java console simulator tracks crop batches, supply requests, stock, scheduled harvests, and deliveries from the farm to its markets. Use JDK 11 or later.

## Run the console

From the repository root in PowerShell, compile the four packages and start the team menu.

```CodeSpaces
    javac --release 11 -d build app/*.java ivan/*.java jos/*.java tranks/*.java && java -cp build app.Main
    java -cp build app.Main < sample-data/console-demo.txt
```

| Main option | What it opens |
| --- | --- |
| 1 | Farm operations for urgent tasks, supply requests, stock, and undo |
| 2 | Crop batch registration, lookup, list, and lifecycle history |
| 3 | Harvest scheduling and completion |
| 4 | Distribution from storage, BFS, DFS, route planning, and delivery |
| 5 | Five sorting algorithms and three searching algorithms for stock, scheduled harvests, and markets |
| 0 | Exit the main menu or return from a submenu |

Each launch starts a new in-memory session with two scheduled crop batches and a sample road network. Add stock and supply requests in the farm operations menu. See the [sample session and demo steps](sample-data/README.md).

## Rehearse the console demo

Run the full sample as a quick check.

```powershell
Get-Content sample-data/console-demo.txt | java -cp build app.Main
```

For the presentation, type the same steps live. Ivan registers `TOM-001`, finds it in the batch tree, and demonstrates record algorithms. Jos shows urgent-first tasks, FIFO supply requests, and undo. Tranks schedules and completes the harvest, runs BFS and DFS, then plans and records the delivery. Finish by displaying the same batch’s history.

## Run the tests and benchmark

```powershell
$team10Tests = @(
    'jos.FarmOperationsTest', 'ivan.BatchHistoryTest', 'ivan.BatchIdTreeTest',
    'ivan.BatchCatalogTest', 'ivan.RecordSorterTest', 'ivan.RecordSearchTest',
    'ivan.GenericRecordAlgorithmsTest', 'tranks.HarvestDeliveryTest', 'app.ConsoleIntegrationTest'
)
foreach ($team10Test in $team10Tests) {
    $team10TestOutput = java -cp build $team10Test
    $team10TestOutput
    if ($LASTEXITCODE -ne 0 -or ($team10TestOutput -match 'Failed:\s+[1-9]')) {
        throw "Failed: $team10Test"
    }
}
java -cp build ivan.SortBenchmark
```

## Submission material

- [System and class diagram](docs/system-design.md)
- [Big-O analysis and measured benchmark results](docs/dsa-complexity.md)
- [Test and console demo evidence](docs/verification.md)
- [Individual contributions and review evidence](docs/contributions.md)
- [Jos’s farm operations notes](jos/README.md), [Ivan’s crop and algorithm notes](ivan/README.md), and [Tranks’s harvest and distribution notes](tranks/README.md)
