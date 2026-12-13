package ivan;

import java.util.Arrays;
import java.util.Comparator;

public class GenericRecordAlgorithmsTest {
    private static final Comparator<Item> BY_KEY = Comparator.comparing(item -> item.key);
    private static final Comparator<Item> BY_QUANTITY = Comparator.comparingInt(item -> item.quantity);

    public static void main(String[] args) {
        Item[] original = {new Item("C", 8), new Item("A", 3), new Item("B", 3)};
        String[] algorithms = {"bubble", "selection", "insertion", "merge", "quick"};

        for (String algorithm : algorithms) {
            Item[] copy = original.clone();
            RecordSorter.sort(copy, algorithm, BY_QUANTITY);
            check(copy[0].quantity == 3 && copy[1].quantity == 3 && copy[2].quantity == 8,
                    algorithm + " orders a generic record by quantity");
            RecordSorter.sort(copy, algorithm, BY_KEY);
            check(copy[0].key.equals("A") && copy[1].key.equals("B") && copy[2].key.equals("C"),
                    algorithm + " orders by the selected key");
            RecordSorter.sort(new Item[0], algorithm, BY_KEY);
        }

        Item[] equalKeys = new Item[12_000];
        Arrays.fill(equalKeys, new Item("same", 1));
        RecordSorter.sort(equalKeys, "quick", BY_KEY);
        check(equalKeys[0] == equalKeys[equalKeys.length - 1],
                "duplicate-heavy quicksort completes without exhausting the call stack");

        Comparator<String> keyOrder = Comparator.naturalOrder();
        check(RecordSearch.sequentialSearchByKey(original, "A", item -> item.key, keyOrder) == 1,
                "sequential search uses the supplied key on unsorted input");
        check(RecordSearch.sequentialSearchByKey(original, "Z", item -> item.key, keyOrder) == -1,
                "sequential search reports a missing key");

        Item[] ascending = original.clone();
        RecordSorter.sort(ascending, "merge", BY_KEY);
        check(RecordSearch.binarySearchByKey(ascending, "A", item -> item.key, keyOrder) == 0,
                "iterative binary finds the first item");
        check(RecordSearch.recursiveBinarySearchByKey(ascending, "C", item -> item.key, keyOrder) == 2,
                "recursive binary finds the last item");
        check(RecordSearch.binarySearchByKey(ascending, "D", item -> item.key, keyOrder) == -1,
                "iterative binary reports a missing key");
        check(RecordSearch.recursiveBinarySearchByKey(ascending, "0", item -> item.key, keyOrder) == -1,
                "recursive binary reports a missing key");
        check(RecordSearch.binarySearchByKey(new Item[0], "A", item -> item.key, keyOrder) == -1,
                "binary search handles an empty array");

        Item[] descending = original.clone();
        RecordSorter.sort(descending, "quick", BY_KEY.reversed());
        check(RecordSearch.binarySearchByKey(descending, "C", item -> item.key, keyOrder.reversed()) == 0,
                "binary search respects the provided key order");
        check(RecordSearch.recursiveBinarySearchByKey(descending, "A", item -> item.key, keyOrder.reversed()) == 2,
                "recursive search respects the provided key order");

        try {
            RecordSorter.sort(original.clone(), "unknown", BY_KEY);
            throw new AssertionError("Unknown sorting algorithm should throw");
        } catch (IllegalArgumentException expected) {
            // Invalid menu input cannot silently select an algorithm.
        }
        System.out.println("Generic record sorting and searching checks passed.");
    }

    private static void check(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError(description);
        }
    }

    private static final class Item {
        private final String key;
        private final int quantity;

        private Item(String key, int quantity) {
            this.key = key;
            this.quantity = quantity;
        }
    }
}
