import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Classe pour la correction orthographique basée sur l'algorithme de voisinage dense
 */
public class SpellingCorrector {
    private Set<String> dictionary;
    private DenseNeighborhoodSegmentation segmentation;
    private SimilarityMeasure similarityMeasure;

    /**
     * Constructeur qui charge le dictionnaire depuis un fichier
     * @param dictionaryPath Chemin vers le fichier dictionnaire
     */
    public SpellingCorrector(String dictionaryPath) {
        this.dictionary = new HashSet<>();
        // Utiliser Damerau-Levenshtein pour la similarité
        this.similarityMeasure = new DamerauLevenshtein();
        // Epsilon = 2.0 pour Damerau-Levenshtein (permet jusqu'à 2 erreurs d'édition)
        this.segmentation = new DenseNeighborhoodSegmentation(1.0, 1, similarityMeasure);
        loadDictionary(dictionaryPath);
    }

    /**
     * Charge le dictionnaire depuis le fichier
     * @param dictionaryPath Chemin du fichier dictionnaire
     */
    private void loadDictionary(String dictionaryPath) {
        try (BufferedReader reader = new BufferedReader(new FileReader(dictionaryPath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                final String word = line.trim().toLowerCase();
                if (!word.isEmpty()) {
                    dictionary.add(word);
                }
            }
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement du dictionnaire: " + e.getMessage());
        }
    }

    /**
     * Suggère des corrections pour un mot donné
     * @param word Mot à corriger
     * @return Liste des suggestions de correction
     */
    public List<String> suggestCorrections(String word) {
        final String normalizedWord = word.toLowerCase();
        // Si le mot est dans le dictionnaire, pas besoin de correction
        if (dictionary.contains(normalizedWord)) {
            return Collections.singletonList(normalizedWord);
        }

        // Créer une liste avec le mot à corriger et tous les mots du dictionnaire
        List<String> allWords = new ArrayList<>();
        allWords.add(normalizedWord);
        allWords.addAll(dictionary);

        // Utiliser l'algorithme de voisinage dense pour trouver les mots similaires
        List<StringCluster> clusters = segmentation.segment(allWords);

        // Trouver le cluster qui contient notre mot
        for (StringCluster cluster : clusters) {
            if (cluster.getStrings().contains(normalizedWord)) {
                // Filtrer les suggestions en fonction de la distance
                return cluster.getStrings().stream()
                        .filter(w -> !w.equals(normalizedWord))
                        // Le seuil de distance doit correspondre à l'epsilon utilisé dans la segmentation
                        .filter(w -> similarityMeasure.calculate(normalizedWord, w) <= 2.0)
                        .collect(Collectors.toList());
            }
        }

        return Collections.emptyList();
    }

    /**
     * Corrige une phrase entière
     * @param sentence Phrase à corriger
     * @return Map des mots corrigés avec leurs suggestions
     */
    public Map<String, List<String>> correctSentence(String sentence) {
        Map<String, List<String>> corrections = new HashMap<>();
        String[] words = sentence.toLowerCase().split("\\s+");

        for (String word : words) {
            final String cleanWord = word.replaceAll("[^a-zA-Zàâäéèêëîïôöùûüÿç]", "");
            if (!cleanWord.isEmpty()) {
                List<String> suggestions = suggestCorrections(cleanWord);
                if (!suggestions.isEmpty()) {
                    corrections.put(cleanWord, suggestions);
                }
            }
        }

        return corrections;
    }
} 