package app;

import ivan.BatchCatalog;
import ivan.CropBatch;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import tranks.DeliveryPlanner;
import tranks.FarmGraph;
import tranks.HarvestJob;
import tranks.HarvestMinHeap;

final class FarmSession {
    private static final String STORAGE = "S";
    private final List<String> plots = List.of("P1", "P2");
    private final Map<String, String> markets = new LinkedHashMap<>();
    private final BatchCatalog batches = new BatchCatalog();
    private final HarvestMinHeap pending = new HarvestMinHeap();
    private final Map<String, HarvestStatus> status = new LinkedHashMap<>();
    private final FarmGraph graph = new FarmGraph();
    private final DeliveryPlanner planner = new DeliveryPlanner(graph);

    FarmSession() {
        markets.put("M1", "Town Market");
        markets.put("M2", "Central Market");
        markets.put("M3", "Riverside Market");
        markets.put("M4", "Hilltop Market");
        graph.addLocation(STORAGE);
        plots.forEach(graph::addLocation);
        markets.keySet().forEach(graph::addLocation);
        graph.addRoad("S", "P1");
        graph.addRoad("S", "P2");
        graph.addRoad("S", "M2");
        graph.addRoad("P1", "M1");
        graph.addRoad("M2", "M3");
        graph.addRoad("M3", "M1");

        addBatch(new CropBatch("CAB-002", "Cabbage", 80, "2026-12-18", "P1"));
        addBatch(new CropBatch("CRN-003", "Corn", 140, "2026-12-19", "P2"));
        schedule("CAB-002");
        schedule("CRN-003");
    }

    void addBatch(CropBatch batch) {
        if (!plots.contains(batch.getPlotId())) {
            throw new IllegalArgumentException("Unknown farm plot: " + batch.getPlotId());
        }
        if (!batches.addBatch(batch)) {
            throw new IllegalArgumentException("Batch ID already exists: " + batch.getId());
        }
    }

    CropBatch findBatch(String id) {
        CropBatch batch = batches.findBatch(id);
        if (batch == null) {
            throw new IllegalArgumentException("Batch not found: " + id);
        }
        return batch;
    }

    CropBatch[] batchesById() {
        return batches.getBatchesSortedById();
    }

    List<String> history(String id) {
        findBatch(id);
        return batches.getEvents(id);
    }

    void schedule(String id) {
        CropBatch batch = findBatch(id);
        HarvestStatus existing = status.get(id);
        if (existing == HarvestStatus.SCHEDULED) {
            throw new IllegalArgumentException(id + " is already scheduled.");
        }
        if (existing != null) {
            throw new IllegalArgumentException(id + " has already been harvested.");
        }
        pending.add(new HarvestJob(id, batch.getPlotId(), batch.getHarvestDate()));
        status.put(id, HarvestStatus.SCHEDULED);
        batches.recordEvent(id, "Scheduled for " + batch.getHarvestDate());
    }

    HarvestJob nextHarvest() {
        return pending.peek();
    }

    HarvestJob completeHarvest() {
        HarvestJob job = pending.poll();
        if (job != null) {
            status.put(job.getBatchId(), HarvestStatus.HARVESTED);
            batches.recordEvent(job.getBatchId(), "Harvested and moved to storage " + STORAGE);
        }
        return job;
    }

    HarvestJob[] pendingHarvests() {
        return pending.snapshot();
    }

    Map<String, String> marketRecords() {
        return new LinkedHashMap<>(markets);
    }

    List<String> pathFromStorage(String target) {
        return graph.bfs(STORAGE, target);
    }

    List<String> reachableLocations() {
        return graph.dfs(STORAGE);
    }

    DeliveryPlanner.DeliveryPlan planDeliveries() {
        return planner.planRoute(STORAGE, List.copyOf(markets.keySet()));
    }

    List<String> deliver(String id, String market) {
        findBatch(id);
        if (!markets.containsKey(market)) {
            throw new IllegalArgumentException("Unknown market: " + market);
        }
        HarvestStatus current = status.get(id);
        if (current == HarvestStatus.DELIVERED) {
            throw new IllegalArgumentException(id + " has already been delivered.");
        }
        if (current != HarvestStatus.HARVESTED) {
            throw new IllegalArgumentException("Complete the harvest before delivery.");
        }
        List<String> path = pathFromStorage(market);
        if (path.isEmpty()) {
            throw new IllegalArgumentException("Market cannot be reached from storage: " + market);
        }
        // Record a delivery only after the harvest and a reachable route have been verified.
        status.put(id, HarvestStatus.DELIVERED);
        batches.recordEvent(id, "Delivered to " + market);
        return path;
    }

    private enum HarvestStatus {
        SCHEDULED, HARVESTED, DELIVERED
    }
}
