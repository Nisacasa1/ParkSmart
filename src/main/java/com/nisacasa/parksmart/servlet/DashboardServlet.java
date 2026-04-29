package com.nisacasa.parksmart.servlet;

import com.nisacasa.parksmart.model.Usuario;
import com.nisacasa.parksmart.service.ParqueaderoService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/** Servlet del dashboard — redirige al panel correcto según rol */
@WebServlet({"/operador/dashboard", "/admin/dashboard"})
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ParqueaderoService service = (ParqueaderoService)
                getServletContext().getAttribute(ParqueaderoService.CTX_KEY);

        req.setAttribute("totalActivos",  service.getVehiculosActivos());
        req.setAttribute("capacidad",     service.getCapacidadMaxima());
        req.setAttribute("totalHistorial",service.getHistorial().size());
        req.setAttribute("hayEspacio",    service.hayEspacio());

        String uri = req.getRequestURI();
        if (uri.contains("/admin/")) {
            req.getRequestDispatcher("/admin/dashboard.jsp").forward(req, resp);
        } else {
            req.getRequestDispatcher("/operador/dashboard.jsp").forward(req, resp);
        }
    }
}
