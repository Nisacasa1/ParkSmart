package com.nisacasa.parksmart.servlet;

import com.nisacasa.parksmart.model.Usuario;
import com.nisacasa.parksmart.service.ParqueaderoService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/** RF10 — Gestión de sesión: Login */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Si ya tiene sesión, redirigir al panel correspondiente
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("usuario") != null) {
            Usuario u = (Usuario) session.getAttribute("usuario");
            resp.sendRedirect(req.getContextPath() +
                    (u.isAdmin() ? "/admin/dashboard" : "/operador/dashboard"));
            return;
        }
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        ParqueaderoService service = (ParqueaderoService)
                getServletContext().getAttribute(ParqueaderoService.CTX_KEY);

        Usuario usuario = service.autenticar(username, password);

        if (usuario == null) {
            req.setAttribute("error", "Usuario o contraseña incorrectos.");
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
            return;
        }

        // Sesión global: sin expiración automática
        HttpSession session = req.getSession(true);
        session.setMaxInactiveInterval(-1);
        session.setAttribute("usuario", usuario);

        resp.sendRedirect(req.getContextPath() +
                (usuario.isAdmin() ? "/admin/dashboard" : "/operador/dashboard"));
    }
}
