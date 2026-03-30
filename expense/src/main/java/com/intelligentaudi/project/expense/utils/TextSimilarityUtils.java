package com.intelligentaudi.project.expense.utils;

import java.util.HashMap;
import java.util.Map;

public class TextSimilarityUtils {

    private TextSimilarityUtils() {
    }

    public static double cosineSimilarity(String left, String right) {
        Map<String, Integer> leftVector = buildBigramVector(normalize(left));
        Map<String, Integer> rightVector = buildBigramVector(normalize(right));
        if (leftVector.isEmpty() || rightVector.isEmpty()) {
            return 0D;
        }

        double dot = 0D;
        for (Map.Entry<String, Integer> entry : leftVector.entrySet()) {
            dot += entry.getValue() * rightVector.getOrDefault(entry.getKey(), 0);
        }

        double leftNorm = 0D;
        for (Integer value : leftVector.values()) {
            leftNorm += value * value;
        }

        double rightNorm = 0D;
        for (Integer value : rightVector.values()) {
            rightNorm += value * value;
        }

        if (leftNorm == 0D || rightNorm == 0D) {
            return 0D;
        }
        return dot / (Math.sqrt(leftNorm) * Math.sqrt(rightNorm));
    }

    private static String normalize(String value) {
        return value == null ? "" : value.replaceAll("\\s+", "").trim().toLowerCase();
    }

    private static Map<String, Integer> buildBigramVector(String text) {
        Map<String, Integer> vector = new HashMap<>();
        if (text.isEmpty()) {
            return vector;
        }
        if (text.length() == 1) {
            vector.put(text, 1);
            return vector;
        }
        for (int i = 0; i < text.length() - 1; i++) {
            String token = text.substring(i, i + 2);
            vector.merge(token, 1, Integer::sum);
        }
        return vector;
    }
}
