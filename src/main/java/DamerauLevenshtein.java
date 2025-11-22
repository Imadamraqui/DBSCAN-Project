/**
 * Algorithme de Damerau-Levenshtein pour calculer la distance entre deux chaînes
 */
public class DamerauLevenshtein implements SimilarityMeasure {
    @Override
    public int calculate(String s1, String s2) {
        int len1 = s1.length();
        int len2 = s2.length();
        // Matrice de distances
        int[][] dp = new int[len1 + 1][len2 + 1];

        // Initialisation
        for (int i = 0; i <= len1; i++) dp[i][0] = i;
        for (int j = 0; j <= len2; j++) dp[0][j] = j;

        // Calcul des distances
        for (int i = 1; i <= len1; i++) {
            for (int j = 1; j <= len2; j++) {
                int cost = s1.charAt(i - 1) == s2.charAt(j - 1) ? 0 : 1;
                dp[i][j] = Math.min(Math.min(
                        dp[i - 1][j] + 1,    // suppression
                        dp[i][j - 1] + 1),   // insertion
                        dp[i - 1][j - 1] + cost);  // substitution

                // Transposition
                if (i > 1 && j > 1 && s1.charAt(i - 1) == s2.charAt(j - 2) && s1.charAt(i - 2) == s2.charAt(j - 1)) {
                    dp[i][j] = Math.min(dp[i][j], dp[i - 2][j - 2] + cost);
                }
            }
        }
        return dp[len1][len2];
    }
}