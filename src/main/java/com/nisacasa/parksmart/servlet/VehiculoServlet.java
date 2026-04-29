package com.nisacasa.parksmart.servlet;

import com.nisacasa.parksmart.model.Vehiculo;
import com.nisacasa.parksmart.service.ParqueaderoService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/** RF1 — Ingreso normal (insertarAlFinal) | RF2 — Ingreso prioritario (insertarAlInicio) */
@WebServlet("/operador/vehiculo")
public class VehiculoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String action = req.getParameter("action");
        if ("prioritario".equals(action)) {
            req.getRequestDispatcher("/operador/ingreso-prioritario.jsp").forward(req, resp);
        } else {
            req.getRequestDispatcher("/operador/ingreso.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        ParqueaderoService service = (ParqueaderoService)
                getServletContext().getAttribute(ParqueaderoService.CTX_KEY);

        String placa    = req.getParameter("placa");
        String tipoStr  = req.getParameter("tipo");
        String propietario = req.getParameter("propietario");
        String espacio  = req.getParameter("espacio");

        // Validación básica
        if (placa == null || placa.trim().isEmpty() || tipoStr == null) {
            req.setAttribute("error", "Placa y tipo de vehículo son obligatorios.");
            String jsp = "prioritario".equals(action)
                    ? "/operador/ingreso-prioritario.jsp"
                    : "/operador/ingreso.jsp";
            req.getRequestDispatcher(jsp).forward(req, resp);
            return;
        }

        Vehiculo.Tipo tipo;
        try {
            tipo = Vehiculo.Tipo.valueOf(tipoStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", "Tipo de vehículo inválido.");
            req.getRequestDispatcher("/operador/ingreso.jsp").forward(req, resp);
            return;
        }

        try {
            Vehiculo v;
            if ("prioritario".equals(action)) {
                String motivo = req.getParameter("motivo");
                v = service.registrarIngresoPrioritario(placa, tipo, propietario, espacio, motivo);
                req.setAttribute("mensaje", "Vehículo prioritario registrado al inicio. Turno #" + v.getNumeroTurno());
                req.setAttribute("vehiculo", v);
                req.getRequestDispatcher("/operador/ingreso-prioritario.jsp").forward(req, resp);
            } else {
                v = service.registrarIngresoNormal(placa, tipo, propietario, espacio);
                req.setAttribute("mensaje", "Vehículo registrado. Turno #" + v.getNumeroTurno());
                req.setAttribute("vehiculo", v);
                req.getRequestDispatcher("/operador/ingreso.jsp").forward(req, resp);
            }
        } catch (Exception e) {
            req.setAttribute("error", e.getMessage());
            String jsp = "prioritario".equals(action)
                    ? "/operador/ingreso-prioritario.jsp"
                    : "/operador/ingreso.jsp";
            req.getRequestDispatcher(jsp).forward(req, resp);
        }
    }
}
