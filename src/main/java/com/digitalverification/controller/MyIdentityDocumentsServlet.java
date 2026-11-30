
package com.digitalverification.controller;

import com.digitalverification.dao.IdentityDocumentDAO;
import com.digitalverification.model.IdentityDocument;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/my-identity-documents")
public class MyIdentityDocumentsServlet extends HttpServlet {

    private final IdentityDocumentDAO identityDocumentDAO =
            new IdentityDocumentDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            int userId = Integer.parseInt(
                    session.getAttribute("userId").toString()
            );

            List<IdentityDocument> documents =
                    identityDocumentDAO.getIdentityDocumentsByUserId(userId);

            request.setAttribute("identityDocuments", documents);

            request.getRequestDispatcher("/my-identity-documents.jsp")
                    .forward(request, response);

        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/login");

        } catch (SQLException e) {
            log("Unable to load identity document history.", e);
            throw new ServletException(
                    "Unable to load identity document history.", e
            );
        }
    }
}
