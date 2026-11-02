package domain;

public class User {

    private int id;
    private String name;
    private String email;
    private String password;
    private String role;

    public User(int id, String name, String email,
                String password, String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }
    
    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}



/**
 * Represents a system user (Customer or Manager====>Role).
 * Stores user information and allows updating personal details.
 */