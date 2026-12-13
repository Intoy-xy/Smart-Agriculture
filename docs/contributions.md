# Individual contributions

Use these entries as the team's contribution log and add links to any later commits, tests, fixes, and reviews. The baseline for these entries is `c3abb2b`.

## Amantillo, Jos Luvi

- **Original branch** `main`. `ffd7ad1` added the farm operations menu, the priority queue with a comparator, the custom FIFO queue, the custom generic undo stack, and tests. `bebf865` added the module README.
- **Integration branch** `jos/console-integration`. `0aa775f` connects batch history to harvest and delivery, `bebee0f` generalizes the record algorithms, `4207b9f` adds the shared console, and `ff19968` adds console tests and replay data. The final documentation commit is in the [integration branch history](https://github.com/Intoy-xy/Smart-Agriculture/commits/jos/console-integration/). The work is tracked in [PR #4](https://github.com/Intoy-xy/Smart-Agriculture/pull/4).
- **Tests** `jos.FarmOperationsTest` exercises task priority and ties, circular queue wraparound, the stack, stock undo, and invalid inputs. `app.ConsoleIntegrationTest` exercises the complete console flow and rejected operations.
- **Integration gaps closed** The console now exposes stock, scheduled harvest, and market algorithms and checks that a batch is harvested before recording a delivery.

## Colina, John Ivan

- **Branch and pull request** `ivan/batches`, merged in [PR #3](https://github.com/Intoy-xy/Smart-Agriculture/pull/3). Follow-up commit `c3abb2b` added the module README and benchmark results.
- **Feature commits** `0c09082` adds `CropBatch`, `0aa8f2f` adds linked history, `b0ec815` adds the BST, `2744524` combines the catalog and history, `275d293` adds sorting and benchmarking, and `3c8c537` adds searching.
- **Tests** `ivan.BatchHistoryTest`, `ivan.BatchIdTreeTest`, `ivan.BatchCatalogTest`, `ivan.RecordSorterTest`, and `ivan.RecordSearchTest` cover record operations and the algorithm edge cases.
- **Behavior covered** Duplicate active batch IDs are rejected, and missing records and invalid indexes are handled.

## Rentucan, Tranks Christian

- **Branch and pull request** `tranks/batches`, merged in [PR #2](https://github.com/Intoy-xy/Smart-Agriculture/pull/2).
- **Feature commits** `4179dc7` adds `HarvestJob`, `398e000` adds the custom min-heap, `e106144` adds the graph and traversals, `64b3559` adds the delivery planner, and `d17ed39` adds the tests and usage notes.
- **Tests** `tranks.HarvestDeliveryTest` covers heap order and ties, traversal, disconnected markets, and route selection.
- **Behavior covered** The heap handles empty and equal-date jobs, and the planner reports markets that cannot be reached.

## Evidence to complete before submission

- [ ] Each person checks their log and records bugs they actually fixed, with the relevant commit or test when available.
- [ ] Each person verifies at least five meaningful feature-branch commits and links their PR and teammate review evidence. GitHub showed zero submitted reviews on [PR #2](https://github.com/Intoy-xy/Smart-Agriculture/pull/2) and [PR #3](https://github.com/Intoy-xy/Smart-Agriculture/pull/3) at the baseline audit.
- [ ] Record the teammate review for the integration PR before merging.
