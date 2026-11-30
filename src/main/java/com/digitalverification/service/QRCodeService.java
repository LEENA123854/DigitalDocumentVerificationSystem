package com.digitalverification.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.client.j2se.MatrixToImageWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class QRCodeService {

    private static final int QR_WIDTH = 300;
    private static final int QR_HEIGHT = 300;

    private static final String QR_DIRECTORY = "uploads/qr";

    /*
     * Generates QR code for a document.
     *
     * Example URL:
     * http://localhost:8080/DigitalDocumentVerification/verify?docId=DOC-123456
     */
    public String generateQRCode(String docId) throws Exception {

        if (docId == null || docId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Document ID is required."
            );
        }

        String cleanDocId = docId.trim();

        String verificationUrl =
                "http://192.168.206.7:8080/DigitalDocumentVerification/verify?docId="
                        + cleanDocId;

        Path qrDirectory =
                Paths.get(QR_DIRECTORY)
                        .toAbsolutePath()
                        .normalize();

        Files.createDirectories(qrDirectory);

        Path qrFile =
                qrDirectory.resolve(cleanDocId + ".png")
                        .normalize();

        // Security check
        if (!qrFile.getParent().equals(qrDirectory)) {
            throw new IOException(
                    "Invalid QR code storage path."
            );
        }

        BitMatrix bitMatrix =
                new MultiFormatWriter().encode(
                        verificationUrl,
                        BarcodeFormat.QR_CODE,
                        QR_WIDTH,
                        QR_HEIGHT
                );

        MatrixToImageWriter.writeToPath(
                bitMatrix,
                "PNG",
                qrFile
        );

        return qrFile.toString();
    }
}