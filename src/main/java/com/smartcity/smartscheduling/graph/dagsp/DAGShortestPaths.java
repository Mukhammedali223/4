package com.smartcity.smartscheduling.graph.dagsp;

import com.smartcity.smartscheduling.graph.model.Edge;
import com.smartcity.smartscheduling.util.Metrics;

import java.util.Arrays;
import java.util.List;

/**
 * Single-source shortest and longest paths on a DAG (edge-weighted).
 */
public class DAGShortestPaths {
    public static final long INF = Long.MAX_VALUE / 4;

    /**
     * Shortest distances from source on DAG. Returns Result (dist[], parent[]).
     * parent[v] = previous node on best path or -1.
     * metrics.dagRelaxations incremented for each relaxation attempt.
     */
    public static Result shortestPaths(List<List<Edge>> adj, List<Integer> topoOrder, int source, Metrics metrics) {
        long t0 = System.nanoTime();
        int n = adj.size();
        long[] dist = new long[n];
        int[] parent = new int[n];
        Arrays.fill(dist, INF);
        Arrays.fill(parent, -1);
        dist[source] = 0;
        // relax in topo order
        for (int u : topoOrder) {
            if (dist[u] == INF) continue;
            for (Edge e : adj.get(u)) {
                int v = e.v;
                long nd = dist[u] + e.w;
                metrics.dagRelaxations++;
                if (nd < dist[v]) {
                    dist[v] = nd;
                    parent[v] = u;
                }
            }
        }
        long t1 = System.nanoTime();
        metrics.timeDagSpNs += (t1 - t0);
        return new Result(dist, parent);
    }

    /**
     * Longest distances from source (critical path). Returns Result (dist[], parent[]).
     */
    public static Result longestPaths(List<List<Edge>> adj, List<Integer> topoOrder, int source, Metrics metrics) {
        long t0 = System.nanoTime();
        int n = adj.size();
        long[] dist = new long[n];
        int[] parent = new int[n];
        Arrays.fill(dist, Long.MIN_VALUE / 4);
        Arrays.fill(parent, -1);
        dist[source] = 0;
        for (int u : topoOrder) {
            if (dist[u] <= Long.MIN_VALUE / 8) continue;
            for (Edge e : adj.get(u)) {
                int v = e.v;
                long nd = dist[u] + e.w;
                metrics.dagRelaxations++;
                if (nd > dist[v]) {
                    dist[v] = nd;
                    parent[v] = u;
                }
            }
        }
        long t1 = System.nanoTime();
        metrics.timeDagSpNs += (t1 - t0);
        return new Result(dist, parent);
    }

    public static class Result {
        public final long[] dist;
        public final int[] parent;
        public Result(long[] dist, int[] parent) {
            this.dist = dist; this.parent = parent;
        }
    }

    /** Reconstruct path source->target using parent array. */
    public static java.util.List<Integer> reconstructPath(int target, int source, int[] parent) {
        java.util.LinkedList<Integer> path = new java.util.LinkedList<>();
        int cur = target;
        while (cur != -1) {
            path.addFirst(cur);
            if (cur == source) break;
            cur = parent[cur];
        }
        if (path.isEmpty() || path.getFirst() != source) return java.util.List.of(); // not reachable
        return path;
    }
}
