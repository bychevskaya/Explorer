package org.example;

import dbService.DBException;
import dbService.DBService;
import dbService.dataSets.UsersDataSet;

public class AccountService {
    private static AccountService instance;
    private DBService dbService;

    private AccountService() {
        try {
            dbService = new DBService();
            dbService.init(); // создаст таблицу, если её нет
        } catch (DBException e) {
            e.printStackTrace();
            throw new RuntimeException("Не удалось инициализировать БД", e);
        }
    }

    public static AccountService getInstance() {
        if (instance == null) {
            instance = new AccountService();
        }
        return instance;
    }

    // Добавление пользователя
    public void addUser(UserProfile user) {
        try {
            dbService.addUser(user.getLogin(), user.getPassword(), user.getEmail());
        } catch (DBException e) {
            e.printStackTrace();
        }
    }

    // Получение UserProfile по логину (для сессии)
    public UserProfile getUserByLogin(String login) {
        try {
            UsersDataSet ds = dbService.getUserByLogin(login);
            if (ds == null) return null;
            return new UserProfile(ds.getLogin(), ds.getPassword(), ds.getEmail());
        } catch (DBException e) {
            e.printStackTrace();
            return null;
        }
    }

    // Проверка пароля
    public boolean checkPassword(String login, String password) {
        try {
            return dbService.checkPassword(login, password);
        } catch (DBException e) {
            e.printStackTrace();
            return false;
        }
    }
}