<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>ParkSmart — Configurar Tarifas</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/parksmart.css" rel="stylesheet">
</head>
<body>
<%@ include file="/WEB-INF/includes/navbar.jsp" %>
<div class="container py-4" style="max-width:700px">
    <h2 class="mb-1"><i class="bi bi-currency-dollar me-2 text-danger"></i>Configurar Tarifas</h2>
    <p class="text-secondary mb-4">RF8 — Tarifas en pesos por hora. Cambios se guardan en archivo.</p>

    <c:if test="${not empty error}">
        <div class="alert alert-danger"><i class="bi bi-exclamation-triangle-fill me-1"></i>${error}</div>
    </c:if>
    <c:if test="${not empty exito}">
        <div class="alert alert-success"><i class="bi bi-check-circle-fill me-1"></i>${exito}</div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/admin/tarifas">
        <div class="card bg-secondary bg-opacity-10 border-secondary mb-4">
            <div class="card-header"><h5 class="mb-0">Tarifas por Hora</h5></div>
            <div class="card-body">
                <div class="row g-3">
                    <div class="col-md-4">
                        <label class="form-label"><i class="bi bi-car-front text-primary me-1"></i>Carro ($/hr)</label>
                        <input type="number" name="tarifa_carro" class="form-control"
                               value="${tarifas['tarifa.carro']}" min="0" required>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label"><i class="bi bi-bicycle text-success me-1"></i>Moto ($/hr)</label>
                        <input type="number" name="tarifa_moto" class="form-control"
                               value="${tarifas['tarifa.moto']}" min="0" required>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label"><i class="bi bi-truck text-warning me-1"></i>Camioneta ($/hr)</label>
                        <input type="number" name="tarifa_camioneta" class="form-control"
                               value="${tarifas['tarifa.camioneta']}" min="0" required>
                    </div>
                </div>
            </div>
        </div>

        <div class="card bg-secondary bg-opacity-10 border-secondary mb-4">
            <div class="card-header"><h5 class="mb-0">Tarifas Mínimas</h5></div>
            <div class="card-body">
                <div class="row g-3">
                    <div class="col-md-4">
                        <label class="form-label">Mínimo Carro ($)</label>
                        <input type="number" name="min_carro" class="form-control"
                               value="${tarifas['tarifa.minimo.carro']}" min="0" required>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label">Mínimo Moto ($)</label>
                        <input type="number" name="min_moto" class="form-control"
                               value="${tarifas['tarifa.minimo.moto']}" min="0" required>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label">Mínimo Camioneta ($)</label>
                        <input type="number" name="min_camioneta" class="form-control"
                               value="${tarifas['tarifa.minimo.camioneta']}" min="0" required>
                    </div>
                </div>
            </div>
        </div>

        <div class="card bg-secondary bg-opacity-10 border-secondary mb-4">
            <div class="card-header"><h5 class="mb-0">Capacidad del Parqueadero</h5></div>
            <div class="card-body">
                <div class="col-md-4">
                    <label class="form-label">Número máximo de espacios</label>
                    <input type="number" name="capacidad" class="form-control"
                           value="${capacidad}" min="1" max="1000" required>
                </div>
            </div>
        </div>

        <button type="submit" class="btn btn-danger">
            <i class="bi bi-save me-1"></i>Guardar Tarifas
        </button>
        <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-outline-secondary ms-2">
            Cancelar
        </a>
    </form>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
