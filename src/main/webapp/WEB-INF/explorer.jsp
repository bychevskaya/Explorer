<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html>
<head>
    <title>Файловый менеджер</title>
    <style>
        a { text-decoration: none; }
        .dir { color: blue; }
        .file { color: green; }
        .logout-btn { float: right; }
    </style>
</head>
<body>

<div class="logout-btn">
    <a href="${pageContext.request.contextPath}/logout">Выйти</a>
</div>

<h3>Текущая папка: /${currentPath}</h3>
<p><fmt:formatDate value="${generationTime}" pattern="dd.MM.yyyy HH:mm:ss"/></p>
<hr/>

<!-- Ссылка "Вверх" -->
<c:if test="${parentPath != null}">
    <p><a href="${pageContext.request.contextPath}/explorer/${parentPath}">⬆ Вверх</a></p>
</c:if>

<table border="1" cellpadding="5">
    <thead>
        <tr><th>Имя</th><th>Размер</th><th>Дата изменения</th></tr>
    </thead>
    <tbody>
        <c:forEach items="${items}" var="item">
            <tr>
                <td>
                    <c:choose>
                        <c:when test="${item.isDirectory}">
                            📁 <a href="${pageContext.request.contextPath}/explorer/${currentPath}${not empty currentPath ? '/' : ''}${item.name}" class="dir">${item.name}/</a>
                        </c:when>
                        <c:otherwise>
                            📄 <a href="${pageContext.request.contextPath}/explorer/${currentPath}${not empty currentPath ? '/' : ''}${item.name}" class="file">${item.name}</a>
                        </c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <c:if test="${not item.isDirectory}">${item.size} bytes</c:if>
                </td>
                <td><fmt:formatDate value="${item.lastModified}" pattern="dd.MM.yyyy HH:mm:ss"/></td>
            </tr>
        </c:forEach>
        <c:if test="${empty items}">
            <tr><td colspan="3">Папка пуста</td></tr>
        </c:if>
    </tbody>
</table>
</body>
</html>