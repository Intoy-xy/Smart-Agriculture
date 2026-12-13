package tranks;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class DeliveryPlanner {
    private final FarmGraph graph;

    public DeliveryPlanner(FarmGraph graph) {
        if (graph == null) {
            throw new IllegalArgumentException("Farm graph is required.");
        }
        this.graph = graph;
    }

    public DeliveryPlan planRoute(String storage, List<String> markets) {
        if (!graph.containsLocation(storage) || markets == null) {
            throw new IllegalArgumentException("Valid storage and a market list are required.");
        }
        Set<String> remaining = new LinkedHashSet<>(markets);
        for (String market : remaining) {
            if (!graph.containsLocation(market)) {
                throw new IllegalArgumentException("Unknown market: " + market);
            }
        }
        List<String> route = new ArrayList<>();
        List<String> visited = new ArrayList<>();
        String current = storage;
        route.add(current);

        while (!remaining.isEmpty()) {
            String nearest = null;
            List<String> bestPath = new ArrayList<>();
            for (String market : remaining) {
                List<String> path = graph.bfs(current, market);
                // Greedy choice: take the reachable market with the fewest roads.
                // Equal distances keep the first market in the input list.
                if (!path.isEmpty() && (nearest == null || path.size() < bestPath.size())) {
                    nearest = market;
                    bestPath = path;
                }
            }
            if (nearest == null) {
                break;
            }
            // Skip the first location because it is already at the end of the route.
            route.addAll(bestPath.subList(1, bestPath.size()));
            visited.add(nearest);
            remaining.remove(nearest);
            current = nearest;
        }
        // Greedy routing does not guarantee the shortest overall trip.
        return new DeliveryPlan(route, visited, new ArrayList<>(remaining));
    }

    public static class DeliveryPlan {
        private final List<String> route;
        private final List<String> visitedMarkets;
        private final List<String> unreachableMarkets;

        private DeliveryPlan(List<String> route, List<String> visited, List<String> unreachable) {
            this.route = List.copyOf(route);
            this.visitedMarkets = List.copyOf(visited);
            this.unreachableMarkets = List.copyOf(unreachable);
        }

        public List<String> getRoute() {
            return route;
        }

        public List<String> getVisitedMarkets() {
            return visitedMarkets;
        }

        public List<String> getUnreachableMarkets() {
            return unreachableMarkets;
        }

        public int getRoadCount() {
            return route.size() - 1;
        }
    }
}
