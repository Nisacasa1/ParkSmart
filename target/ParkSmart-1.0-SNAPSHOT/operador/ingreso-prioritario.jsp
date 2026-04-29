<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>ParkSmart — Ingreso Prioritario</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/parksmart.css" rel="stylesheet">
</head>
<body>
<%@ include file="/WEB-INF/includes/navbar.jsp" %>
<div class="container py-4" style="max-width:600px">
    <h2 class="mb-1"><i class="bi bi-exclamation-circle me-2 text-danger"></i>Ingreso Prioritario</h2>
    <p class="text-secondary mb-4">Inserta el vehículo <strong>al inicio</strong> de la lista — RF2
        <span class="badge bg-danger ms-1">Emergencia / VIP</span>
    </p>

    <c:if test="${not empty error}">
        <div class="alert alert-danger"><i class="bi bi-exclamation-triangle-fill me-1"></i>${error}</div>
    </c:if>
    <c:if test="${not empty mensaje}">
        <div class="alert alert-success">
            <i class="bi bi-check-circle-fill me-1"></i>${mensaje}
            <c:if test="${not empty vehiculo}">
                <div class="mt-2 small">
                    <strong>Placa:</strong> ${vehiculo.placa} &nbsp;|&nbsp;
                    <strong>Motivo:</strong> ${vehiculo.motivoPrioridad}
                </div>
            </c:if>
        </div>
    </c:if>

    <div class="card border-danger bg-danger bg-opacity-10">
        <div class="card-body">
            <form method="post" action="${pageContext.request.contextPath}/operador/vehiculo">
                <input type="hidden" name="action" value="prioritario">
                <div class="mb-3">
                    <label class="form-label">Placa <span class="text-danger">*</span></label>
                    <input type="text" name="placa" class="form-control text-uppercase"
                           placeholder="Ej: AMBULANCIA-01" maxlength="15" required>
                </div>
                <div class="mb-3">
                    <label class="form-label">Tipo de Vehículo <span class="text-danger">*</span></label>
                    <select name="tipo" class="form-select" required>
                        <option value="">-- Seleccionar --</option>
                        <option value="CARRO">Carro</option>
                        <option value="MOTO">Moto</option>
                        <option value="CAMIONETA">Camioneta</option>
                    </select>
                </div>
                <div class="mb-3">
                    <label class="form-label">Motivo de Prioridad <span class="text-danger">*</span></label>
                    <select name="motivo" class="form-select" required>
                        <option value="">-- Seleccionar --</option>
                        <option value="Emergencia médica">Emergencia médica</option>
                        <option value="Ambulancia">Ambulancia</option>
                        <option value="VIP">VIP</option>
                        <option value="Autoridad">Autoridad</option>
                        <option value="Discapacidad">Discapacidad</option>
                        <option value="Otro">Otro</option>
                    </select>
                </div>
                <div class="mb-3">
                    <label class="form-label">Propietario / Institución</label>
                    <input type="text" name="propietario" class="form-control" placeholder="Nombre (opcional)">
                </div>
                <div class="mb-4">
                    <label class="form-label">Espacio Asignado</label>
                    <input type="text" name="espacio" class="form-control" placeholder="Ej: PRIORITARIO-1">
                </div>
                <div class="d-flex gap-2">
                    <button type="submit" class="btn btn-danger">
                        <i class="bi bi-lightning-fill me-1"></i>Registrar Prioritario
                    </button>
                    <a href="${pageContext.request.contextPath}/operador/dashboard"
                       class="btn btn-outline-secondary">Cancelar</a>
                </div>
            </form>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
<script>
    document.querySelector('[name="placa"]').addEventListener('input', function(){
        this.value = this.value.toUpperCase();
    });
</script>
</body>
</html>
