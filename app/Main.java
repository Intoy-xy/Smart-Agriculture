package app;

import ivan.CropBatch;
import ivan.RecordSearch;
import ivan.RecordSorter;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.function.Function;
import java.util.function.IntConsumer;
import jos.FarmMenu;
import tranks.DeliveryPlanner.DeliveryPlan;
import tranks.HarvestJob;

public final class Main {
    private static final String[] SORTS = {"bubble", "selection", "insertion", "merge", "quick"};
    private static final String[] SEARCHES = {"Sequential", "Iterative binary", "Recursive binary"};
    private static final Comparator<String> ID_ORDER = String.CASE_INSENSITIVE_ORDER;

    private final Scanner input;
    private final PrintStream output;
    private final FarmSession farm = new FarmSession();
    private final FarmMenu operations;

    public Main(Scanner input, PrintStream output) {
        this.input = input;
        this.output = output;
        operations = new FarmMenu(input, output);
    }

    public static void main(String[] args) {
        new Main(new Scanner(System.in), System.out).run();
    }

    public void run() {
        try {
            menu("Smart Agriculture", this::openModule,
                    "Farm operations", "Crop batches", "Harvest scheduling",
                    "Distribution", "Sort and search records");
        } catch (NoSuchElementException endOfInput) {
            // End of redirected or interactive input closes the session.
        }
    }

    private void openModule(int choice) {
        switch (choice) {
            case 1:
                operations.run();
                break;
            case 2:
                menu("Crop batches", this::cropAction,
                        "Register batch", "Find batch", "List batches", "Show batch history");
                break;
            case 3:
                menu("Harvest scheduling", this::harvestAction,
                        "Schedule a batch", "View next harvest", "Complete next harvest", "List pending jobs");
                break;
            case 4:
                menu("Distribution from storage S", this::deliveryAction,
                        "Find a path with BFS", "Explore reachable locations with DFS",
                        "Plan a route to the markets", "Record a batch delivery");
                break;
            case 5:
                menu("Sort and search records", this::recordCategory, "Stock", "Scheduled harvests", "Markets");
                break;
            default:
                throw new AssertionError("Invalid module");
        }
    }

    private void cropAction(int choice) {
        switch (choice) {
            case 1:
                String id = readId("Batch ID");
                CropBatch batch = new CropBatch(id, read("Crop name"), readInt("Quantity in kg"),
                        read("Harvest date (yyyy-MM-dd)"), readId("Plot ID (P1 or P2)"));
                farm.addBatch(batch);
                output.println("Registered " + id);
                break;
            case 2:
                output.println("Found: " + farm.findBatch(readId("Batch ID")));
                break;
            case 3:
                printRows(farm.batchesById());
                break;
            case 4:
                String batchId = readId("Batch ID");
                farm.history(batchId).forEach(output::println);
                break;
            default:
                throw new AssertionError("Invalid crop action");
        }
    }

    private void harvestAction(int choice) {
        switch (choice) {
            case 1:
                String batchId = readId("Batch ID");
                farm.schedule(batchId);
                output.println("Scheduled " + batchId);
                break;
            case 2:
                HarvestJob next = farm.nextHarvest();
                output.println(next == null ? "No harvests are scheduled." : "Next harvest: " + next);
                break;
            case 3:
                HarvestJob completed = farm.completeHarvest();
                output.println(completed == null ? "No harvests are scheduled."
                        : "Harvested " + completed.getBatchId() + " and moved it to storage S.");
                break;
            case 4:
                HarvestJob[] pending = farm.pendingHarvests();
                if (pending.length == 0) {
                    output.println("No harvests are scheduled.");
                } else {
                    output.println("Pending jobs in heap order:");
                    printRows(pending);
                }
                break;
            default:
                throw new AssertionError("Invalid harvest action");
        }
    }

    private void deliveryAction(int choice) {
        switch (choice) {
            case 1:
                List<String> path = farm.pathFromStorage(readId("Destination ID"));
                output.println(path.isEmpty() ? "Destination cannot be reached from storage."
                        : "BFS path: " + path);
                break;
            case 2:
                output.println("DFS order: " + farm.reachableLocations());
                break;
            case 3:
                DeliveryPlan plan = farm.planDeliveries();
                output.println("Delivery route: " + plan.getRoute());
                output.println("Visited markets: " + plan.getVisitedMarkets());
                output.println("Unreachable markets: " + plan.getUnreachableMarkets());
                output.println("Road connections: " + plan.getRoadCount());
                break;
            case 4:
                String batchId = readId("Harvested batch ID");
                String market = readId("Market ID (M1 to M4)");
                output.println("Delivered " + batchId + " to " + market + " via " + farm.deliver(batchId, market));
                break;
            default:
                throw new AssertionError("Invalid distribution action");
        }
    }

