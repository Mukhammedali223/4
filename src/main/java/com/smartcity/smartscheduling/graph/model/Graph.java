package com.smartcity.smartscheduling.graph.model;

import java.util.ArrayList;
import java.util.List;

/** Directed weighted graph model. */
public class Graph {
    public final int n;
    public final List<Edge> edges = new ArrayList<>();
    public final List<List<Edge>> adj;

    public Graph(int n) {
        this.n = n;
        adj = new ArrayList<>(n);
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
    }

    public void addEdge(int u, int v, long w) {
        Edge e = new Edge(u, v, w);
        edges.add(e);
        adj.get(u).add(e);
    }
}
