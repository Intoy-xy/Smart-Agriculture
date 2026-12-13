# Ivan's crop batch records module

This is the crop batch module for Team 10's Smart Agriculture simulator. It stores harvested crop batches, keeps a history of every batch registered, and sorts and searches batch records. `BatchCatalog` is the class the team menu uses: create one catalog for the session, call `loadSampleData()` for the demo, then use `addBatch`, `findBatch`, `removeBatch`, `getBatchesSortedById` and `getHistory`.

## Run on Windows

From the folder containing `ivan`, use PowerShell with JDK 11 or later.

```powershell
javac --release 11 -d build (Get-ChildItem -Path ivan -Filter '*.java').FullName
java -cp build ivan.BatchHistoryTest
java -cp build ivan.BatchIdTreeTest
java -cp build ivan.BatchCatalogTest
java -cp build ivan.RecordSorterTest
java -cp build ivan.RecordSearchTest
java -cp build ivan.SortBenchmark
```

Each test prints `PASS` or `FAIL` for every check, then a total. The tests cover empty structures, one element, duplicates, missing records, invalid indexes, already sorted and reverse sorted input, and invalid fields.

```text
BatchHistoryTest   Passed: 26  Failed: 0
BatchIdTreeTest    Passed: 34  Failed: 0
BatchCatalogTest   Passed: 19  Failed: 0
RecordSorterTest   Passed: 47  Failed: 0
RecordSearchTest   Passed: 33  Failed: 0
```

## Class responsibilities

- `CropBatch`: one harvest record with an ID, crop name, quantity in kg, harvest date (`yyyy-MM-dd`) and plot ID. Blank fields, negative quantities and invalid dates are rejected.
- `BatchHistory`: a custom singly linked list with `head` and `tail`. It logs every batch in the order it was registered. `add`, `get`, `findById`, `removeById` and `toArray`. Duplicate IDs are allowed because it is a log.
- `BatchIdTree`: a custom binary search tree ordered by batch ID. `insert` returns `false` for a duplicate ID. `search` returns `null` for a missing ID. `delete` handles leaf, one-child and two-child nodes (inorder successor). `toSortedArray` uses inorder traversal.
- `BatchCatalog`: keeps the active batches in `BatchIdTree` and every registered batch in `BatchHistory`. Removing a batch takes it out of the tree but keeps it in the history.
- `RecordSorter`: Bubble, Selection, Insertion, Merge and Quick Sort on `CropBatch[]`, by ID, quantity, harvest date or crop name. Every sort uses the same `compare` method. Equal dates are ordered by batch ID.
- `RecordSearch`: Sequential Search (by ID or crop name), iterative Binary Search and Recursive Binary Search by ID. Each returns the index found or `-1`. Binary search must only be used on an array sorted by ID.
- `SortBenchmark`: times the five sorts on identical copies of the same input.

## Complexity

Let n be the number of batches and h the height of the BST. h is O(log n) when the tree is balanced and O(n) in the worst case, for example when IDs are inserted in sorted order.

| Operation | Best | Average | Worst | Auxiliary space |
| --- | --- | --- | --- | --- |
| `BatchHistory.add` | O(1) | O(1) | O(1) | O(1) |
| `BatchHistory.get`, `findById`, `removeById` | O(1) | O(n) | O(n) | O(1) |
| `BatchHistory.toArray` | O(n) | O(n) | O(n) | O(n) for the array |
| `BatchIdTree.search` | O(1) | O(log n) | O(n) | O(1) |
| `BatchIdTree.insert`, `delete` | O(1) | O(log n) | O(n) | O(h) recursion |
| `BatchIdTree.toSortedArray` | O(n) | O(n) | O(n) | O(n) array + O(h) recursion |
| Bubble Sort | O(n) | O(n^2) | O(n^2) | O(1) |
| Selection Sort | O(n^2) | O(n^2) | O(n^2) | O(1) |
| Insertion Sort | O(n) | O(n^2) | O(n^2) | O(1) |
| Merge Sort | O(n log n) | O(n log n) | O(n log n) | O(n) |
| Quick Sort | O(n log n) | O(n log n) | O(n^2) | O(log n) average recursion |
| Sequential Search | O(1) | O(n) | O(n) | O(1) |
| Iterative Binary Search | O(1) | O(log n) | O(log n) | O(1) |
| Recursive Binary Search | O(1) | O(log n) | O(log n) | O(log n) recursion |

Bubble and Insertion Sort reach O(n) on sorted input because Bubble stops after a pass with no swaps and Insertion never shifts. Bubble, Insertion and Merge Sort are stable. Selection and Quick Sort are not. Quick Sort uses the middle element as the pivot, so sorted input does not cause its worst case.

