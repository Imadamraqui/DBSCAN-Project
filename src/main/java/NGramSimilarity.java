import java.util.*;

/**
 * Implémentation de la similarité basée sur les N-grammes
 */
public class NGramSimilarity implements SimilarityMeasure {
    private final int n;

    public NGramSimilarity(int n) {
        this.n = n;
    }

    @Override
    public int calculate(String s1, String s2) {
        if (s1 == null || s2 == null) return Integer.MAX_VALUE;
        
        Set<String> ngrams1 = generateNGrams(s1);
        Set<String> ngrams2 = generateNGrams(s2);
        
        // Calcul de l'intersection
        Set<String> intersection = new HashSet<>(ngrams1);
        intersection.retainAll(ngrams2);
        
        // Calcul de l'union
        Set<String> union = new HashSet<>(ngrams1);
        union.addAll(ngrams2);
        
        // Coefficient de Jaccard converti en distance
        double similarity = (double) intersection.size() / union.size();
        return (int)((1.0 - similarity) * 100); // Conversion en entier pour la distance
    }

    /**
     * Génère les N-grammes d'une chaîne
     * @param s La chaîne à analyser
     * @return Ensemble des N-grammes
     */
    private Set<String> generateNGrams(String s) {
        Set<String> ngrams = new HashSet<>();
        for (int i = 0; i <= s.length() - n; i++) {
            ngrams.add(s.substring(i, i + n));
        }
        return ngrams;
    }
} 