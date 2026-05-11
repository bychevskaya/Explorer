package dbService;

import dbService.dao.UsersDAO;
import dbService.dataSets.UsersDataSet;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBService {
    private Connection connection;

    public DBService() throws DBException {
        try {
            // Загружаем драйвер MySQL (для новых версий можно не писать явно, но оставим)
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Параметры подключения – поменяйте под свою БД
            String url = "jdbc:mysql://localhost:3306/filemanager_db?useSSL=false&serverTimezone=UTC";
            String user = "root";      // ваш MySQL пользователь
            String password = "admin";  // ваш пароль
            connection = DriverManager.getConnection(url, user, password);
        } catch (ClassNotFoundException | SQLException e) {
            throw new DBException(e);
        }
    }

    // Инициализация БД: создание таблицы, если её нет
    public void init() throws DBException {
        try {
            UsersDAO dao = new UsersDAO(connection);
            dao.createTable();
        } catch (SQLException e) {
            throw new DBException(e);
        }
    }

    // Добавление пользователя
    public void addUser(String login, String password, String email) throws DBException {
        try {
            UsersDAO dao = new UsersDAO(connection);
            dao.insertUser(login, password, email);
        } catch (SQLException e) {
            throw new DBException(e);
        }
    }

    // Получение пользователя по логину
    public UsersDataSet getUserByLogin(String login) throws DBException {
        try {
            UsersDAO dao = new UsersDAO(connection);
            return dao.getUserByLogin(login);
        } catch (SQLException e) {
            throw new DBException(e);
        }
    }

    // Проверка пароля
    public boolean checkPassword(String login, String password) throws DBException {
        UsersDataSet user = getUserByLogin(login);
        return user != null && user.getPassword().equals(password);
    }

    // Закрыть соединение (можно вызвать при остановке приложения)
    public void close() {
        if (connection != null) {
            try { connection.close(); } catch (SQLException ignore) {}
        }
    }
}