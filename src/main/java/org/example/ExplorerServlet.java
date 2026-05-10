package org.example;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.*;
import java.net.URLDecoder;
import java.nio.file.*;
import java.util.*;

public class ExplorerServlet extends HttpServlet {
    private String baseDir;  // базовая папка, где лежат домашние каталоги пользователей

    @Override
    public void init() {
        // Берём путь из web.xml, если нет – ставим папку filemanager в домашней директории пользователя
        baseDir = getServletContext().getInitParameter("userHomeBase");
        if (baseDir == null) {
            baseDir = System.getProperty("user.home") + "/filemanager/";
        }
        // Приводим к нормальному виду (заменяем \ на / и т.д.)
        baseDir = Paths.get(baseDir).normalize().toString();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Проверяем, залогинен ли пользователь
        HttpSession session = req.getSession(false);
        UserProfile user = (session != null) ? (UserProfile) session.getAttribute("user") : null;
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // Домашняя папка пользователя: baseDir + его логин
        Path userRoot = Paths.get(baseDir, user.getLogin());
        if (!Files.exists(userRoot)) {
            Files.createDirectories(userRoot); // если нет – создаём
        }

        // Какой путь внутри home запрошен? (например, /explorer/photo/cat.jpg)
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            pathInfo = "";
        } else {
            pathInfo = pathInfo.substring(1); // убираем первый слеш
        }
        pathInfo = URLDecoder.decode(pathInfo, "UTF-8");

        Path currentPath = userRoot.resolve(pathInfo).normalize();

        // Проверка, что мы не вышли за пределы userRoot
        if (!currentPath.startsWith(userRoot)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Доступ запрещён");
            return;
        }

        if (!Files.exists(currentPath)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Путь не найден");
            return;
        }

        // Если это файл – отдаём на скачивание
        if (Files.isRegularFile(currentPath)) {
            downloadFile(currentPath, resp);
            return;
        }

        // Если это папка – показываем содержимое
        if (Files.isDirectory(currentPath)) {
            showDirectory(currentPath, pathInfo, req, resp);
            return;
        }

        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
    }

    // Отдача файла на скачивание
    private void downloadFile(Path file, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/octet-stream");
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + file.getFileName() + "\"");
        resp.setContentLengthLong(Files.size(file));
        try (InputStream in = Files.newInputStream(file);
             OutputStream out = resp.getOutputStream()) {
            byte[] buf = new byte[8192];
            int len;
            while ((len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
            }
        }
    }

    // Показать содержимое папки
    private void showDirectory(Path dir, String currentPathStr,
                               HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<Map<String, Object>> items = new ArrayList<>();

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            for (Path entry : stream) {
                Map<String, Object> info = new HashMap<>();
                info.put("name", entry.getFileName().toString());
                info.put("isDirectory", Files.isDirectory(entry));
                info.put("size", Files.isRegularFile(entry) ? Files.size(entry) : 0);
                info.put("lastModified", new Date(Files.getLastModifiedTime(entry).toMillis()));
                items.add(info);
            }
        }

        // Сортировка: сначала папки, потом файлы, по имени
        items.sort((a, b) -> {
            if ((boolean) a.get("isDirectory") && !(boolean) b.get("isDirectory")) return -1;
            if (!(boolean) a.get("isDirectory") && (boolean) b.get("isDirectory")) return 1;
            return ((String) a.get("name")).compareToIgnoreCase((String) b.get("name"));
        });

        // Для навигации "вверх"
        String parentPath = null;
        if (currentPathStr != null && !currentPathStr.isEmpty()) {
            int lastSlash = currentPathStr.lastIndexOf('/');
            if (lastSlash == -1) {
                parentPath = "";  // перейти в корень домашней папки
            } else {
                parentPath = currentPathStr.substring(0, lastSlash);
            }
        }

        req.setAttribute("generationTime", new Date());
        req.setAttribute("currentPath", currentPathStr);
        req.setAttribute("parentPath", parentPath);
        req.setAttribute("items", items);

        req.getRequestDispatcher("/WEB-INF/explorer.jsp").forward(req, resp);
    }
}