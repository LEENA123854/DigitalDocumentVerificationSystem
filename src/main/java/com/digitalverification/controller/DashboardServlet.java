package com.digitalverification.controller;

import com.digitalverification.dao.AuditLogDAO;
import com.digitalverification.model.AuditLog;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String role = (String) session.getAttribute("userRole");

        if ("ADMIN".equals(role)) {
            List<AuditLog> auditLogs = auditLogDAO.getAllAuditLogs();
            request.setAttribute("auditLogs", auditLogs);
        }

        request.getRequestDispatcher("/dashboard.jsp")
                .forward(request, response);
    }
}