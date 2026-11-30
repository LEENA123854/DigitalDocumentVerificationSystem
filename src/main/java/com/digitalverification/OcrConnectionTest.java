
package com.digitalverification;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class OcrConnectionTest {

    public static void main(String[] args) {

        String tesseractPath =
                "C:\\Program Files\\Tesseract-OCR\\tesseract.exe";

        String imagePath =
                System.getProperty("user.home")
                        + "\\Downloads\\ocr-test.png";

        try {
            ProcessBuilder processBuilder = new ProcessBuilder(
                    tesseractPath,
                    imagePath,
                    "stdout",
                    "-l",
                    "eng"
            );

            processBuilder.redirectErrorStream(true);

            Process process = processBuilder.start();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            process.getInputStream(),
                            StandardCharsets.UTF_8
                    )
            );

            String line;

            System.out.println("OCR RESULT:");

            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }

            int exitCode = process.waitFor();

            System.out.println("Exit Code: " + exitCode);

        } catch (Exception e) {
            System.out.println("OCR Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
