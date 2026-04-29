<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>ParkSmart — Vehículos Activos</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/parksmart.css" rel="stylesheet">
</head>
<body>
<%@ include file="/WEB-INF/includes/navbar.jsp" %>
<div class="container py-4">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
            <h2 class="mb-0"><i class="bi bi-list-ul me-2 text-info"></i>Vehículos Activos</h2>
            <p class="text-secondary small mb-0">Recorrido cabeza → cola (RF5) · ${totalActivos} / ${capacidad} espacios</p>
        </div>
        <a href="${pageContext.request.contextPath}/operador/vehiculo" class="btn btn-primary btn-sm">
            <i class="bi bi-plus me-1"></i>Nuevo ingreso
        </a>
    </div>

    <!-- Filtro por tipo -->
    <form method="get" action="${pageContext.request.contextPath}/operador/consulta"
          class="d-flex gap-2 mb-4">
        <select name="tipo" class="form-select form-select-sm" style="max-width:200px">
            <option value="TODOS">Todos los tipos</option>
            <option value="CARRO" <c:if test="${filtroTipo == 'CARRO'}">selected</c:if>>Carro</option>
            <option value="MOTO"  <c:if test="${filtroTipo == 'MOTO'}">selected</c:if>>Moto</option>
            <option value="CAMIONETA" <c:if test="${filtroTipo == 'CAMIONETA'}">selected</c:if>>Camioneta</option>
        </select>
        <button type="submit" class="btn btn-outline-secondary btn-sm">Filtrar</button>
    </form>

    <c:choose>
        <c:when test="${empty vehiculos}">
            <div class="alert alert-info">
                <i class="bi bi-info-circle me-1"></i>No hay vehículos activos
                <c:if test="${not empty filtroTipo && filtroTipo != 'TODOS'}"> del tipo seleccionado</c:if>.
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table table-dark table-hover align-middle">
                    <thead class="table-active">
                        <tr>
                            <th>#</th>
                            <th>Placa</th>
                            <th>Tipo</th>
                            <th>Propietario</th>
                            <th>Espacio</th>
                            <th>Ingreso</th>
                            <th>Estadía</th>
                            <th>Turno</th>
                            <th>Estado</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="v" items="${vehiculos}" varStatus="st">
                        <tr>
                            <td class="text-secondary">${st.index + 1}</td>
                            <td class="fw-bold">${v.placa}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${v.tipo == 'CARRO'}">
                                        <i class="bi bi-car-front text-primary me-1"></i>
                                    </c:when>
                                    <c:when test="${v.tipo == 'MOTO'}">
                                        <i class="bi bi-bicycle text-success me-1"></i>
                                    </c:when>
                                    <c:otherwise>
                                        <i class="bi bi-truck text-warning me-1"></i>
                                    </c:otherwise>
                                </c:choose>
                                ${v.tipoLabel}
                            </td>
                            <td>${not empty v.propietario ? v.propietario : '-'}</td>
                            <td>${not empty v.espacioAsignado ? v.espacioAsignado : '-'}</td>
                            <td class="small">${v.horaIngresoFormateada}</td>
                            <td>
                                <span class="badge bg-secondary">${v.minutosEstadia} min</span>
                            </td>
                            <td>#${v.numeroTurno}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${v.esPrioritario}">
                                        <span class="badge bg-danger">PRIORITARIO</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge bg-success">NORMAL</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
