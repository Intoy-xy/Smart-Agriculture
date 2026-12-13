package tranks;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class FarmGraph {
    private final Map<String, ArrayList<String>> roads = new LinkedHashMap<>();

    public void addLocation(String location) {
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Location ID is required.");
        }
        roads.putIfAbsent(location, new ArrayList<>());
    }

    public boolean containsLocation(String location) {
        return roads.containsKey(location);
    }

    public void addRoad(String from, String to) {
        requireLocation(from);
        requireLocation(to);
        if (from.equals(to)) {
            throw new IllegalArgumentException("A road must connect different locations.");
        }
        if (!roads.get(from).contains(to)) {
            // Roads are two-way, so both locations store the connection.
            roads.get(from).add(to);
            roads.get(to).add(from);
        }
    }

    // BFS finds a path with the fewest road connections, not physical distance.
    public List<String> bfs(String start, String target) {
        requireLocation(start);
        requireLocation(target);
        Queue<String> queue = new ArrayDeque<>();
        Map<String, String> previous = new HashMap<>();
        queue.add(start);
        previous.put(start, null);

        while (!queue.isEmpty()) {
            String current = queue.remove();
            if (current.equals(target)) {
                List<String> path = new ArrayList<>();
                for (String node = target; node != null; node = previous.get(node)) {
                    path.add(node);
                }
                Collections.reverse(path);
                return path;
            }
            for (String neighbor : roads.get(current)) {
                if (!previous.containsKey(neighbor)) {
                    previous.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }
        return new ArrayList<>();
    }

    // DFS explores each reachable location once.
    public List<String> dfs(String start) {
        requireLocation(start);
        List<String> order = new ArrayList<>();
        visit(start, new HashSet<>(), order);
        return order;
    }

    private void visit(String location, Set<String> visited, List<String> order) {
        visited.add(location);
        order.add(location);
        for (String neighbor : roads.get(location)) {
            if (!visited.contains(neighbor)) {
                visit(neighbor, visited, order);
            }
        }
    }

    private void requireLocation(String location) {
        if (!containsLocation(location)) {
            throw new IllegalArgumentException("Unknown location: " + location);
        }
    }
}
