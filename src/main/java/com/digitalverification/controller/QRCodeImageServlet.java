
package com.digitalverification.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@WebServlet("/qr-image")
public class QRCodeImageServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String docId = request.getParameter("docId");

        // Accept only document IDs in the expected format.
        if (docId == null || !docId.matches("DOC-[A-Za-z0-9_-]{1,50}")) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid document ID."
            );
            return;
        }

        // QR codes are stored in Tomcat's working directory.
        Path qrDirectory = Paths.get("uploads", "qr")
                .toAbsolutePath()
                .normalize();

        Path qrFile = qrDirectory.resolve(docId + ".png").normalize();

        // Prevent access outside the QR directory.
        if (!qrDirectory.equals(qrFile.getParent())
                || !Files.isRegularFile(qrFile)
                || !Files.isReadable(qrFile)) {
            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "QR code not found."
            );
            return;
        }

        response.setContentType("image/png");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Cache-Control", "no-cache");

        response.setContentLengthLong(Files.size(qrFile));

        try (OutputStream output = response.getOutputStream()) {
            Files.copy(qrFile, output);
        }
    }
}
