package com.digitalverification.controller;

import com.digitalverification.model.Document;
import com.digitalverification.service.DocumentService;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Date;

@WebServlet("/test")
public class TestServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        response.setContentType("text/plain;charset=UTF-8");

        try {
            Document document = new Document();
            document.setDocTypeId(1);
            document.setHolderName("Active QR Verification Test");
            document.setHolderId(null);
            document.setIssueDate(Date.valueOf("2026-01-01"));

            byte[] fileBytes =
                    "Active QR Verification Original File"
                            .getBytes(StandardCharsets.UTF_8);

            DocumentService documentService =
                    new DocumentService();

            boolean success =
                    documentService.registerDocumentFromFile(
                            document,
                            2,
                            new ByteArrayInputStream(fileBytes)
                    );

            response.getWriter().println(
                    "Step 9.2 - Active QR Verification Setup"
            );
            response.getWriter().println(
                    "---------------------------------------"
            );
            response.getWriter().println(
                    "Registration: " + (success ? "SUCCESS" : "FAILED")
            );
            response.getWriter().println(
                    "Document ID: " + document.getDocId()
            );
            response.getWriter().println(
                    "Status: " + document.getStatus()
            );
            response.getWriter().println(
                    "QR Path: " + document.getQrCodePath()
            );

        } catch (Exception e) {
            response.getWriter().println("TEST FAILED");
            response.getWriter().println("Error: " + e.getMessage());
            e.printStackTrace(response.getWriter());
        }
    }
}