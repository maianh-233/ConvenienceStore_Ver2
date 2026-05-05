package com.conveniencestore.service.PrintDocumentService;

import java.text.Normalizer;
import java.util.regex.Pattern;

public final class TextNormalizer {

    private static final Pattern DIACRITICS =
            Pattern.compile("\\p{InCombiningDiacriticalMarks}+");

    private TextNormalizer() {}

    public static String toAscii(String input) {
        if (input == null || input.isBlank()) return "";

        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
        String noAccent = DIACRITICS.matcher(normalized).replaceAll("");

        // Special Vietnamese letters
        return noAccent
                .replace("Đ", "D")
                .replace("đ", "d");
    }
}