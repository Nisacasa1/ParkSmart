package com.nisacasa.parksmart.servlet;

import com.nisacasa.parksmart.model.Vehiculo;
import com.nisacasa.parksmart.service.ParqueaderoService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/** RF7 — Buscar vehículo por placa */
@WebServlet("/operador/buscar")
public class BuscarServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/operador/buscar.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String placa = req.getParameter("placa");

        if (placa == null || placa.trim().isEmpty()) {
            req.setAttribute("error", "Ingresa una placa para buscar.");
            req.getRequestDispatcher("/operador/buscar.jsp").forward(req, resp);
            return;
        }

        ParqueaderoService service = (ParqueaderoService)
                getServletContext().getAttribute(ParqueaderoService.CTX_KEY);

        Vehiculo resultado = service.buscarPorPlaca(placa);

        req.setAttribute("placa", placa.toUpperCase().trim());
        if (resultado != null) {
            req.setAttribute("vehiculo", resultado);
            req.setAttribute("valorAcumulado", service.calcularCobro(resultado));
        } else {
            req.setAttribute("noEncontrado", true);
        }
        req.getRequestDispatcher("/operador/buscar.jsp").forward(req, resp);
    }
}
