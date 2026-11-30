
package com.digitalverification;

public class OCRServiceTest {

    public static void main(String[] args) {

        String imagePath = System.getProperty("user.home")
                + "\\Downloads\\ocr-test.png";

        OCRService ocrService = new OCRService();

        try {
            String result = ocrService.extractText(imagePath);

            System.out.println("===== OCR SERVICE RESULT =====");
            System.out.println(result);
            System.out.println("==============================");

        } catch (Exception e) {
            System.out.println("OCR Service Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
