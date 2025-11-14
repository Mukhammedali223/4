package com.smartcity.smartscheduling.graph.topo;

import com.smartcity.smartscheduling.graph.model.Edge;
import com.smartcity.smartscheduling.util.Metrics;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/** Kahn topological sort for a DAG represented by adjacency lists of Edge. */
public class KahnTopo {
    /**
     * Returns topological order of nodes 0..n-1 given adjacency lists compAdj.
     * If cycle is detected returns empty list.
     * Updates metrics.kahnPushes/kahnPops.
     */
    public static List<Integer> topoSort(List<List<Edge>> adj, Metrics metrics) {
        long t0 = System.nanoTime();
        int n = adj.size();
        int[] indeg = new int[n];
        for (int u = 0; u < n; u++) {
            for (Edge e : adj.get(u)) indeg[e.v]++;
        }
        Queue<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) if (indeg[i] == 0) { q.add(i); metrics.kahnPushes++; }
        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.poll(); metrics.kahnPops++;
            order.add(u);
            for (Edge e : adj.get(u)) {
                indeg[e.v]--;
                if (indeg[e.v] == 0) { q.add(e.v); metrics.kahnPushes++; }
            }
        }
        long t1 = System.nanoTime();
        metrics.timeTopoNs += (t1 - t0);
        if (order.size() != n) return new ArrayList<>(); // cycle
        return order;
    }
}
