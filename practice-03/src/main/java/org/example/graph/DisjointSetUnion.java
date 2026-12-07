package org.example.graph;

/**
 * Система непересекающихся множеств со сжатием путей и объединением по размеру.
 * Амортизированное время операции — O(α(n)), где α — обратная функция Аккермана.
 */
public class DisjointSetUnion {
    private final int[] parent;
    private final int[] size;

    public DisjointSetUnion(int n) {
        parent = new int[n];
        size = new int[n];
        for (int v = 0; v < n; v++) {
            parent[v] = v;
            size[v] = 1;
        }
    }

    /** Возвращает корень множества, сжимая путь к нему. */
    private int find(int v) {
        if (parent[v] != v) {
            parent[v] = find(parent[v]);
        }
        return parent[v];
    }

    /** Объединяет множества и возвращает false, если они уже объединены. */
    public boolean union(int a, int b) {
        int rootA = find(a);
        int rootB = find(b);
        if (rootA == rootB) {
            return false;
        }

        // Меньшее множество присоединяется к большему.
        if (size[rootA] < size[rootB]) {
            int tmp = rootA;
            rootA = rootB;
            rootB = tmp;
        }
        parent[rootB] = rootA;
        size[rootA] += size[rootB];
        return true;
    }
}
