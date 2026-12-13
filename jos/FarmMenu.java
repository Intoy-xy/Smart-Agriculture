package jos;

import java.io.PrintStream;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

public final class FarmMenu {
    private static final int SUPPLY_QUEUE_CAPACITY = 10;

    private final Scanner input;
    private final PrintStream output;
    private final FarmOperations farm = new FarmOperations(SUPPLY_QUEUE_CAPACITY);

    public FarmMenu(Scanner input, PrintStream output) {
        this.input = input;
        this.output = output;
    }

    public Map<String, Integer> stockSnapshot() {
        return farm.stockSnapshot();
    }

    public static void main(String[] args) {
        FarmMenu menu = new FarmMenu(new Scanner(System.in), System.out);
        menu.run();
    }

    // The team menu can reuse this instance to keep its session data between visits.
    public void run() {
        while (true) {
            printOptions();
            try {
                switch (readNumber("Choice")) {
                    case 1:
                        addFarmTask();
                        break;
                    case 2:
                        takeNextFarmTask();
                        break;
                    case 3:
                        requestSupply();
                        break;
                    case 4:
                        processSupplyRequest();
                        break;
                    case 5:
                        setStockQuantity();
                        break;
                    case 6:
                        showStock();
                        break;
                    case 7:
                        undoStockAdjustment();
                        break;
                    case 0:
                        return;
                    default:
                        output.println("Choose an option from 0 to 7.");
                }
            } catch (NoSuchElementException endOfInput) {
                return;
            } catch (IllegalArgumentException | IllegalStateException error) {
                output.println(error.getMessage());
            }
        }
    }

    private void printOptions() {
        output.println();
        output.println("Farm operations");
        output.println("1. Add farm task");
        output.println("2. Take next farm task");
        output.println("3. Request supplies");
        output.println("4. Process oldest supply request");
        output.println("5. Set stock quantity");
        output.println("6. Show stock");
        output.println("7. Undo last stock adjustment");
        output.println("0. Exit farm operations");
    }

    private void addFarmTask() {
        String name = readLine("Task name");
        String priorityPrompt = "Priority (" + FarmOperations.MIN_PRIORITY
                + " to " + FarmOperations.MAX_PRIORITY + ")";
        int priority = readNumber(priorityPrompt);
        farm.addFarmTask(name, priority);
        output.println("Task added.");
    }

    private void takeNextFarmTask() {
        FarmOperations.FarmTask task = farm.takeNextFarmTask();
        if (task == null) {
            output.println("No farm tasks are waiting.");
            return;
        }
        output.println("Next task: " + task.name + " (priority " + task.priority + ")");
    }

    private void requestSupply() {
        farm.requestSupply(readLine("Supply name"), readNumber("Requested quantity"));
        output.println("Supply request added.");
    }

    private void processSupplyRequest() {
        FarmOperations.SupplyRequest request = farm.processSupplyRequest();
        if (request == null) {
            output.println("No supply requests are waiting.");
            return;
        }
        output.println("Processed request: " + request.quantity + " x " + request.item);
    }

    private void setStockQuantity() {
        boolean changed = farm.setStockQuantity(readLine("Stock item"), readNumber("New quantity"));
        output.println(changed ? "Stock updated." : "Stock already has that quantity.");
    }

    private void showStock() {
        Map<String, Integer> stock = farm.stockSnapshot();
        if (stock.isEmpty()) {
            output.println("No stock items recorded.");
            return;
        }

        for (Map.Entry<String, Integer> entry : stock.entrySet()) {
            output.println(entry.getKey() + " = " + entry.getValue());
        }
    }

    private void undoStockAdjustment() {
        if (farm.undoLastStockAdjustment()) {
            output.println("Last stock adjustment undone.");
        } else {
            output.println("No stock adjustments to undo.");
        }
    }

    private int readNumber(String prompt) {
        String text = readLine(prompt);
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Enter a whole number for " + prompt.toLowerCase(Locale.ROOT) + ".");
        }
    }

    private String readLine(String prompt) {
        output.print(prompt + ": ");
        return input.nextLine().strip();
    }
}
