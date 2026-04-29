<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>ParkSmart — Registrar Salida</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/parksmart.css" rel="stylesheet">
</head>
<body>
<%@ include file="/WEB-INF/includes/navbar.jsp" %>
<div class="container py-4">
    <h2 class="mb-1"><i class="bi bi-box-arrow-right me-2 text-warning"></i>Registrar Salida</h2>
    <p class="text-secondary mb-4">Eliminar inicio (RF3) o Eliminar final (RF4)</p>

    <c:if test="${not empty error}">
        <div class="alert alert-danger"><i class="bi bi-exclamation-triangle-fill me-1"></i>${error}</div>
    </c:if>

    <!-- Comprobante de salida -->
    <c:if test="${not empty comprobante}">
        <div class="alert alert-success border-success">
            <h5 class="alert-heading"><i class="bi bi-receipt me-1"></i>Comprobante de Salida</h5>
            <hr>
            <div class="row g-2">
                <div class="col-sm-4"><strong>Placa:</strong> ${comprobante.placa}</div>
                <div class="col-sm-4"><strong>Tipo:</strong> ${comprobante.tipoLabel}</div>
                <div class="col-sm-4"><strong>Turno:</strong> #${comprobante.numeroTurno}</div>
                <div class="col-sm-4"><strong>Ingreso:</strong> ${comprobante.horaIngresoFormateada}</div>
                <div class="col-sm-4"><strong>Salida:</strong> ${comprobante.horaSalidaFormateada}</div>
                <div class="col-sm-4"><strong>Estadía:</strong> ${comprobante.minutosEstadia} min</div>
                <div class="col-sm-4"><strong>Pago:</strong> ${comprobante.metodoPago}</div>
                <div class="col-sm-8">
                    <strong>Total a cobrar:</strong>
                    <span class="fs-5 fw-bold text-success">
                        $<fmt:formatNumber value="${comprobante.valorCobrado}" pattern="#,##0" />
                    </span>
                </div>
            </div>
        </div>
    </c:if>

    <c:choose>
        <c:when test="${not hayVehiculos}">
            <div class="alert alert-info">
                <i class="bi bi-info-circle me-1"></i>No hay vehículos en el parqueadero actualmente.
            </div>
        </c:when>
        <c:otherwise>
            <div class="row g-4">
                <!-- RF3: Eliminar inicio (primer vehículo) -->
                <div class="col-md-6">
                    <div class="card border-warning bg-warning bg-opacity-10 h-100">
                        <div class="card-header border-warning bg-warning bg-opacity-25">
                            <h5 class="mb-0"><i class="bi bi-skip-start-fill me-1"></i>Primer Vehículo
                                <span class="badge bg-warning text-dark ms-2">RF3</span>
                            </h5>
                        </div>
                        <div class="card-body">
                            <c:if test="${not empty primero}">
                                <div class="mb-3">
                                    <span class="fs-4 fw-bold">${primero.placa}</span>
                                    <c:if test="${primero.esPrioritario}">
                                        <span class="badge bg-danger ms-1">PRIORITARIO</span>
                                    </c:if>
                                    <div class="text-secondary small mt-1">
                                        ${primero.tipoLabel} &nbsp;·&nbsp; Turno #${primero.numeroTurno}
                                    </div>
                                    <div class="text-secondary small">Ingresó: ${primero.horaIngresoFormateada}</div>
                                    <div class="text-secondary small">Estadía: ${primero.minutosEstadia} min</div>
                                </div>
                                <form method="post" action="${pageContext.request.contextPath}/operador/salida"
                                      onsubmit="return confirm('¿Confirmar salida del primer vehículo (${primero.placa})?')">
                                    <input type="hidden" name="accion" value="primero">
                                    <div class="mb-3">
                                        <label class="form-label small">Método de pago</label>
                                        <select name="metodoPago" class="form-select form-select-sm">
                                            <option value="EFECTIVO">Efectivo</option>
                                            <option value="TARJETA">Tarjeta</option>
                                            <option value="TRANSFERENCIA">Transferencia</option>
                                        </select>
                                    </div>
                                    <button type="submit" class="btn btn-warning w-100">
                                        <i class="bi bi-box-arrow-right me-1"></i>Registrar Salida
                                    </button>
                                </form>
                            </c:if>
                        </div>
                    </div>
                </div>

                <!-- RF4: Eliminar final (último vehículo) -->
                <div class="col-md-6">
                    <div class="card border-info bg-info bg-opacity-10 h-100">
                        <div class="card-header border-info bg-info bg-opacity-25">
                            <h5 class="mb-0"><i class="bi bi-skip-end-fill me-1"></i>Último Vehículo
                                <span class="badge bg-info text-dark ms-2">RF4</span>
                            </h5>
                        </div>
                        <div class="card-body">
                            <c:if test="${not empty ultimo}">
                                <div class="mb-3">
                                    <span class="fs-4 fw-bold">${ultimo.placa}</span>
                                    <c:if test="${ultimo.esPrioritario}">
                                        <span class="badge bg-danger ms-1">PRIORITARIO</span>
                                    </c:if>
                                    <div class="text-secondary small mt-1">
                                        ${ultimo.tipoLabel} &nbsp;·&nbsp; Turno #${ultimo.numeroTurno}
                                    </div>
                                    <div class="text-secondary small">Ingresó: ${ultimo.horaIngresoFormateada}</div>
                                    <div class="text-secondary small">Estadía: ${ultimo.minutosEstadia} min</div>
                                </div>
                                <form method="post" action="${pageContext.request.contextPath}/operador/salida"
                                      onsubmit="return confirm('¿Confirmar salida del último vehículo (${ultimo.placa})?')">
                                    <input type="hidden" name="accion" value="ultimo">
                                    <div class="mb-3">
                                        <label class="form-label small">Método de pago</label>
                                        <select name="metodoPago" class="form-select form-select-sm">
                                            <option value="EFECTIVO">Efectivo</option>
                                            <option value="TARJETA">Tarjeta</option>
                                            <option value="TRANSFERENCIA">Transferencia</option>
                                        </select>
                                    </div>
                                    <button type="submit" class="btn btn-info w-100">
                                        <i class="bi bi-box-arrow-right me-1"></i>Registrar Salida
                                    </button>
                                </form>
                            </c:if>
                        </div>
                    </div>
                </div>
            </div>
        </c:otherwise>
    </c:choose>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
