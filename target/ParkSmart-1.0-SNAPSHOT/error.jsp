<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>ParkSmart — Error</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/css/parksmart.css" rel="stylesheet">
</head>
<body class="bg-dark d-flex align-items-center justify-content-center min-vh-100">
<div class="text-center">
    <i class="bi bi-exclamation-octagon-fill text-danger" style="font-size:4rem;"></i>
    <h1 class="display-4 mt-3">¡Oops!</h1>
    <p class="lead text-secondary">
        <%= request.getAttribute("javax.servlet.error.message") != null
            ? request.getAttribute("javax.servlet.error.message")
            : "Ocurrió un error inesperado." %>
    </p>
    <a href="${pageContext.request.contextPath}/login" class="btn btn-primary mt-3">
        <i class="bi bi-house me-1"></i>Ir al inicio
    </a>
</div>
</body>
</html>
