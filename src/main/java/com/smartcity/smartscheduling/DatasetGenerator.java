package com.smartcity.smartscheduling;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.File;
import java.io.IOException;
import java.util.Random;

/**
 * Generates 9 datasets into ./data/:
 * - small: 3 variants (6-10 nodes)
 * - medium: 3 variants (10-20)
 * - large: 3 variants (20-50)
 *
 * Use: run this class (it will create /data if missing)
 */
public class DatasetGenerator {
    public static void main(String[] args) throws IOException {
        ObjectMapper om = new ObjectMapper();
        File dataDir = new File("data");
        if (!dataDir.exists()) dataDir.mkdirs();
        Random rnd = new Random(42);

        // small (6-10) : first 3 files
        for (int i = 0; i < 3; i++) {
            int n = 6 + i; // 6,7,8
            ObjectNode root = om.createObjectNode();
            root.put("directed", true);
            root.put("n", n);
            ArrayNode edges = root.putArray("edges");
            // create a chain plus optional extra edges to create 1-2 cycles for some
            for (int u = 0; u < n-1; u++) {
                ObjectNode e = om.createObjectNode();
                e.put("u", u);
                e.put("v", u+1);
                e.put("w", 1 + rnd.nextInt(5));
                edges.add(e);
            }
            if (i % 2 == 0) { // add a small cycle
                ObjectNode e = om.createObjectNode();
                e.put("u", 2);
                e.put("v", 1);
                e.put("w", 2);
                edges.add(e);
            }
            root.put("source", 0);
            root.put("weight_model", "edge");
            om.writerWithDefaultPrettyPrinter().writeValue(new File(dataDir, "small-" + (i+1) + ".json"), root);
        }

        // medium (10-20) : 3 files
        for (int i = 0; i < 3; i++) {
            int n = 10 + i*3; // 10,13,16
            ObjectNode root = om.createObjectNode();
            root.put("directed", true);
            root.put("n", n);
            ArrayNode edges = root.putArray("edges");
            // create clusters + interconnections
            for (int u = 0; u < n; u++) {
                // random outgoing edges
                int outs = 1 + rnd.nextInt(3);
                for (int k = 0; k < outs; k++) {
                    int v = rnd.nextInt(n);
                    if (v == u) continue;
                    ObjectNode e = om.createObjectNode();
                    e.put("u", u);
                    e.put("v", v);
                    e.put("w", 1 + rnd.nextInt(10));
                    edges.add(e);
                }
            }
            root.put("source", rnd.nextInt(n));
            root.put("weight_model", "edge");
            om.writerWithDefaultPrettyPrinter().writeValue(new File(dataDir, "medium-" + (i+1) + ".json"), root);
        }

        // large (20-50) : 3 files
        for (int i = 0; i < 3; i++) {
            int n = 20 + i*10; // 20,30,40
            ObjectNode root = om.createObjectNode();
            root.put("directed", true);
            root.put("n", n);
            ArrayNode edges = root.putArray("edges");
            double density = (i==0) ? 0.05 : (i==1) ? 0.1 : 0.2;
            for (int u = 0; u < n; u++) {
                for (int v = 0; v < n; v++) {
                    if (u == v) continue;
                    if (rnd.nextDouble() < density) {
                        ObjectNode e = om.createObjectNode();
                        e.put("u", u);
                        e.put("v", v);
                        e.put("w", 1 + rnd.nextInt(20));
                        edges.add(e);
                    }
                }
            }
            root.put("source", rnd.nextInt(n));
            root.put("weight_model", "edge");
            om.writerWithDefaultPrettyPrinter().writeValue(new File(dataDir, "large-" + (i+1) + ".json"), root);
        }

        // also write the example provided in the assignment as tasks.json
        ObjectNode tasks = om.createObjectNode();
        tasks.put("directed", true);
        tasks.put("n", 8);
        ArrayNode edges = tasks.putArray("edges");
        edges.add(objectEdge(0,1,3,om));
        edges.add(objectEdge(1,2,2,om));
        edges.add(objectEdge(2,3,4,om));
        edges.add(objectEdge(3,1,1,om));
        edges.add(objectEdge(4,5,2,om));
        edges.add(objectEdge(5,6,5,om));
        edges.add(objectEdge(6,7,1,om));
        tasks.put("source", 4);
        tasks.put("weight_model", "edge");
        om.writerWithDefaultPrettyPrinter().writeValue(new File(dataDir, "tasks.json"), tasks);

        System.out.println("Generated datasets in " + dataDir.getAbsolutePath());
    }

    private static ObjectNode objectEdge(int u, int v, int w, ObjectMapper om) {
        ObjectNode e = om.createObjectNode();
        e.put("u", u);
        e.put("v", v);
        e.put("w", w);
        return e;
    }
}
