<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Регистрация</title>
</head>
<body>
<h2>Регистрация нового пользователя</h2>
<% if (request.getAttribute("error") != null) { %>
    <p style="color:red"><%= request.getAttribute("error") %></p>
<% } %>
<form method="post">
    Логин: <input type="text" name="login" required/><br/>
    Пароль: <input type="password" name="password" required/><br/>
    Email: <input type="email" name="email" required/><br/>
    <input type="submit" value="Зарегистрироваться"/>
</form>
<a href="${pageContext.request.contextPath}/login">Уже есть аккаунт? Войти</a>
</body>
</html>