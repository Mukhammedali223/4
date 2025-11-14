package com.smartcity.smartscheduling.graph.scc;

import com.smartcity.smartscheduling.graph.model.Edge;
import com.smartcity.smartscheduling.graph.model.Graph;
import com.smartcity.smartscheduling.util.Metrics;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds condensation DAG from original Graph and SCC mapping.
 * Keeps inter-component edges with their original weights.
 */
public class Condensation {
    public final int componentsCount;
    public final List<List<Edge>> compAdj;
    public final int[] compOfNode;
    public final int[] compSizes;

    public Condensation(Graph g, List<List<Integer>> components, Metrics metrics) {
        long t0 = System.nanoTime();
        componentsCount = components.size();
        compAdj = new ArrayList<>(componentsCount);
        for (int i = 0; i < componentsCount; i++) compAdj.add(new ArrayList<>());
        compOfNode = new int[g.n];
        compSizes = new int[componentsCount];
        for (int i = 0; i < components.size(); i++) {
            for (int v : components.get(i)) {
                compOfNode[v] = i;
                compSizes[i]++;
            }
        }
        for (Edge e : g.edges) {
            int cu = compOfNode[e.u];
            int cv = compOfNode[e.v];
            if (cu != cv) {
                compAdj.get(cu).add(new Edge(cu, cv, e.w));
            }
        }
        long t1 = System.nanoTime();
        metrics.timeCondensationNs += (t1 - t0);
    }
}
