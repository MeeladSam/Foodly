package persistence;

import domain.User;

public class UserRepository {

    private final InMemoryDatabase database;

    public UserRepository(InMemoryDatabase database) {
        this.database = database;
    }

    public User findByEmail(String email) {
        for (User user : database.getUsers()) {
            if (user.getEmail().equals(email)) {
                return user;
            }
        }

        return null;
    }
}
