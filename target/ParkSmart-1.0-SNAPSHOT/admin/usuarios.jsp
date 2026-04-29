<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>ParkSmart — Gestión de Usuarios</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/parksmart.css" rel="stylesheet">
</head>
<body>
<%@ include file="/WEB-INF/includes/navbar.jsp" %>
<div class="container py-4">
    <h2 class="mb-4"><i class="bi bi-people me-2 text-light"></i>Gestión de Usuarios</h2>

    <c:if test="${not empty error}">
        <div class="alert alert-danger"><i class="bi bi-exclamation-triangle-fill me-1"></i>${error}</div>
    </c:if>
    <c:if test="${not empty exito}">
        <div class="alert alert-success"><i class="bi bi-check-circle-fill me-1"></i>${exito}</div>
    </c:if>

    <div class="row g-4">
        <!-- Lista de usuarios -->
        <div class="col-md-7">
            <div class="card bg-secondary bg-opacity-10 border-secondary">
                <div class="card-header"><h5 class="mb-0">Usuarios Registrados</h5></div>
                <div class="card-body p-0">
                    <table class="table table-dark table-hover mb-0 align-middle">
                        <thead class="table-active">
                            <tr>
                                <th>Usuario</th>
                                <th>Nombre</th>
                                <th>Rol</th>
                                <th></th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="u" items="${usuarios}">
                            <tr>
                                <td class="fw-bold">${u.username}</td>
                                <td>${u.nombre}</td>
                                <td>
                                    <span class="badge ${u.admin ? 'bg-danger' : 'bg-primary'}">
                                        ${u.rolLabel}
                                    </span>
                                </td>
                                <td>
                                    <c:set var="currentUser" value="${sessionScope.usuario.username}" />
                                    <c:if test="${u.username != currentUser}">
                                        <form method="post"
                                              action="${pageContext.request.contextPath}/admin/usuarios"
                                              onsubmit="return confirm('¿Eliminar usuario ${u.username}?')">
                                            <input type="hidden" name="accion" value="eliminar">
                                            <input type="hidden" name="username" value="${u.username}">
                                            <button type="submit" class="btn btn-outline-danger btn-sm">
                                                <i class="bi bi-trash"></i>
                                            </button>
                                        </form>
                                    </c:if>
                                </td>
                            </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

        <!-- Formulario crear usuario -->
        <div class="col-md-5">
            <div class="card bg-secondary bg-opacity-10 border-secondary">
                <div class="card-header"><h5 class="mb-0"><i class="bi bi-person-plus me-1"></i>Crear Usuario</h5></div>
                <div class="card-body">
                    <form method="post" action="${pageContext.request.contextPath}/admin/usuarios">
                        <input type="hidden" name="accion" value="crear">
                        <div class="mb-3">
                            <label class="form-label">Nombre de usuario</label>
                            <input type="text" name="username" class="form-control"
                                   placeholder="ej: operador2" required minlength="3">
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Nombre completo</label>
                            <input type="text" name="nombre" class="form-control" placeholder="Juan Pérez" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Rol</label>
                            <select name="rol" class="form-select" required>
                                <option value="OPERADOR">Operador</option>
                                <option value="ADMIN">Administrador</option>
                            </select>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Contraseña</label>
                            <input type="password" name="password" class="form-control"
                                   placeholder="Mín. 4 caracteres" required minlength="4">
                        </div>
                        <div class="mb-4">
                            <label class="form-label">Confirmar contraseña</label>
                            <input type="password" name="password2" class="form-control"
                                   placeholder="Repetir contraseña" required minlength="4">
                        </div>
                        <button type="submit" class="btn btn-light w-100">
                            <i class="bi bi-person-plus-fill me-1"></i>Crear Usuario
                        </button>
                    </form>
                </div>
            </div>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
