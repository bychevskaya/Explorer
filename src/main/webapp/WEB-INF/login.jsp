<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Вход</title>
</head>
<body>
<h2>Вход в файловый менеджер</h2>
<% if (request.getAttribute("error") != null) { %>
    <p style="color:red"><%= request.getAttribute("error") %></p>
<% } %>
<form method="post">
    Логин: <input type="text" name="login" required/><br/>
    Пароль: <input type="password" name="password" required/><br/>
    <input type="submit" value="Войти"/>
</form>
<a href="${pageContext.request.contextPath}/register">Зарегистрироваться</a>
</body>
</html>