## Benchmark

`SortBenchmark` sorts `CropBatch` records by quantity. The input is generated with a fixed random seed (42), quantities from 1 to 1000, at n = 1,000, 5,000 and 10,000. Three conditions are tested: random, already sorted and reverse sorted. Every run gets a fresh copy of the same array, one warm-up run is ignored, and the table shows the average of 5 timed runs in milliseconds. Each result is checked with `isSorted`.

```text
RANDOM input
n            Bubble  Selection  Insertion      Merge      Quick
1000          5.088      1.846      1.377      0.168      0.122
5000         69.656     39.733      8.605      1.796      0.342
10000       264.237    162.923     36.249      1.252      0.747

ALREADY SORTED input
n            Bubble  Selection  Insertion      Merge      Quick
1000          0.002      1.540      0.003      0.052      0.024
5000          0.022     42.338      0.048      0.300      0.149
10000         0.042    167.398      0.064      0.755      0.370

REVERSE SORTED input
n            Bubble  Selection  Insertion      Merge      Quick
1000          1.123      1.607      0.773      0.062      0.054
5000         36.968     41.322     26.026      0.392      0.187
10000       154.580    165.943    130.248      0.675      0.407
```

Reading the results against Big-O:

- Bubble, Selection and Insertion grow roughly 4x when n doubles from 5,000 to 10,000, which matches O(n^2).
- Merge and Quick Sort stay under 2 ms at 10,000, which matches O(n log n).
- On sorted input, Bubble and Insertion drop to almost zero (their O(n) best case). Selection takes the same time in every condition because it always scans the rest of the array.

Times depend on the computer and the JVM, so small values (under 1 ms) can vary between runs. The growth pattern is what matters.

## Where to make a live change

| Example problem | Where to start | What to check afterward |
| --- | --- | --- |
| Sort in descending order | `RecordSorter.java` in `compare` | Return `compare(b, a, field)` or put a minus sign in front of the result. Check that `isSorted` and the tests now expect the reverse order. |
| Sort by another field (for example plot ID) | `RecordSorter.java`: add a constant like `BY_PLOT` and a branch in `compare` | Sort the sample data by plot and check that all five sorts give the same order. |
| Search by another field | `RecordSearch.java`: copy `sequentialSearchByCrop` and change the getter | Search for a value that exists, one that is missing, and an empty array. |
| Use binary search on a different field | `RecordSearch.java` in `binarySearchById` | Sort by that same field first. Change both the `compareTo` line and the sort field, or the search will miss records. |
| Allow duplicate batch IDs in the tree | `BatchIdTree.java` in `insert` | Remove the `search` check. Equal IDs go right because of the `else`. Check `size()` and `toSortedArray()`. |
| Add new history entries at the front | `BatchHistory.java` in `add` | Set `newNode.next = head` and `head = newNode`. Check that `get(0)` is the newest batch and that `tail` is still set for the first node. |
| Change benchmark sizes | `SortBenchmark.java` in `SIZES` | Keep at least three sizes. Very large sizes make Bubble and Selection slow. |

For a rehearsal, run `BatchCatalogTest`, then add `TOM-003` twice and check that the second add returns `false`. Remove `CAB-002`, then check that `findBatch("CAB-002")` returns `null` but `getHistory()` still includes it.

## Reasons for the structures

- **Linked list for history.** Batches are only added at the end and read in order, so a `tail` pointer makes `add` O(1) with no array resizing. Removed batches stay in the log.
- **BST for batch IDs.** Lookup, insert and delete cost O(log n) on average instead of O(n), duplicates are detected on insert, and inorder traversal gives the batches sorted by ID without a separate sort.
- **Arrays for sorting and searching.** The sorts and binary search need index access, so `toArray()` and `toSortedArray()` copy the records into a `CropBatch[]` first.

## Team integration

- **Harvest scheduling (Tranks).** To schedule an existing batch, the menu looks it up in the catalog and passes its fields to `HarvestJob`:

  ```java
  CropBatch b = catalog.findBatch(id);
  if(b != null)
     heap.add(new HarvestJob(b.getId(), b.getPlotId(), b.getHarvestDate()));
  ```

  `getHarvestDate()` returns a `yyyy-MM-dd` String, which is the format `HarvestJob` expects. Sorting by `RecordSorter.BY_DATE` breaks ties by batch ID, the same rule `HarvestMinHeap` uses. So the sorted list and the heap show harvests in the same order.
- **Farm operations (Jos).** The modules are separate. The team menu creates one `BatchCatalog` and reuses it for the whole session, like `FarmMenu`.
- All classes compile together with `jos` and `tranks` using `--release 11`, and all three modules' tests pass.
