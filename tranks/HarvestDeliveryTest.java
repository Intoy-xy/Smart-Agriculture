package tranks;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class HarvestDeliveryTest {
    private static int checks;

    public static void main(String[] args) {
        testHarvest();
        FarmGraph graph = testGraph();
        testDelivery(graph);
        System.out.println("Passed " + checks + " checks.");
    }

    private static void testHarvest() {
        HarvestMinHeap heap = new HarvestMinHeap();
        check(heap.peek() == null && heap.poll() == null, "empty heap");
        heap.add(new HarvestJob("TOM-003", "P1", "2026-12-20"));
        heap.add(new HarvestJob("TOM-002", "P2", "2026-12-15"));
        heap.add(new HarvestJob("TOM-001", "P1", "2026-12-15"));
        check(heap.peek().getBatchId().equals("TOM-001") && heap.size() == 3, "peek and tie");
        List<String> order = new ArrayList<>();
        while (!heap.isEmpty()) {
            order.add(heap.poll().getBatchId());
        }
        check(order.equals(List.of("TOM-001", "TOM-002", "TOM-003")), "harvest order");
        check(heap.poll() == null, "drained heap");
        System.out.println("Harvest order: " + order);

        rejects(() -> new HarvestJob("A", "P1", "2026-02-30"));
        rejects(() -> new HarvestJob("", "P1", "2026-12-01"));
        rejects(() -> new HarvestJob("A", null, "2026-12-01"));
        rejects(() -> new HarvestJob("A", "P1", ""));
        rejects(() -> heap.add(null));
        Random random = new Random(42);
        ArrayList<HarvestJob> expected = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            String date = LocalDate.of(2026, 1, 1).plusDays(random.nextInt(100)).toString();
            HarvestJob job = new HarvestJob("B" + i, "P1", date);
            heap.add(job);
            expected.add(job);
        }
        // Use a sorted copy as the expected result, not as part of the heap.
        expected.sort(Comparator.comparing(HarvestJob::getHarvestDate)
                .thenComparing(HarvestJob::getBatchId));
        for (HarvestJob job : expected) {
            check(heap.poll() == job, "heap order");
        }
        check(heap.isEmpty(), "fully drained");
    }

    private static FarmGraph testGraph() {
        FarmGraph graph = new FarmGraph();
        for (String id : List.of("S", "P1", "M1", "M2", "M3", "M4")) {
            graph.addLocation(id);
        }
        graph.addRoad("S", "P1");
        graph.addRoad("P1", "M1");
        graph.addRoad("S", "M2");
        graph.addRoad("M1", "M3");
        graph.addRoad("M2", "M3");
        graph.addLocation("S");
        graph.addRoad("S", "P1");
        check(graph.bfs("S", "M2").equals(List.of("S", "M2")), "direct path");
        check(graph.bfs("S", "M3").equals(List.of("S", "M2", "M3")), "shortest path");
        check(graph.bfs("M2", "S").equals(List.of("M2", "S")), "two-way road");
        check(graph.bfs("S", "S").equals(List.of("S")), "same location");
        check(graph.bfs("S", "M4").isEmpty(), "unreachable");
        check(graph.dfs("S").equals(List.of("S", "P1", "M1", "M3", "M2")), "DFS order");
        check(graph.dfs("M4").equals(List.of("M4")), "isolated DFS");
        rejects(() -> graph.addLocation(" "));
        rejects(() -> graph.addRoad("S", "unknown"));
        rejects(() -> graph.addRoad("S", "S"));
        rejects(() -> graph.bfs("S", "unknown"));
        rejects(() -> graph.dfs("unknown"));
        System.out.println("BFS: " + graph.bfs("S", "M3"));
        System.out.println("DFS: " + graph.dfs("S"));
        return graph;
    }

    private static void testDelivery(FarmGraph graph) {
        DeliveryPlanner planner = new DeliveryPlanner(graph);
        DeliveryPlanner.DeliveryPlan plan = planner.planRoute("S", List.of("M1", "M2", "M3", "M4", "M2"));
        check(plan.getVisitedMarkets().equals(List.of("M2", "M3", "M1")), "greedy visits");
        check(plan.getRoute().equals(List.of("S", "M2", "M3", "M1")), "complete route");
        check(plan.getUnreachableMarkets().equals(List.of("M4")), "unreachable market");
        check(plan.getRoadCount() == 3, "road count");
        check(planner.planRoute("S", List.of()).getRoute().equals(List.of("S")), "empty markets");
        check(planner.planRoute("S", List.of("S")).getRoadCount() == 0, "market at storage");
        check(planner.planRoute("S", List.of("M4")).getUnreachableMarkets().equals(List.of("M4")), "all unreachable");
        check(planner.planRoute("S", List.of("M3", "M1")).getVisitedMarkets().get(0).equals("M3"), "tie order");
        rejects(() -> planner.planRoute("S", List.of("unknown")));
        rejects(() -> planner.planRoute("unknown", List.of("M1")));
        rejects(() -> planner.planRoute("S", null));
        rejects(() -> new DeliveryPlanner(null));
        System.out.println("Delivery route: " + plan.getRoute());
        System.out.println("Unreachable markets: " + plan.getUnreachableMarkets());
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        checks++;
    }

    private static void rejects(Runnable operation) {
        try {
            operation.run();
        } catch (IllegalArgumentException expected) {
            checks++;
            return;
        }
        throw new AssertionError("Expected invalid input to be rejected.");
    }
}
