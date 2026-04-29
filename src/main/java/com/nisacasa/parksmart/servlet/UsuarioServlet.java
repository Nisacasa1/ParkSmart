package com.nisacasa.parksmart.servlet;

import com.nisacasa.parksmart.model.Usuario;
import com.nisacasa.parksmart.service.ParqueaderoService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/** RF10+ — Gestión de usuarios (crear, listar, eliminar) — solo ADMIN */
@WebServlet("/admin/usuarios")
public class UsuarioServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ParqueaderoService service = (ParqueaderoService)
                getServletContext().getAttribute(ParqueaderoService.CTX_KEY);
        req.setAttribute("usuarios", service.listarUsuarios());
        req.getRequestDispatcher("/admin/usuarios.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String accion = req.getParameter("accion");
        ParqueaderoService service = (ParqueaderoService)
                getServletContext().getAttribute(ParqueaderoService.CTX_KEY);

        HttpSession session = req.getSession(false);
        Usuario usuarioActual = (session != null) ? (Usuario) session.getAttribute("usuario") : null;

        if ("crear".equals(accion)) {
            String username  = req.getParameter("username");
            String password  = req.getParameter("password");
            String password2 = req.getParameter("password2");
            String rolStr    = req.getParameter("rol");
            String nombre    = req.getParameter("nombre");

            // Validaciones
            if (username == null || username.trim().isEmpty()) {
                req.setAttribute("error", "El nombre de usuario es obligatorio.");
            } else if (password == null || password.length() < 4) {
                req.setAttribute("error", "La contraseña debe tener al menos 4 caracteres.");
            } else if (!password.equals(password2)) {
                req.setAttribute("error", "Las contraseñas no coinciden.");
            } else {
                Usuario.Rol rol;
                try {
                    rol = Usuario.Rol.valueOf(rolStr);
                } catch (Exception e) {
                    rol = Usuario.Rol.OPERADOR;
                }
                boolean creado = service.crearUsuario(username, password, rol, nombre);
                if (creado) {
                    req.setAttribute("exito", "Usuario '" + username + "' creado correctamente.");
                } else {
                    req.setAttribute("error", "El usuario '" + username + "' ya existe.");
                }
            }

        } else if ("eliminar".equals(accion)) {
            String username = req.getParameter("username");
            if (usuarioActual != null && usuarioActual.getUsername().equals(username)) {
                req.setAttribute("error", "No puedes eliminar tu propia cuenta.");
            } else {
                boolean eliminado = service.eliminarUsuario(username);
                service.persistir();
                if (eliminado) {
                    req.setAttribute("exito", "Usuario eliminado.");
                } else {
                    req.setAttribute("error", "No se encontró el usuario.");
                }
            }
        }

        req.setAttribute("usuarios", service.listarUsuarios());
        req.getRequestDispatcher("/admin/usuarios.jsp").forward(req, resp);
    }
}
