package jos;

import java.util.Objects;

public class FarmOperationsTest {
    public static void main(String[] args) {
        testPriorityAndTies();
        testSupplyQueueWraparound();
        testGenericStack();
        testStockUndo();
        testInvalidInput();
        System.out.println("5 farm operations checks passed.");
    }

    private static void testPriorityAndTies() {
        FarmOperations farm = new FarmOperations(3);
        farm.addFarmTask("Water seedlings", 1);
        farm.addFarmTask("Repair pump", 5);
        farm.addFarmTask("Check leaking valve", 5);

        expect("Repair pump", farm.takeNextFarmTask().name, "Highest priority first");
        expect("Check leaking valve", farm.takeNextFarmTask().name, "Earlier task wins a tie");
        expect("Water seedlings", farm.takeNextFarmTask().name, "Remaining task");
        expect(null, farm.takeNextFarmTask(), "Empty task queue");
    }

    private static void testSupplyQueueWraparound() {
        FarmOperations farm = new FarmOperations(2);
        farm.requestSupply("Seeds", 3);
        farm.requestSupply("Gloves", 2);
        expectThrows(IllegalStateException.class, () -> farm.requestSupply("Trays", 1));
        expect("Seeds", farm.processSupplyRequest().item, "First request out");
        farm.requestSupply("Trays", 1);
        expect("Gloves", farm.processSupplyRequest().item, "Wrapped queue preserves second request");
        expect("Trays", farm.processSupplyRequest().item, "Wrapped queue returns new request last");
        expect(null, farm.processSupplyRequest(), "Empty supply queue");
    }

    private static void testGenericStack() {
        UndoStack<String> crops = new UndoStack<>();
        crops.push("Seeds");
        crops.push("Tomatoes");
        expectThrows(NullPointerException.class, () -> crops.push(null));
        expect("Tomatoes", crops.pop(), "Last string added comes out first");
        expect("Seeds", crops.pop(), "First string comes out last");
        expect(null, crops.pop(), "An empty stack returns null");

        UndoStack<Integer> quantities = new UndoStack<>();
        for (int quantity = 0; quantity < 12; quantity++) {
            quantities.push(quantity);
        }
        for (int quantity = 11; quantity >= 0; quantity--) {
            expect(quantity, quantities.pop(), "A resized stack preserves integer order");
        }
    }

    private static void testStockUndo() {
        FarmOperations farm = new FarmOperations(3);
        farm.setStockQuantity("Seeds", 10);
        farm.setStockQuantity(" seeds ", 4);
        farm.setStockQuantity("Trays", 6);
        farm.setStockQuantity("Trays", 6);

        expect(true, farm.undoLastStockAdjustment(), "Undo latest actual change");
        expect(null, farm.getStockQuantity("Trays"), "Undo removes a newly added item");
        expect(4, farm.getStockQuantity("seeds"), "Other item still has its latest value");
        expect(true, farm.undoLastStockAdjustment(), "Undo preceding change");
        expect(10, farm.getStockQuantity("Seeds"), "Undo restores the previous quantity");
        expect(true, farm.undoLastStockAdjustment(), "Undo the original entry");
        expect(false, farm.undoLastStockAdjustment(), "Empty undo history");

        for (int quantity = 0; quantity < 20; quantity++) {
            farm.setStockQuantity("Seeds", quantity);
        }
        for (int quantity = 18; quantity >= 0; quantity--) {
            expect(true, farm.undoLastStockAdjustment(), "Undo after stack grows");
            expect(quantity, farm.getStockQuantity("Seeds"), "Stack growth preserves order");
        }
    }

    private static void testInvalidInput() {
        FarmOperations farm = new FarmOperations(1);
        expectThrows(IllegalArgumentException.class, () -> new FarmOperations(0));
        expectThrows(IllegalArgumentException.class, () -> farm.addFarmTask(" ", 3));
        expectThrows(IllegalArgumentException.class, () -> farm.addFarmTask("Harvest", 6));
        expectThrows(IllegalArgumentException.class, () -> farm.requestSupply("Seeds", 0));
        expectThrows(IllegalArgumentException.class, () -> farm.setStockQuantity("Seeds", -1));
        expect(null, farm.takeNextFarmTask(), "Rejected task leaves queue empty");
        expect(null, farm.processSupplyRequest(), "Rejected request leaves queue empty");
        expect(false, farm.undoLastStockAdjustment(), "Rejected edit leaves undo history empty");
    }

    private static void expect(Object expected, Object actual, String description) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(description + ": expected " + expected + ", got " + actual);
        }
    }

    private static void expectThrows(Class<? extends RuntimeException> type, Runnable operation) {
        try {
            operation.run();
        } catch (RuntimeException error) {
            if (type.isInstance(error)) {
                return;
            }
            throw error;
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
}
