package com.nisacasa.parksmart.servlet;

import com.nisacasa.parksmart.model.Vehiculo;
import com.nisacasa.parksmart.service.ParqueaderoService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/** RF5 — Consultar vehículos activos (listarAdelante: cabeza → cola) */
@WebServlet("/operador/consulta")
public class ConsultaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ParqueaderoService service = (ParqueaderoService)
                getServletContext().getAttribute(ParqueaderoService.CTX_KEY);

        List<Vehiculo> activos = service.listarActivos();

        // Filtro opcional por tipo
        String filtroTipo = req.getParameter("tipo");
        if (filtroTipo != null && !filtroTipo.trim().isEmpty() && !"TODOS".equals(filtroTipo)) {
            try {
                Vehiculo.Tipo tipo = Vehiculo.Tipo.valueOf(filtroTipo.toUpperCase());
                activos = activos.stream()
                        .filter(v -> v.getTipo() == tipo)
                        .collect(Collectors.toList());
            } catch (IllegalArgumentException ignored) {}
        }

        req.setAttribute("vehiculos", activos);
        req.setAttribute("filtroTipo", filtroTipo);
        req.setAttribute("totalActivos", service.getVehiculosActivos());
        req.setAttribute("capacidad", service.getCapacidadMaxima());
        req.getRequestDispatcher("/operador/consulta.jsp").forward(req, resp);
    }
}
