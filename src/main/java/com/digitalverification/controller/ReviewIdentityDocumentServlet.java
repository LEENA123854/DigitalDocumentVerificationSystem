
package com.digitalverification.controller;

import com.digitalverification.dao.IdentityDocumentDAO;
import com.digitalverification.model.IdentityDocument;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/identity-documents")
public class ReviewIdentityDocumentServlet extends HttpServlet {

    private final IdentityDocumentDAO identityDocumentDAO =
            new IdentityDocumentDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (!isLoggedIn(session)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (!isAdmin(session)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Only administrators can review identity documents."
            );
            return;
        }

        try {
            List<IdentityDocument> pendingDocuments =
                    identityDocumentDAO.getPendingIdentityDocuments();

            request.setAttribute("pendingDocuments", pendingDocuments);

            String success = (String) session.getAttribute("reviewSuccess");
            String error = (String) session.getAttribute("reviewError");

            if (success != null) {
                request.setAttribute("reviewSuccess", success);
                session.removeAttribute("reviewSuccess");
            }

            if (error != null) {
                request.setAttribute("reviewError", error);
                session.removeAttribute("reviewError");
            }

            request.getRequestDispatcher("/review-identity.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
            log("Could not load pending identity documents.", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to load identity documents."
            );
        } catch (jakarta.servlet.ServletException e) {
            log("Could not forward to identity review page.", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to display identity review page."
            );
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (!isLoggedIn(session)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (!isAdmin(session)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Only administrators can review identity documents."
            );
            return;
        }

        try {
            long documentId = Long.parseLong(
                    request.getParameter("identityDocumentId")
            );

            String decision = request.getParameter("decision");

            if (documentId <= 0
                    || (!"VERIFIED".equals(decision)
                    && !"REJECTED".equals(decision))) {
                throw new IllegalArgumentException(
                        "Invalid document ID or decision."
                );
            }

            int reviewerId = Integer.parseInt(
                    session.getAttribute("userId").toString()
            );

            boolean reviewed =
                    identityDocumentDAO.reviewIdentityDocument(
                            documentId,
                            reviewerId,
                            decision
                    );

            if (reviewed) {
                session.setAttribute(
                        "reviewSuccess",
                        "Identity document "
                                + decision.toLowerCase()
                                + " successfully."
                );
            } else {
                session.setAttribute(
                        "reviewError",
                        "Document is not pending review or could not be found."
                );
            }

            response.sendRedirect(
                    request.getContextPath() + "/admin/identity-documents"
            );

        } catch (IllegalArgumentException e) {
            session.setAttribute(
                    "reviewError",
                    "Invalid document ID or review decision."
            );

            response.sendRedirect(
                    request.getContextPath() + "/admin/identity-documents"
            );

        } catch (SQLException e) {
            log("Identity document review failed.", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to review identity document."
            );
        }
    }

    private boolean isLoggedIn(HttpSession session) {
        if (session == null || session.getAttribute("userId") == null) {
            return false;
        }

        try {
            return Integer.parseInt(
                    session.getAttribute("userId").toString()
            ) > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isAdmin(HttpSession session) {
        return session != null
                && "ADMIN".equals(session.getAttribute("userRole"));
    }
}
