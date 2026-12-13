# Console system design

The application runs in one Java console session. It shares batch IDs and location IDs between modules so that a batch can move from registration to harvest and delivery in one demonstration.

```mermaid
classDiagram
    Main --> FarmMenu : opens farm operations
    Main --> FarmSession : shares session state
    Main ..> RecordSorter : sorts record snapshots
    Main ..> RecordSearch : searches record snapshots
    FarmMenu --> FarmOperations
    FarmOperations --> UndoStack : stock changes
    FarmOperations --> SupplyQueue : supply requests
    FarmOperations --> PriorityQueue : urgent tasks
    FarmSession --> BatchCatalog
    BatchCatalog --> BatchIdTree : active batches
    BatchCatalog --> BatchHistory : linked history
    BatchIdTree --> CropBatch
    FarmSession --> HarvestMinHeap
    HarvestMinHeap --> HarvestJob
    FarmSession --> DeliveryPlanner
    DeliveryPlanner --> FarmGraph : shortest legs via BFS
```

## How a batch moves through the system

1. Register `TOM-001` for plot `P1`. `BatchCatalog` validates the batch ID through the custom BST and keeps the registration in a custom linked list.
2. In farm operations, compare urgent task priorities, serve supply requests in arrival order, and undo an incorrect stock quantity. Processing a supply request and adjusting stock are separate actions.
3. Schedule `TOM-001` with its registered ID, plot, and harvest date. The min-heap places the earliest date first and breaks ties by batch ID.
4. Harvest the batch and move it to storage `S`. Choose a reachable market and trace the delivery. The same custom linked list holds the registered, scheduled, harvested, and delivered events for the batch.
5. Sort or search live inventory, pending harvests, and market records. These operations use array snapshots so the inventory, heap, and graph retain their own order and state.

## Data and routing

- The stock key is the item name. Harvest and delivery actions link to a batch by its ID. Market records use the location ID used by the graph.
- Iterative and recursive binary search need a snapshot sorted by the same key that is being searched. Sequential search also works on the original snapshot.
- The sample graph has plots `P1` and `P2`, storage `S`, and markets `M1` through `M4`. Market `M4` is disconnected. Roads are two-way and have equal cost. BFS measures the fewest road connections. DFS shows reachable locations. The delivery planner uses the nearest reachable market at each stop, which can produce a longer overall route than a different order. An unreachable market is reported separately.
- The application keeps changes in memory for the current console session. Starting a new session reloads the sample configuration.
