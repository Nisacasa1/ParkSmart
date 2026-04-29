package com.nisacasa.parksmart.servlet;

import com.nisacasa.parksmart.service.ParqueaderoService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.Map;

/** RF8 — Configurar tarifas del parqueadero (solo ADMIN) */
@WebServlet("/admin/tarifas")
public class TarifaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ParqueaderoService service = (ParqueaderoService)
                getServletContext().getAttribute(ParqueaderoService.CTX_KEY);
        req.setAttribute("tarifas", service.getTarifas());
        req.setAttribute("capacidad", service.getCapacidadMaxima());
        req.getRequestDispatcher("/admin/tarifas.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        ParqueaderoService service = (ParqueaderoService)
                getServletContext().getAttribute(ParqueaderoService.CTX_KEY);

        try {
            double tCarro      = parseDouble(req.getParameter("tarifa_carro"), 3000);
            double tMoto       = parseDouble(req.getParameter("tarifa_moto"),  1500);
            double tCamioneta  = parseDouble(req.getParameter("tarifa_camioneta"), 4000);
            double minCarro    = parseDouble(req.getParameter("min_carro"),    1500);
            double minMoto     = parseDouble(req.getParameter("min_moto"),     1000);
            double minCamioneta= parseDouble(req.getParameter("min_camioneta"), 2000);
            int capacidad      = parseInt(req.getParameter("capacidad"), 50);

            service.actualizarTarifas(tCarro, tMoto, tCamioneta,
                    minCarro, minMoto, minCamioneta, capacidad);

            req.setAttribute("exito", "Tarifas actualizadas correctamente.");
        } catch (Exception e) {
            req.setAttribute("error", "Error al actualizar tarifas: " + e.getMessage());
        }

        req.setAttribute("tarifas", service.getTarifas());
        req.setAttribute("capacidad", service.getCapacidadMaxima());
        req.getRequestDispatcher("/admin/tarifas.jsp").forward(req, resp);
    }

    private double parseDouble(String s, double defecto) {
        try { return Double.parseDouble(s); } catch (Exception e) { return defecto; }
    }
    private int parseInt(String s, int defecto) {
        try { return Integer.parseInt(s); } catch (Exception e) { return defecto; }
    }
}
