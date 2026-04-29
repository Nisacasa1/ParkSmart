package com.nisacasa.parksmart.servlet;

import com.nisacasa.parksmart.model.Usuario;
import com.nisacasa.parksmart.service.ParqueaderoService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/** Registro público — crea cuentas de OPERADOR sin necesitar sesión activa. */
@WebServlet("/registro")
public class RegistroServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/registro.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String username  = req.getParameter("username");
        String nombre    = req.getParameter("nombre");
        String password  = req.getParameter("password");
        String password2 = req.getParameter("password2");

        // Validaciones
        if (username == null || username.trim().length() < 3) {
            req.setAttribute("error", "El usuario debe tener al menos 3 caracteres.");
            req.getRequestDispatcher("/registro.jsp").forward(req, resp);
            return;
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            req.setAttribute("error", "El nombre completo es obligatorio.");
            req.getRequestDispatcher("/registro.jsp").forward(req, resp);
            return;
        }
        if (password == null || password.length() < 4) {
            req.setAttribute("error", "La contraseña debe tener al menos 4 caracteres.");
            req.getRequestDispatcher("/registro.jsp").forward(req, resp);
            return;
        }
        if (!password.equals(password2)) {
            req.setAttribute("error", "Las contraseñas no coinciden.");
            req.getRequestDispatcher("/registro.jsp").forward(req, resp);
            return;
        }

        ParqueaderoService service = (ParqueaderoService)
                getServletContext().getAttribute(ParqueaderoService.CTX_KEY);

        // El registro público siempre crea rol OPERADOR
        boolean creado = service.crearUsuario(username.trim(), password, Usuario.Rol.OPERADOR, nombre.trim());

        if (!creado) {
            req.setAttribute("error", "El nombre de usuario '" + username.trim() + "' ya existe. Elige otro.");
            req.getRequestDispatcher("/registro.jsp").forward(req, resp);
            return;
        }

        // Auto-login tras registrarse
        Usuario nuevoUsuario = service.autenticar(username.trim(), password);
        if (nuevoUsuario != null) {
            HttpSession session = req.getSession(true);
            session.setMaxInactiveInterval(-1);
            session.setAttribute("usuario", nuevoUsuario);
            resp.sendRedirect(req.getContextPath() + "/operador/dashboard");
        } else {
            resp.sendRedirect(req.getContextPath() + "/login?registrado=1");
        }
    }
}
