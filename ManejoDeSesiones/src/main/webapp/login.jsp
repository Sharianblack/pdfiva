<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Login</title>
    <link rel="stylesheet" href="<%=request.getContextPath()%>/styles.css">
</head>
<body>
<div class="container login-box">
    <h1>Inicio de Sesión</h1>
    <div>
        <form action="<%=request.getContextPath()%>/login" method="post">
            <div>
                <label for="username">Ingrese el Usuario</label>
                <input type="text" id="username" name="username">
            </div>
            <div>
                <label for="password">Ingrese la contraseña</label>
                <input type="password" id="password" name="password">
            </div>
            <div>
                <input type="submit" value="Entrar" class="btn-submit">
            </div>
        </form>
    </div>
</div>
</body>
</html>