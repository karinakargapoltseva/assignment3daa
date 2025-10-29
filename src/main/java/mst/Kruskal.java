package mst;

import java.util.*;

public class Kruskal {
    public static Result run(int n, List<Edge> edges) {
        long start = System.nanoTime();

        Collections.sort(edges);


        long edgeComparisons = edges.size() * (long)(Math.log(Math.max(1, edges.size())) / Math.log(2) + 1);

        DisjointSet ds = new DisjointSet(n);
        List<Edge> mst = new ArrayList<>();
        int totalCost = 0;

        for (Edge e : edges) {
            int ru = ds.find(e.u);
            int rv = ds.find(e.v);
            if (ru != rv) {
                boolean merged = ds.union(ru, rv);
                if (merged) {
                    mst.add(e);
                    totalCost += e.w;
                }
            }
            if (mst.size() == n - 1) break;
        }

        long end = System.nanoTime();
        long timeMs = (end - start) / 1_000_000;

        Result res = new Result();
        res.mstEdges = mst;
        res.totalCost = totalCost;
        res.executionTimeMs = timeMs;
        res.edgeComparisons = edgeComparisons;
        res.findOperations = ds.findCount;
        res.unionOperations = ds.unionCount;
        return res;
    }

    public static class Result {
        public List<Edge> mstEdges;
        public int totalCost;
        public long executionTimeMs;
        public long edgeComparisons;
        public long findOperations;
        public long unionOperations;
    }
}
