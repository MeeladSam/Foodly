
package service;

import domain.User;
import persistence.InMemoryDatabase;
import persistence.UserRepository;

import java.util.Locale;

public class AuthService {

    private final UserRepository userRepository;

    public AuthService() {
        this(new UserRepository(InMemoryDatabase.getShared()));
    }

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User login(String email, String password) {
        if (email == null || password == null) {
            return null;
        }

        User user = userRepository.findByEmail(
            email.trim());

        if (user != null &&
            user.getPassword().equals(password)) {
            return user;
        }

        return null;
    }

    public User registerCustomer(
            String name, String email, String password) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                "Please enter your full name.");
        }

        if (email == null ||
            !email.trim().matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException(
                "Please enter a valid email.");
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                "Password must be at least 8 characters.");
        }

        return userRepository.createCustomer(
            name.trim(),
            email.trim().toLowerCase(Locale.ROOT),
            password
        );
    }
}
