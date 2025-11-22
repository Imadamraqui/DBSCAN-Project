// ======= Main.java =======
import static spark.Spark.*;
import com.google.gson.Gson;

import java.util.*;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {

    // Composants principaux de l'application
    private static SpellingCorrector spellingCorrector;    // Correcteur orthographique
    private static DenseNeighborhoodSegmentation segmentation;  // Algorithme de segmentation
    private static SimilarityMeasure damerauLevenshtein;   // Mesure de similarité
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        // Configuration du serveur
        port(4568);
        logger.info("Démarrage de l'application Spark Java");
        staticFiles.externalLocation("web");

        // Redirection de la racine vers index.html
        get("/", (req, res) -> {
            res.redirect("/index.html");
            return null;
        });

        try {
            // Initialisation des composants
            spellingCorrector = new SpellingCorrector("mots200.txt");  // Chargement du dictionnaire
            damerauLevenshtein = new DamerauLevenshtein();  // Initialisation de la mesure de similarité
            segmentation = new DenseNeighborhoodSegmentation(1.0, 1, damerauLevenshtein);  // Configuration de la segmentation

            logger.info("Correcteurs et segmentateur initialisés.");
        } catch (Exception e) {
            logger.error("Erreur lors de l'initialisation : " + e.getMessage(), e);
            stop();
            return;
        }

        Gson gson = new Gson();

        // Route de test
        get("/hello", (req, res) -> "Hello Spark");

        // API de correction orthographique
        post("/api/correct", (req, res) -> {
            res.type("application/json");
            String text = req.body();
            if (text == null || text.trim().isEmpty()) return gson.toJson(Collections.emptyMap());
            Map<String, List<String>> corrections = spellingCorrector.correctSentence(text);
            return gson.toJson(corrections);
        });

        // API de segmentation de texte
        post("/api/segment", (req, res) -> {
            res.type("application/json");
            String dataString = req.body();
            if (dataString == null || dataString.trim().isEmpty()) return gson.toJson(Collections.emptyList());

            // Traitement des données d'entrée
            List<String> data = Arrays.stream(dataString.split("\n"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());

            // Application de l'algorithme de segmentation
            List<StringCluster> clusters = segmentation.segment(data);
            List<List<String>> jsonClusters = new ArrayList<>();
            for (StringCluster cluster : clusters) jsonClusters.add(cluster.getStrings());
            return gson.toJson(jsonClusters);
        });

        logger.info("Serveur Spark Java démarré sur le port 4568.");
    }
}