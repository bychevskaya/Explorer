package dbService.dataSets;

public class UsersDataSet {
    private long id;
    private String login;
    private String password;
    private String email;

    public UsersDataSet(long id, String login, String password, String email) {
        this.id = id;
        this.login = login;
        this.password = password;
        this.email = email;
    }

    public long getId() { return id; }
    public String getLogin() { return login; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }
}