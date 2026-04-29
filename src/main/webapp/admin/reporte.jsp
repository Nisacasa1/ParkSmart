<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>ParkSmart — Generar Reporte</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/parksmart.css" rel="stylesheet">
</head>
<body>
<%@ include file="/WEB-INF/includes/navbar.jsp" %>
<div class="container py-4" style="max-width:600px">
    <h2 class="mb-1"><i class="bi bi-file-text me-2 text-secondary"></i>Generar Reporte</h2>
    <p class="text-secondary mb-4">RF9 — Exporta las operaciones del período a un archivo <code>.txt</code>.</p>

    <c:if test="${not empty error}">
        <div class="alert alert-danger"><i class="bi bi-exclamation-triangle-fill me-1"></i>${error}</div>
    </c:if>

    <div class="card bg-secondary bg-opacity-10 border-secondary">
        <div class="card-body">
            <form method="post" action="${pageContext.request.contextPath}/admin/reporte">
                <div class="mb-3">
                    <label class="form-label">Fecha de Inicio</label>
                    <input type="date" name="desde" class="form-control" required
                           value="<%= java.time.LocalDate.now().withDayOfMonth(1) %>">
                </div>
                <div class="mb-4">
                    <label class="form-label">Fecha de Fin</label>
                    <input type="date" name="hasta" class="form-control" required
                           value="<%= java.time.LocalDate.now() %>">
                </div>
                <button type="submit" class="btn btn-secondary">
                    <i class="bi bi-download me-1"></i>Descargar Reporte (.txt)
                </button>
                <a href="${pageContext.request.contextPath}/admin/dashboard"
                   class="btn btn-outline-secondary ms-2">Volver</a>
            </form>
        </div>
    </div>

    <div class="alert alert-info mt-4 small">
        <i class="bi bi-info-circle me-1"></i>
        El reporte incluye: total de vehículos, ingresos, distribución por tipo, y listado completo de transacciones.
        Busca el vehículo con mayor estadía también.
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
