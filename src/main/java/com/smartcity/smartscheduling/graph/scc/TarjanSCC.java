package com.smartcity.smartscheduling.graph.scc;

import com.smartcity.smartscheduling.graph.model.Graph;
import com.smartcity.smartscheduling.util.Metrics;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * Tarjan's algorithm for SCC with basic instrumentation via Metrics.
 */
public class TarjanSCC {
    private final Graph g;
    private final int n;
    private final int[] index;
    private final int[] low;
    private final boolean[] onStack;
    private final Stack<Integer> stack = new Stack<>();
    private int idx = 0;
    private final List<List<Integer>> components = new ArrayList<>();
    private final Metrics metrics;

    public TarjanSCC(Graph g, Metrics metrics) {
        this.g = g;
        this.n = g.n;
        index = new int[n];
        low = new int[n];
        onStack = new boolean[n];
        for (int i = 0; i < n; i++) index[i] = -1;
        this.metrics = metrics;
    }

    public List<List<Integer>> run() {
        long t0 = System.nanoTime();
        for (int v = 0; v < n; v++) {
            if (index[v] == -1) dfs(v);
        }
        long t1 = System.nanoTime();
        metrics.timeSCCNs += (t1 - t0);
        return components;
    }

    private void dfs(int v) {
        index[v] = low[v] = idx++;
        stack.push(v);
        onStack[v] = true;
        metrics.sccNodeVisits++;
        for (var e : g.adj.get(v)) {
            metrics.sccEdgeTraversals++;
            int to = e.v;
            if (index[to] == -1) {
                dfs(to);
                low[v] = Math.min(low[v], low[to]);
            } else if (onStack[to]) {
                low[v] = Math.min(low[v], index[to]);
            }
        }
        if (low[v] == index[v]) {
            List<Integer> comp = new ArrayList<>();
            int w;
            do {
                w = stack.pop();
                onStack[w] = false;
                comp.add(w);
            } while (w != v);
            components.add(comp);
        }
    }
}
