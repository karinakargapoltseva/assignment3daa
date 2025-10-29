package mst;

public class Edge implements Comparable<Edge> {
    public int u, v;
    public int w;
    public String su, sv;

    public Edge(int u, int v, int w, String su, String sv) {
        this.u = u;
        this.v = v;
        this.w = w;
        this.su = su;
        this.sv = sv;
    }

    @Override
    public int compareTo(Edge other) {
        return Integer.compare(this.w, other.w);
    }
}