    private void recordCategory(int choice) {
        switch (choice) {
            case 1:
                StockRow[] stock = operations.stockSnapshot().entrySet().stream()
                        .map(entry -> new StockRow(entry.getKey(), entry.getValue()))
                        .toArray(StockRow[]::new);
                records("stock", stock, row -> row.item, Comparator.comparingInt(row -> row.quantity));
                break;
            case 2:
                records("scheduled harvests", farm.pendingHarvests(), HarvestJob::getBatchId,
                        Comparator.comparing(HarvestJob::getHarvestDate));
                break;
            case 3:
                MarketRow[] markets = farm.marketRecords().entrySet().stream()
                        .map(entry -> new MarketRow(entry.getKey(), entry.getValue()))
                        .toArray(MarketRow[]::new);
                records("markets", markets, row -> row.id, Comparator.comparing(row -> row.name));
                break;
            default:
                throw new AssertionError("Invalid record category");
        }
    }

    private <T> void records(String name, T[] snapshot, Function<T, String> key, Comparator<T> byValue) {
        if (snapshot.length == 0) {
            output.println("No records in " + name + ".");
            return;
        }
        menu("Records for " + name, choice -> {
            T[] copy = snapshot.clone();
            if (choice == 1) {
                int sort = choose("Choose a sorting algorithm", SORTS);
                if (sort != 0) {
                    String algorithm = SORTS[sort - 1];
                    RecordSorter.sort(copy, algorithm, byValue.thenComparing(key, ID_ORDER));
                    output.println("Sorted " + name + " using " + algorithm + ":");
                    printRows(copy);
                }
            } else {
                search(copy, key);
            }
        }, "Sort", "Search by item or ID");
    }

    private <T> void search(T[] records, Function<T, String> key) {
        int method = choose("Choose a search algorithm", SEARCHES);
        if (method == 0) {
            return;
        }
        String value = read("Item or ID");
        int index;
        if (method == 1) {
            index = RecordSearch.sequentialSearchByKey(records, value, key, ID_ORDER);
        } else {
            // Both binary searches use the same key and order as this sorted copy.
            RecordSorter.sort(records, "merge", Comparator.comparing(key, ID_ORDER));
            index = method == 2
                    ? RecordSearch.binarySearchByKey(records, value, key, ID_ORDER)
                    : RecordSearch.recursiveBinarySearchByKey(records, value, key, ID_ORDER);
        }
        output.println(index < 0 ? "Record not found." : "Found: " + records[index]);
    }

    private void printRows(Object[] rows) {
        Arrays.stream(rows).forEach(output::println);
    }

    private void menu(String title, IntConsumer action, String... options) {
        while (true) {
            try {
                int choice = choose(title, options);
                if (choice == 0) {
                    return;
                }
                action.accept(choice);
            } catch (IllegalArgumentException invalidInput) {
                output.println(invalidInput.getMessage());
            }
        }
    }

    private int choose(String title, String... options) {
        output.println();
        output.println(title);
        for (int i = 0; i < options.length; i++) {
            output.println((i + 1) + ". " + options[i]);
        }
        output.println("0. Back or exit");
        int choice = readInt("Choice");
        if (choice < 0 || choice > options.length) {
            throw new IllegalArgumentException("Choose an option from 0 to " + options.length + ".");
        }
        return choice;
    }

    private int readInt(String prompt) {
        try {
            return Integer.parseInt(read(prompt));
        } catch (NumberFormatException invalidNumber) {
            throw new IllegalArgumentException("Enter a whole number.");
        }
    }

    private String readId(String prompt) {
        return read(prompt).toUpperCase(Locale.ROOT);
    }

    private String read(String prompt) {
        output.print(prompt + ": ");
        return input.nextLine().strip();
    }

    private static final class StockRow {
        private final String item;
        private final int quantity;

        private StockRow(String item, int quantity) {
            this.item = item;
            this.quantity = quantity;
        }

        @Override
        public String toString() {
            return item + " | " + quantity;
        }
    }

    private static final class MarketRow {
        private final String id;
        private final String name;

        private MarketRow(String id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return id + " | " + name;
        }
    }
}
