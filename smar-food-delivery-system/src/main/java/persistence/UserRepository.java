
package persistence;

import domain.User;

public class UserRepository {

    private final InMemoryDatabase database;

    public UserRepository(InMemoryDatabase database) {
        this.database = database;
    }

    public User findByEmail(String email) {
        if (email == null) {
            return null;
        }

        for (User user : database.getUsers()) {
            if (user.matchesEmail(email)) {
                return user;
            }
        }

        return null;
    }

    public User createCustomer(
            String name, String email, String password) {

        synchronized (database) {

            if (findByEmail(email) != null) {
                throw new IllegalArgumentException(
                    "Email is already registered.");
            }

            int nextId = database.getUsers()
                .stream()
                .mapToInt(User::getId)
                .max()
                .orElse(0) + 1;

            User user = new User(
                nextId, name, email, password, "Customer");

            database.getUsers().add(user);

            return user;
        }
    }
    
    public User findById(int id) {

        synchronized (database) {

            for (User user : database.getUsers()) {

                if (user.getId() == id) {
                    return user;
                }
            }

            return null;
        }
    }
}
