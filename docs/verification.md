# Test and demo evidence

The integration build was compiled on Windows using Temurin OpenJDK 25.0.3 with `javac --release 11 -Xlint:all`. The compile completed without diagnostics. The root README gives the commands to reproduce the run.

| Console test program | Observed result |
| --- | --- |
| `jos.FarmOperationsTest` | 5 checks passed |
| `ivan.BatchHistoryTest` | 26 passed, 0 failed |
| `ivan.BatchIdTreeTest` | 34 passed, 0 failed |
| `ivan.BatchCatalogTest` | 19 passed, 0 failed |
| `ivan.RecordSorterTest` | 47 passed, 0 failed |
| `ivan.RecordSearchTest` | 33 passed, 0 failed |
| `ivan.GenericRecordAlgorithmsTest` | All generic sorting and searching checks passed |
| `tranks.HarvestDeliveryTest` | 1,034 checks passed |
| `app.ConsoleIntegrationTest` | End-to-end console and invalid-operation tests passed |

The integration test covers duplicate batch IDs, missing batches, unknown plots and markets, duplicate scheduling, delivery before harvest, delivery to an unreachable market, and duplicate delivery. It also checks that farm stock is retained when the operator returns to the main menu and opens farm operations again.

## Observed console replay

The [sample input](../sample-data/console-demo.txt) ran through all five sorts and all three searches. The following lines show the main results.

```text
Registered TOM-001
Next task: Repair pump (priority 5)
Processed request: 3 x Seeds
Processed request: 2 x Gloves
seeds = 10
Next harvest: TOM-001 | P1 | 2026-12-16
Sorted stock using bubble:
Sorted stock using selection:
Sorted stock using insertion:
Sorted scheduled harvests using merge:
Sorted markets using quick:
Harvested TOM-001 and moved it to storage S.
BFS path: [S, P1, M1]
DFS order: [S, P1, M1, M3, M2, P2]
Delivery route: [S, M2, M3, M1]
Unreachable markets: [M4]
Delivered TOM-001 to M2 via [S, M2]
Registered at plot P1
Scheduled for 2026-12-16
Harvested and moved to storage S
Delivered to M2
```

The [benchmark report](dsa-complexity.md#measured-benchmark) records the measured means and the input conditions for all three benchmark sizes.
