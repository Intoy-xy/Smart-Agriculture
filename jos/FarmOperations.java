package jos;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;

final class FarmOperations {
    static final int MIN_PRIORITY = 1;
    static final int MAX_PRIORITY = 5;

    // poll() takes the first item in comparator order. Higher urgency comes first,
    // and equal-urgency tasks come out in the order they were added.
    private static final Comparator<FarmTask> TASK_ORDER =
            Comparator.comparingInt((FarmTask task) -> task.priority).reversed()
                    .thenComparingLong(task -> task.sequence);

    private final PriorityQueue<FarmTask> farmTasks = new PriorityQueue<>(TASK_ORDER);
    private final SupplyQueue supplyRequests;
    private final UndoStack<StockChange> stockHistory = new UndoStack<>();
    private final Map<String, Integer> stock = new LinkedHashMap<>();
    private long nextTaskSequence;

    FarmOperations(int supplyQueueCapacity) {
        supplyRequests = new SupplyQueue(supplyQueueCapacity);
    }

    void addFarmTask(String name, int priority) {
        String taskName = requireName(name);
        if (priority < MIN_PRIORITY || priority > MAX_PRIORITY) {
            throw new IllegalArgumentException("Priority must be from " + MIN_PRIORITY + " to " + MAX_PRIORITY + ".");
        }
        farmTasks.add(new FarmTask(taskName, priority, nextTaskSequence++));
    }

    FarmTask takeNextFarmTask() {
        return farmTasks.poll();
    }

    void requestSupply(String item, int quantity) {
        String supplyItem = requireName(item);
        if (quantity <= 0) {
            throw new IllegalArgumentException("A supply request needs a quantity above zero.");
        }
        supplyRequests.enqueue(new SupplyRequest(supplyItem, quantity));
    }

    SupplyRequest processSupplyRequest() {
        return supplyRequests.dequeue();
    }

    boolean setStockQuantity(String item, int quantity) {
        String itemKey = stockKey(item);
        if (quantity < 0) {
            throw new IllegalArgumentException("A stock quantity cannot be negative.");
        }

        Integer previousQuantity = stock.get(itemKey);
        if (Objects.equals(previousQuantity, quantity)) {
            return false;
        }

        // Save the old value before changing stock. A null value means the item is new.
        stockHistory.push(new StockChange(itemKey, previousQuantity));
        stock.put(itemKey, quantity);
        return true;
    }

    boolean undoLastStockAdjustment() {
        StockChange change = stockHistory.pop();
        if (change == null) {
            return false;
        }

        // Restore directly. Calling setStockQuantity() here would create another undo entry.
        if (change.previousQuantity == null) {
            stock.remove(change.item);
        } else {
            stock.put(change.item, change.previousQuantity);
        }
        return true;
    }

    Integer getStockQuantity(String item) {
        return stock.get(stockKey(item));
    }

    Map<String, Integer> stockSnapshot() {
        return new LinkedHashMap<>(stock);
    }

    private static String stockKey(String item) {
        // Treat "Seeds" and " seeds " as the same stock item.
        return requireName(item).toLowerCase(Locale.ROOT);
    }

    private static String requireName(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Enter a name or item.");
        }
        return text.strip();
    }

    private static final class StockChange {
        final String item;
        final Integer previousQuantity;

        StockChange(String item, Integer previousQuantity) {
            this.item = item;
            this.previousQuantity = previousQuantity;
        }
    }

    static final class FarmTask {
        final String name;
        final int priority;
        final long sequence;

        FarmTask(String name, int priority, long sequence) {
            this.name = name;
            this.priority = priority;
            this.sequence = sequence;
        }
    }

    static final class SupplyRequest {
        final String item;
        final int quantity;

        SupplyRequest(String item, int quantity) {
            this.item = item;
            this.quantity = quantity;
        }
    }
}
