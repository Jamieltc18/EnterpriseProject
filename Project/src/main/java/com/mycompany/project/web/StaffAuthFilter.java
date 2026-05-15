package com.mycompany.project.web;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Restricts JSF pages to logged-in HR staff (login page is public).
 */
@WebFilter(filterName = "StaffAuthFilter", urlPatterns = {"*.xhtml"})
public class StaffAuthFilter implements Filter {

    public static final String SESSION_FLAG = "staffLoggedIn";

    @Override
    public void init(FilterConfig filterConfig) {
        // no-op
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        String uri = req.getRequestURI();
        String context = req.getContextPath();
        String path = uri.substring(context.length());

        if (path.startsWith("/javax.faces.resource")) {
            chain.doFilter(request, response);
            return;
        }
        if ("/login.xhtml".equals(path)) {
            chain.doFilter(request, response);
            return;
        }

        boolean loggedIn = req.getSession(false) != null
                && Boolean.TRUE.equals(req.getSession().getAttribute(SESSION_FLAG));
        if (loggedIn) {
            chain.doFilter(request, response);
        } else {
            ((HttpServletResponse) response).sendRedirect(context + "/login.xhtml");
        }
    }

    @Override
    public void destroy() {
        // no-op
    }
}
