package com.nisacasa.parksmart.servlet;

import com.nisacasa.parksmart.service.ParqueaderoService;
import com.nisacasa.parksmart.util.ArchivoUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** RF9 — Generar reporte de operaciones (exportado como archivo .txt) */
@WebServlet("/admin/reporte")
public class ReporteServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/admin/reporte.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String desdeStr = req.getParameter("desde");
        String hastaStr = req.getParameter("hasta");

        LocalDate desde, hasta;
        try {
            desde = LocalDate.parse(desdeStr);
            hasta = LocalDate.parse(hastaStr);
        } catch (DateTimeParseException | NullPointerException e) {
            req.setAttribute("error", "Fechas inválidas. Usa formato YYYY-MM-DD.");
            req.getRequestDispatcher("/admin/reporte.jsp").forward(req, resp);
            return;
        }

        if (desde.isAfter(hasta)) {
            req.setAttribute("error", "La fecha de inicio no puede ser posterior a la fecha de fin.");
            req.getRequestDispatcher("/admin/reporte.jsp").forward(req, resp);
            return;
        }

        ParqueaderoService service = (ParqueaderoService)
                getServletContext().getAttribute(ParqueaderoService.CTX_KEY);

        String contenido = ArchivoUtil.generarTextoReporte(service.getHistorial(), desde, hasta);

        String nombreArchivo = "reporte_" + desdeStr + "_" + hastaStr + ".txt";
        resp.setContentType("text/plain; charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + nombreArchivo + "\"");

        try (PrintWriter pw = resp.getWriter()) {
            pw.write(contenido);
        }
    }
}
