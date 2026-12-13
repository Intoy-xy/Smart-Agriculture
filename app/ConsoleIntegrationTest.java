package app;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public final class ConsoleIntegrationTest {
    public static void main(String[] args) {
        testConsoleDemo();
        testRejectedTransitions();
        System.out.println("Console demo and validation checks passed.");
    }

    private static void testConsoleDemo() {
        String output = runConsole(
                "2", "1", "TOM-001", "Tomato", "120", "2026-12-16", "P1", "2", "TOM-001", "0",
                "1", "1", "Water seedlings", "1", "1", "Repair pump", "5", "2",
                "3", "Seeds", "3", "3", "Gloves", "2", "4", "4",
                "5", "Seeds", "10", "5", "Gloves", "2", "5", "Seeds", "4", "7", "0",
                "1", "6", "0",
                "3", "1", "TOM-001", "2", "0",
                "5",
                "1", "1", "3", "2", "1", "seeds", "0",
                "2", "1", "4", "2", "2", "TOM-001", "0",
                "3", "1", "5", "2", "3", "m2", "0",
                "0",
                "3", "3", "0",
                "4", "1", "M1", "2", "3", "4", "TOM-001", "M2", "0",
                "2", "4", "TOM-001", "0", "0");
        expectOrdered(output, "Registered TOM-001", "Found: TOM-001", "Next task: Repair pump",
                "Processed request: 3 x Seeds", "Processed request: 2 x Gloves",
                "Last stock adjustment undone.", "seeds = 10", "Scheduled TOM-001",
                "Next harvest: TOM-001", "Sorted stock using insertion", "Found: seeds | 10",
                "Sorted scheduled harvests using merge", "Found: TOM-001",
                "Sorted markets using quick", "Found: M2",
                "Harvested TOM-001", "BFS path: [S, P1, M1]", "DFS order:",
                "Delivery route:", "Unreachable markets: [M4]", "Delivered TOM-001 to M2",
                "Registered at plot P1", "Scheduled for 2026-12-16", "Harvested and moved to storage S",
                "Delivered to M2");
    }

    private static void testRejectedTransitions() {
        String output = runConsole(
                "bad", "2", "1", "TOM-001", "Tomato", "120", "2026-12-16", "BAD",
                "1", "TOM-001", "Tomato", "120", "2026-12-16", "P1",
                "1", "TOM-001", "Tomato", "1", "2026-12-16", "P1", "0",
                "3", "1", "MISSING", "1", "TOM-001", "1", "TOM-001", "0",
                "4", "4", "TOM-001", "M2", "0",
                "3", "3", "0",
                "4", "1", "M4", "4", "TOM-001", "P1", "4", "TOM-001", "M4",
                "4", "TOM-001", "M2", "4", "TOM-001", "M2", "0", "0");
        expectOrdered(output, "Enter a whole number.", "Unknown farm plot: BAD",
                "Registered TOM-001", "Batch ID already exists: TOM-001",
                "Batch not found: MISSING", "Scheduled TOM-001", "TOM-001 is already scheduled.",
                "Complete the harvest before delivery.", "Harvested TOM-001",
                "Destination cannot be reached from storage.", "Unknown market: P1",
                "Market cannot be reached from storage: M4",
                "Delivered TOM-001 to M2", "TOM-001 has already been delivered.");
    }

    private static String runConsole(String... lines) {
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try (Scanner input = new Scanner(String.join("\n", lines));
                PrintStream output = new PrintStream(captured, true, StandardCharsets.UTF_8)) {
            new Main(input, output).run();
        }
        return captured.toString(StandardCharsets.UTF_8);
    }

    private static void expectOrdered(String output, String... items) {
        int from = 0;
        for (String item : items) {
            int position = output.indexOf(item, from);
            if (position < 0) {
                throw new AssertionError("Missing or out of order: " + item + "\n" + output);
            }
            from = position + item.length();
        }
    }
}
