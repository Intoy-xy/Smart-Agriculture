# Console sample data and demo

The in-memory example starts with cabbage batch `CAB-002` on `P1` due December 18, 2026, and corn batch `CRN-003` on `P2` due December 19, 2026. Both are scheduled. Storage is `S`. The road map links storage to both plots and to market `M2`. Markets `M1`, `M2`, and `M3` are reachable. Market `M4` is disconnected so the route can demonstrate an unreachable stop.

Use [console-demo.txt](console-demo.txt) to replay the example or follow the steps live. Leave each submenu with `0` before opening the next main option.

| Step | Console actions and expected result |
| --- | --- |
| 1. Register and find a batch | Main `2`, then `1`. Enter `TOM-001`, `Tomato`, `120`, `2026-12-16`, and `P1`. Use `2` in the same submenu to find `TOM-001`. |
| 2. Show the farm structures | Main `1`. Add tasks with `1`. Enter Water seedlings at priority 1 and Repair pump at priority 5. Use `2` to take Repair pump first. Use `3` to request 3 Seeds, then 2 Gloves. Choose `4` twice and observe Seeds before Gloves. |
| 3. Update and undo stock | In the farm submenu, use `5` to enter Seeds 10, Gloves 2, then Seeds 4. Choose `7` to undo the last edit and `6` to verify Seeds is back to 10. |
| 4. Schedule the harvest | Main `3`, then `1` and enter `TOM-001`. Use `2` to see it at the top of the heap. |
| 5. Sort and search | Main `5`. Open Stock `1` and demonstrate Bubble, Selection, and Insertion Sort plus Sequential Search for `seeds`. Open Scheduled harvests `2` and use Merge Sort and Iterative Binary Search for `TOM-001`. Open Markets `3` and use Quick Sort and Recursive Binary Search for `M2`. |
| 6. Complete the harvest | Main `3`, then `3`. The heap returns `TOM-001` and the console records its move to storage. |
| 7. Plan and record delivery | Main `4`. Choose `1` for the BFS path to `M1`, `2` for DFS, and `3` for the recommended route. Observe `M4` in the unreachable list. Use `4` to record delivery of `TOM-001` to `M2`. |
| 8. Verify history | Main `2`, then `4`, and enter `TOM-001`. The linked history shows registration, scheduling, harvest, and delivery in that order. |
