package dbService.dao;

import dbService.dataSets.UsersDataSet;
import dbService.executor.Executor;
import java.sql.Connection;
import java.sql.SQLException;

public class UsersDAO {
    private Executor executor;

    public UsersDAO(Connection connection) {
        this.executor = new Executor(connection);
    }

    // Создать таблицу, если её нет
    public void createTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS users (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "login VARCHAR(256) UNIQUE NOT NULL, " +
                "password VARCHAR(256) NOT NULL, " +
                "email VARCHAR(256) NOT NULL)";
        executor.execUpdate(sql);
    }

    // Добавить нового пользователя
    public void insertUser(String login, String password, String email) throws SQLException {
        String sql = String.format("INSERT INTO users (login, password, email) VALUES ('%s', '%s', '%s')",
                login, password, email);
        executor.execUpdate(sql);
    }

    // Получить пользователя по логину
    public UsersDataSet getUserByLogin(String login) throws SQLException {
        String sql = "SELECT * FROM users WHERE login = '" + login + "'";
        return executor.execQuery(sql, result -> {
            if (result.next()) {
                return new UsersDataSet(result.getLong("id"),
                        result.getString("login"),
                        result.getString("password"),
                        result.getString("email"));
            }
            return null;
        });
    }

    // Проверить, существует ли логин (для регистрации)
    public boolean loginExists(String login) throws SQLException {
        return getUserByLogin(login) != null;
    }
}