package com.cocoonsilk.phase2;

import com.cocoonsilk.phase1.CustomLinkedList;
import com.cocoonsilk.phase1.LinkedQueue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * PHASE 2 - "Introducing basic graph representation (adjacency list/matrix)" and
 *           "Performing simple traversal (BFS or DFS - one approach)".
 *
 * Vertices = sericulture market towns, edges = trade/transport routes (distance in km).
 * The graph is UNDIRECTED.
 *
 * Representation : adjacency LIST (each market -> our own CustomLinkedList of routes)
 *                  + an adjacency MATRIX generated from it for display.
 * Traversal      : BFS (Breadth First Search) using our own LinkedQueue.
 *                  BFS also gives the route with the FEWEST STOPS between two markets.
 */
public class MarketGraph {

    public static class Route {
        public final String to;
        public final int km;

        Route(String to, int km) {
            this.to = to;
            this.km = km;
        }
    }

    private final Map<String, CustomLinkedList<Route>> adjacency = new LinkedHashMap<>();

    public void addMarket(String name) {
        adjacency.putIfAbsent(name, new CustomLinkedList<>());
    }

    public void addRoute(String a, String b, int km) {
        addMarket(a);
        addMarket(b);
        adjacency.get(a).addLast(new Route(b, km));
        adjacency.get(b).addLast(new Route(a, km));
    }

    public boolean hasMarket(String name) {
        return adjacency.containsKey(name);
    }

    public List<String> markets() {
        return new ArrayList<>(adjacency.keySet());
    }

    public List<Route> neighbours(String market) {
        CustomLinkedList<Route> list = adjacency.get(market);
        return list == null ? Collections.emptyList() : list.toList();
    }

    /** matrix[i][j] = distance in km, 0 = no direct route. */
    public int[][] adjacencyMatrix() {
        List<String> names = markets();
        int n = names.size();
        Map<String, Integer> index = new HashMap<>();
        for (int i = 0; i < n; i++) index.put(names.get(i), i);

        int[][] matrix = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (Route r : neighbours(names.get(i))) {
                matrix[i][index.get(r.to)] = r.km;
            }
        }
        return matrix;
    }

    /** BFS visiting order starting from 'start' (level by level). */
    public List<String> bfs(String start) {
        requireMarket(start);
        List<String> order = new ArrayList<>();
        Map<String, Boolean> visited = new HashMap<>();
        LinkedQueue<String> queue = new LinkedQueue<>();

        queue.enqueue(start);
        visited.put(start, true);
        while (!queue.isEmpty()) {
            String current = queue.dequeue();
            order.add(current);
            for (Route r : neighbours(current)) {
                if (!visited.containsKey(r.to)) {
                    visited.put(r.to, true);
                    queue.enqueue(r.to);
                }
            }
        }
        return order;
    }

    /** BFS level (number of stops away from start) for every reachable market. */
    public Map<String, Integer> bfsLevels(String start) {
        requireMarket(start);
        Map<String, Integer> level = new LinkedHashMap<>();
        LinkedQueue<String> queue = new LinkedQueue<>();
        queue.enqueue(start);
        level.put(start, 0);
        while (!queue.isEmpty()) {
            String current = queue.dequeue();
            for (Route r : neighbours(current)) {
                if (!level.containsKey(r.to)) {
                    level.put(r.to, level.get(current) + 1);
                    queue.enqueue(r.to);
                }
            }
        }
        return level;
    }

    /** Route with the fewest stops from -> to using BFS parent links. Empty list if unreachable. */
    public List<String> fewestStopsPath(String from, String to) {
        requireMarket(from);
        requireMarket(to);
        Map<String, String> parent = new HashMap<>();
        LinkedQueue<String> queue = new LinkedQueue<>();
        queue.enqueue(from);
        parent.put(from, null);

        while (!queue.isEmpty()) {
            String current = queue.dequeue();
            if (current.equals(to)) break;
            for (Route r : neighbours(current)) {
                if (!parent.containsKey(r.to)) {
                    parent.put(r.to, current);
                    queue.enqueue(r.to);
                }
            }
        }
        if (!parent.containsKey(to)) return Collections.emptyList();

        List<String> path = new ArrayList<>();
        for (String at = to; at != null; at = parent.get(at)) path.add(at);
        Collections.reverse(path);
        return path;
    }

    /** Total km along a path. */
    public int pathDistance(List<String> path) {
        int total = 0;
        for (int i = 0; i + 1 < path.size(); i++) {
            for (Route r : neighbours(path.get(i))) {
                if (r.to.equals(path.get(i + 1))) { total += r.km; break; }
            }
        }
        return total;
    }

    private void requireMarket(String name) {
        if (!hasMarket(name)) throw new IllegalArgumentException("Unknown market: " + name);
    }
}
