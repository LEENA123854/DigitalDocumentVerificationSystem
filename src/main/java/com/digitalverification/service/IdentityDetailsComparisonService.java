
package com.digitalverification.service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class IdentityDetailsComparisonService {

    public ComparisonResult compareDetails(
            String ocrText,
            String enteredName,
            String enteredDob) {

        String extractedName = extractField(ocrText, "Name");
        String extractedDob = extractField(ocrText, "Date of Birth");

        boolean nameMatches =
                normalizeName(extractedName)
                        .equals(normalizeName(enteredName));

        boolean dobMatches =
                normalizeDate(extractedDob)
                        .equals(normalizeDate(enteredDob));

        return new ComparisonResult(
                extractedName,
                extractedDob,
                nameMatches,
                dobMatches
        );
    }

    private String extractField(String text, String fieldName) {

        if (text == null) {
            return "";
        }

        Pattern pattern = Pattern.compile(
                "(?im)^\\s*" + Pattern.quote(fieldName)
                        + "\\s*:\\s*(.*?)\\s*$"
        );

        Matcher matcher = pattern.matcher(text);

        if (matcher.find()) {
            return matcher.group(1).trim();
        }

        return "";
    }

    private String normalizeName(String name) {

        if (name == null) {
            return "";
        }

        return name.trim()
                .replaceAll("\\s+", " ")
                .toLowerCase();
    }

    private String normalizeDate(String date) {

        if (date == null) {
            return "";
        }

        return date.trim().replace('-', '/').replace('.', '/');
    }

    public static class ComparisonResult {

        private final String extractedName;
        private final String extractedDob;
        private final boolean nameMatches;
        private final boolean dobMatches;

        public ComparisonResult(
                String extractedName,
                String extractedDob,
                boolean nameMatches,
                boolean dobMatches) {

            this.extractedName = extractedName;
            this.extractedDob = extractedDob;
            this.nameMatches = nameMatches;
            this.dobMatches = dobMatches;
        }

        public String getExtractedName() {
            return extractedName;
        }

        public String getExtractedDob() {
            return extractedDob;
        }

        public boolean isNameMatches() {
            return nameMatches;
        }

        public boolean isDobMatches() {
            return dobMatches;
        }

        public boolean isAllMatched() {
            return nameMatches && dobMatches;
        }
    }
}
