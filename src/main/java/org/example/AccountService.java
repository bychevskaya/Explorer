package org.example;

import java.util.HashMap;
import java.util.Map;

// Простое хранилище пользователей в памяти (при перезапуске Tomcat данные сотрутся,
// но сессии сохранятся – для учебного проекта достаточно).
public class AccountService {
    private static AccountService instance;
    private Map<String, UserProfile> users = new HashMap<>();

    private AccountService() {}

    public static AccountService getInstance() {
        if (instance == null) instance = new AccountService();
        return instance;
    }

    public void addUser(UserProfile user) {
        users.put(user.getLogin(), user);
    }

    public UserProfile getUserByLogin(String login) {
        return users.get(login);
    }

    public boolean checkPassword(String login, String password) {
        UserProfile user = getUserByLogin(login);
        return user != null && user.getPassword().equals(password);
    }
}