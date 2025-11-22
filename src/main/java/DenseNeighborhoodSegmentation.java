import java.util.*;

/**
 * Algorithme de segmentation basé sur les voisinages denses (DBSCAN)
 */
public class DenseNeighborhoodSegmentation {
    private double epsilon;      // Distance maximale entre voisins
    private int minPoints;       // Nombre minimum de points pour former un cluster
    private SimilarityMeasure sim;  // Mesure de similarité utilisée

    public DenseNeighborhoodSegmentation(double epsilon, int minPoints, SimilarityMeasure sim) {
        this.epsilon = epsilon;
        this.minPoints = minPoints;
        this.sim = sim;
    }

    public List<StringCluster> segment(List<String> data) {
        int n = data.size();
        // Tableau pour marquer les points déjà visités
        boolean[] visited = new boolean[n];
        List<StringCluster> clusters = new ArrayList<>();

        // Parcours de tous les points
        for (int i = 0; i < n; i++) {
            if (visited[i]) continue;

            visited[i] = true;
            // Recherche des voisins du point courant
            List<Integer> neighbors = getNeighbors(data, i);

            // Si le point n'a pas assez de voisins, on passe au suivant
            if (neighbors.size() < minPoints) continue;

            // Création d'un nouveau cluster
            StringCluster cluster = new StringCluster();
            // Expansion du cluster à partir du point courant
            expandCluster(data, i, neighbors, cluster, visited);
            clusters.add(cluster);
        }
        return clusters;
    }

    // Trouve les voisins d'un point dans le rayon epsilon
    private List<Integer> getNeighbors(List<String> data, int idx) {
        List<Integer> neighbors = new ArrayList<>();
        String base = data.get(idx);
        // Parcours de tous les points pour trouver les voisins
        for (int i = 0; i < data.size(); i++) {
            if (i != idx && sim.calculate(base, data.get(i)) <= epsilon) {
                neighbors.add(i);
            }
        }
        return neighbors;
    }

    // Étend un cluster à partir d'un point de départ
    private void expandCluster(List<String> data, int idx, List<Integer> neighbors,
                               StringCluster cluster, boolean[] visited) {
        // Ajout du point de départ au cluster
        cluster.addString(data.get(idx));
        // File pour gérer l'expansion du cluster
        Queue<Integer> queue = new LinkedList<>(neighbors);
        
        while (!queue.isEmpty()) {
            int curr = queue.poll();
            if (!visited[curr]) {
                visited[curr] = true;
                // Recherche des voisins du point courant
                List<Integer> currNeighbors = getNeighbors(data, curr);
                // Si le point a assez de voisins, on continue l'expansion
                if (currNeighbors.size() >= minPoints) {
                    queue.addAll(currNeighbors);
                }
            }
            // Ajout du point au cluster s'il n'y est pas déjà
            if (!cluster.getStrings().contains(data.get(curr))) {
                cluster.addString(data.get(curr));
            }
        }
    }
}