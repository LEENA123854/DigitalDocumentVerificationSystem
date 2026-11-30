
package com.digitalverification;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

public class OCRService {

    private static final String TESSERACT_PATH =
            "C:\\Program Files\\Tesseract-OCR\\tesseract.exe";

    public String extractText(String imagePath) throws Exception {

        File imageFile = new File(imagePath);

        // Check whether image exists
        if (!imageFile.exists() || !imageFile.isFile()) {
            throw new Exception("Image file not found: " + imagePath);
        }

        // Run Tesseract OCR
        ProcessBuilder processBuilder = new ProcessBuilder(
                TESSERACT_PATH,
                imageFile.getAbsolutePath(),
                "stdout",
                "-l",
                "eng"
        );

        processBuilder.redirectErrorStream(true);

        Process process = processBuilder.start();

        StringBuilder extractedText = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        process.getInputStream(),
                        StandardCharsets.UTF_8
                ))) {

            String line;

            while ((line = reader.readLine()) != null) {
                extractedText.append(line).append("\n");
            }
        }

        // Stop OCR if it takes longer than 30 seconds
        boolean completed = process.waitFor(30, TimeUnit.SECONDS);

        if (!completed) {
            process.destroyForcibly();
            throw new Exception("OCR process timed out.");
        }

        int exitCode = process.exitValue();

        if (exitCode != 0) {
            throw new Exception(
                    "OCR failed. Exit code: " + exitCode
                            + "\n" + extractedText
            );
        }

        return extractedText.toString().trim();
    }
}
