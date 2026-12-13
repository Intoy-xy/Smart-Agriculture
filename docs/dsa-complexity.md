# Data structures and algorithm analysis

In these tables, `n` is the number of elements handled by an operation, `h` is the BST height, `V` is the number of locations, `E` is the number of roads, and `k` is the number of requested markets. Auxiliary space tracks memory beyond the input. Returned arrays and paths are noted separately.

## Farm operations, batches, and routing

| Structure or operation | Time | Auxiliary space |
| --- | --- | --- |
| Java priority queue add and take | Add O(log n) amortized, take O(log n) | O(1) normally, O(n) while growing the array |
| Circular supply queue add and take | O(1) | O(1). The queue holds an array proportional to its capacity. |
| Undo stack push and pop | Push O(1) amortized, pop O(1) | O(1) normally, O(n) while growing the array |
| Batch history append with tail pointer | O(1) | O(1) for one appended node |
| Batch history lookup or removal by ID | O(n) | O(1) |
| Lifecycle history for one batch | O(n) to scan the event list | O(1) working space plus O(m) for the returned events, where m is the number of matches |
| Batch history array conversion | O(n) | O(1) working space plus O(n) for the returned array |
| Batch BST find, add, and remove | O(h), or O(n) when skewed | O(1) for iterative lookup, O(h) for recursive insertion and deletion |
| Batch BST inorder traversal | O(n) | O(h) call stack plus O(n) for the returned array |
| Harvest heap add, view, and take | Add O(log n) amortized, view O(1), take O(log n) | O(1) normally, O(n) when the underlying array grows on add |
| BFS and DFS | O(V + E) | O(V), including BFS predecessor storage or the DFS call stack |
| Nearest-market route | O(k²(V + E)) in the worst case | O(V + k) for traversal and market bookkeeping, plus O(kV + k) to store the full result |

The BST can have height O(log n) when its branches are balanced. Its implementation accepts IDs in insertion order, so ordered IDs can make its height linear. The graph stores O(V + E) data. The nearest-market heuristic repeats BFS for the markets still pending at each stop. It models equal-cost roads and can miss the shortest overall trip.

## Sorting and searching

| Algorithm | Best time | Average time | Worst time | Auxiliary space |
| --- | --- | --- | --- | --- |
| Bubble Sort with early exit | O(n) | O(n²) | O(n²) | O(1) |
| Selection Sort | O(n²) | O(n²) | O(n²) | O(1) |
| Insertion Sort | O(n) | O(n²) | O(n²) | O(1) |
| Merge Sort | O(n log n) | O(n log n) | O(n log n) | O(n) |
| Quick Sort | O(n log n) | O(n log n) | O(n²) | O(log n) in the worst case with smaller-side recursion |
| Sequential Search | O(1) | O(n) | O(n) | O(1) |
| Iterative Binary Search | O(1) | O(log n) | O(log n) | O(1) |
| Recursive Binary Search | O(1) | O(log n) | O(log n) | O(log n) worst case |

Quick Sort recurses into the smaller partition and processes the larger one in a loop. Unbalanced splits can still take quadratic time.

These search costs begin after the input is ready. The console makes an O(n) snapshot of its selected dataset, and for binary search it also sorts that snapshot by the search key. Sorting records for display uses the same algorithm implementation with a comparison appropriate to the dataset.

## Measured benchmark

`ivan.SortBenchmark` compares all five sorts on quantities from 1 to 1,000 generated with seed `42`. It measures random, sorted, and reverse-sorted inputs at 1,000, 5,000, and 10,000 records. Each algorithm receives a fresh copy of the same input, with one warm-up run and five timed runs averaged. The benchmark verifies that each result is sorted.

The integrated branch was compiled with `--release 11` and benchmarked on Windows with Temurin OpenJDK 25.0.3. Times are means in milliseconds.

| Input | n | Bubble | Selection | Insertion | Merge | Quick |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| Random | 1,000 | 3.892 | 1.968 | 1.969 | 0.184 | 0.168 |
| Random | 5,000 | 74.458 | 17.934 | 19.877 | 3.574 | 0.338 |
| Random | 10,000 | 331.760 | 94.137 | 75.374 | 8.288 | 0.723 |
| Already sorted | 1,000 | 0.002 | 0.593 | 0.007 | 0.519 | 0.031 |
| Already sorted | 5,000 | 0.011 | 15.120 | 0.048 | 3.083 | 0.155 |
| Already sorted | 10,000 | 0.031 | 92.714 | 0.095 | 1.708 | 0.391 |
| Reverse sorted | 1,000 | 1.979 | 0.595 | 1.090 | 0.092 | 0.044 |
| Reverse sorted | 5,000 | 55.880 | 17.786 | 36.767 | 0.492 | 0.211 |
| Reverse sorted | 10,000 | 277.403 | 104.403 | 177.385 | 1.041 | 0.411 |

At 10,000 records, Bubble and Insertion took much less time on sorted input because they could stop or avoid moving values. Selection still scans the remaining elements in every pass. Times vary with the computer, JVM, and warm-up, so compare the broad growth patterns across sizes.

For comparison, the original measurements and the benchmark command are in [Ivan's module notes](../ivan/README.md#benchmark).
