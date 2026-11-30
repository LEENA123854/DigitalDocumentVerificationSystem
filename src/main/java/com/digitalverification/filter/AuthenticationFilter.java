
package com.digitalverification.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;


public class AuthenticationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String path = req.getRequestURI();
        String contextPath = req.getContextPath();
        System.out.println("REQUEST PATH: " + path);
        System.out.println("CONTEXT PATH: " + contextPath);

        // Public pages that do not require login
        if (path.equals(contextPath + "/")
                || path.equals(contextPath + "/index.jsp")
                || path.equals(contextPath + "/login")
                || path.equals(contextPath + "/login.jsp")
                || path.equals(contextPath + "/css/style.css")
                || path.equals(contextPath + "/verify")
                || path.equals(contextPath + "/qr-image")
                || path.equals(contextPath + "/verify.jsp")) {

            System.out.println("PUBLIC PAGE ALLOWED");

            chain.doFilter(request, response);
            return;
        }

        // Check whether user is logged in
        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {

            res.sendRedirect(contextPath + "/login");
            return;
        }

        // User is logged in, allow request
        chain.doFilter(request, response);
    }
}
