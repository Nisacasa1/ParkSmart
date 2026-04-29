package com.nisacasa.parksmart.filter;

import com.nisacasa.parksmart.model.Usuario;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Filtro de autenticación y autorización.
 * - Rutas /operador/*: requieren sesión activa con cualquier rol.
 * - Rutas /admin/*: requieren sesión activa con rol ADMIN.
 * Si no cumple, redirige al login.
 */
@WebFilter(urlPatterns = {"/operador/*", "/admin/*"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  req  = (HttpServletRequest)  request;
        HttpServletResponse resp = (HttpServletResponse) response;
        HttpSession session = req.getSession(false);

        Usuario usuario = (session != null) ? (Usuario) session.getAttribute("usuario") : null;

        // Sin sesión → login
        if (usuario == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // Ruta de admin sin rol ADMIN → panel operador
        String uri = req.getRequestURI();
        String ctxPath = req.getContextPath();
        if (uri.startsWith(ctxPath + "/admin/") && !usuario.isAdmin()) {
            resp.sendRedirect(ctxPath + "/operador/dashboard");
            return;
        }

        chain.doFilter(request, response);
    }

    @Override public void init(FilterConfig fc) {}
    @Override public void destroy() {}
}
