package org.example;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String login = req.getParameter("login");
        String password = req.getParameter("password");
        String email = req.getParameter("email");

        if (login == null || login.isEmpty() ||
                password == null || password.isEmpty() ||
                email == null || email.isEmpty()) {

            req.setAttribute("error", "Заполните все поля");
            req.getRequestDispatcher("/WEB-INF/register.jsp").forward(req, resp);
            return;
        }

        AccountService service = AccountService.getInstance();
        if (service.getUserByLogin(login) != null) {
            req.setAttribute("error", "Пользователь с таким логином уже существует");
            req.getRequestDispatcher("/WEB-INF/register.jsp").forward(req, resp);
            return;
        }

        UserProfile newUser = new UserProfile(login, password, email);
        service.addUser(newUser);

        // Сразу логиним после регистрации
        req.getSession().setAttribute("user", newUser);
        resp.sendRedirect(req.getContextPath() + "/explorer");
    }
}