# Harvest scheduling and delivery

The harvest module keeps scheduled jobs in a custom min-heap. The delivery module uses an undirected graph of plots, storage areas and markets. Roads have equal cost; distance is measured by the number of roads, not kilometers.

## Compile and test

From the repository root in PowerShell with JDK 11 or later:

```powershell
javac --release 11 -d build (Get-ChildItem -Path tranks -Filter '*.java').FullName
java -cp build tranks.HarvestDeliveryTest
```

The test covers out-of-order harvest dates, equal dates, empty structures, invalid inputs, 1,000 jobs with a fixed random seed, graph cycles, disconnected locations and route selection. The sample output is:

```text
Harvest order: [TOM-001, TOM-002, TOM-003]
BFS: [S, M2, M3]
DFS: [S, P1, M1, M3, M2]
Delivery route: [S, M2, M3, M1]
Unreachable markets: [M4]
Passed 1034 checks.
```

## Class responsibilities

- `HarvestJob`: stores the batch ID, plot ID and harvest date in `yyyy-MM-dd` format.
- `HarvestMinHeap`: adds jobs, views the earliest job with `peek()` and removes it with `poll()`. Equal dates are ordered by batch ID. An empty heap returns `null` for both operations.
- `FarmGraph`: stores roads in adjacency lists. `bfs(start, target)` returns a shortest path in number of roads, or an empty list when no path exists. `dfs(start)` returns the reachable locations in traversal order. Duplicate locations and roads are ignored. Unknown locations are rejected.
- `DeliveryPlanner`: repeatedly uses BFS to choose the nearest remaining market. It returns the full route, visited markets, unreachable markets and road count. Duplicate market IDs are ignored. Equal distances follow the order of the input list.

## Complexity

Let n be the number of harvest jobs, V the number of locations, E the number of roads and k the number of distinct requested markets. Hash map and set operations assume ordinary constant-time lookup.

| Operation | Time | Auxiliary space |
| --- | --- | --- |
| Heap add | O(log n) amortized; O(n) if the array grows | O(1) normally; O(n) during resizing |
| Heap peek | O(1) | O(1) |
| Heap poll | O(log n) | O(1) |
| BFS | O(V + E) | O(V) |
| DFS | O(V + E) | O(V), including recursion |
| Delivery planning | O(k^2 (V + E)) worst case | O(V + k) working space, plus O(kV) for the returned route |

The heap stores O(n) jobs and the graph stores O(V + E) data. Delivery planning calls BFS for each remaining market at every stop. This is a nearest-neighbor heuristic, not an exact optimization algorithm. A locally shortest leg may lead to a longer overall route, and the planner does not return to the storage area automatically.

## Team integration

Reuse a `HarvestMinHeap` and a `FarmGraph` for the session. When scheduling an existing crop batch, the menu should retrieve it from Ivan's catalog and pass its ID, plot ID and date to `HarvestJob`. The heap does not look up the catalog or enforce one job per batch; those are decisions for the integrated workflow. Populate the graph with the shared location IDs before creating a `DeliveryPlanner`.

The menu can use the result getters to show the route and markets that cannot be reached. A separate team benchmark compares the five sorting algorithms at three or more input sizes.
