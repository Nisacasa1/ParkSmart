package com.nisacasa.parksmart.servlet;

import com.nisacasa.parksmart.model.Vehiculo;
import com.nisacasa.parksmart.service.ParqueaderoService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

/** RF3 — Salida del primer vehículo (eliminarInicio) | RF4 — Salida del último (eliminarFinal) */
@WebServlet("/operador/salida")
public class SalidaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        ParqueaderoService service = (ParqueaderoService)
                getServletContext().getAttribute(ParqueaderoService.CTX_KEY);
        req.setAttribute("primero", service.getPrimero());
        req.setAttribute("ultimo",  service.getUltimo());
        req.setAttribute("hayVehiculos", !service.listarActivos().isEmpty());
        req.getRequestDispatcher("/operador/salida.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String accion      = req.getParameter("accion");
        String metodoPago  = req.getParameter("metodoPago");
        if (metodoPago == null || metodoPago.trim().isEmpty()) metodoPago = "EFECTIVO";

        ParqueaderoService service = (ParqueaderoService)
                getServletContext().getAttribute(ParqueaderoService.CTX_KEY);

        Vehiculo vehiculoSalida = null;
        String errorMsg = null;

        try {
            if ("primero".equals(accion)) {
                vehiculoSalida = service.registrarSalidaPrimero(metodoPago);
            } else if ("ultimo".equals(accion)) {
                vehiculoSalida = service.registrarSalidaUltimo(metodoPago);
            }
            if (vehiculoSalida == null) {
                errorMsg = "No hay vehículos en el parqueadero.";
            }
        } catch (Exception e) {
            errorMsg = e.getMessage();
        }

        if (errorMsg != null) {
            req.setAttribute("error", errorMsg);
        } else {
            req.setAttribute("comprobante", vehiculoSalida);
        }
        req.setAttribute("primero", service.getPrimero());
        req.setAttribute("ultimo",  service.getUltimo());
        req.setAttribute("hayVehiculos", !service.listarActivos().isEmpty());
        req.getRequestDispatcher("/operador/salida.jsp").forward(req, resp);
    }
}
