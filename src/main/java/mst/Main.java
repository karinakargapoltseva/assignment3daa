package mst;

import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Main {
    public static void main(String[] args) throws IOException {

        String inputPath = "src/main/resources/input_example.json";
        String json = new String(Files.readAllBytes(Paths.get(inputPath)));
        Gson gson = new Gson();

        JsonObject obj = JsonParser.parseString(json).getAsJsonObject();

        JsonArray graphs;


        if (obj.has("graphs")) {
            graphs = obj.getAsJsonArray("graphs");
        } else {
            graphs = new JsonArray();
            graphs.add(obj);
        }

        for (JsonElement graphElem : graphs) {
            JsonObject graph = graphElem.getAsJsonObject();

            int graphId = graph.has("id") ? graph.get("id").getAsInt() : 1;

            JsonArray vertices = graph.has("nodes") ? graph.getAsJsonArray("nodes") : graph.getAsJsonArray("vertices");
            JsonArray edgesJson = graph.getAsJsonArray("edges");

            Map<String, Integer> idx = new HashMap<>();
            int id = 0;
            for (JsonElement v : vertices) {
                idx.put(v.getAsString(), id++);
            }

            int n = idx.size();
            List<Edge> edges = new ArrayList<>();

            for (JsonElement e : edgesJson) {
                JsonObject jo = e.getAsJsonObject();


                String su = jo.has("from") ? jo.get("from").getAsString() : jo.get("u").getAsString();
                String sv = jo.has("to") ? jo.get("to").getAsString() : jo.get("v").getAsString();
                int w = jo.has("weight") ? jo.get("weight").getAsInt() : jo.get("w").getAsInt();

                edges.add(new Edge(idx.get(su), idx.get(sv), w, su, sv));
            }

            Kruskal.Result result = Kruskal.run(n, edges);

            JsonObject out = new JsonObject();
            out.addProperty("algorithm", "Kruskal");
            out.addProperty("graph_id", graphId);

            JsonArray mstArr = new JsonArray();
            for (Edge e : result.mstEdges) {
                JsonObject jo = new JsonObject();
                jo.addProperty("u", e.su);
                jo.addProperty("v", e.sv);
                jo.addProperty("w", e.w);
                mstArr.add(jo);
            }

            out.add("mst_edges", mstArr);
            out.addProperty("total_cost", result.totalCost);
            out.addProperty("original_vertices", n);
            out.addProperty("original_edges", edges.size());

            JsonObject ops = new JsonObject();
            ops.addProperty("edge_comparisons", result.edgeComparisons);
            ops.addProperty("find_operations", result.findOperations);
            ops.addProperty("union_operations", result.unionOperations);
            out.add("operation_counts", ops);

            out.addProperty("execution_time_ms", result.executionTimeMs);

            String outputFile = "output_kruskal_graph" + graphId + ".json";
            Files.write(Paths.get(outputFile),
                    new GsonBuilder().setPrettyPrinting().create().toJson(out).getBytes());

            System.out.println("Output written to " + outputFile);
        }
    }
}
