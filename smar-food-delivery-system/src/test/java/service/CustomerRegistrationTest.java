
package service;

import domain.User;
import org.junit.jupiter.api.Test;
import persistence.InMemoryDatabase;
import persistence.UserRepository;

import static org.junit.jupiter.api.Assertions.*;

class CustomerRegistrationTest {

    private AuthService createService() {
        InMemoryDatabase database = new InMemoryDatabase();
        UserRepository repository = new UserRepository(database);
        return new AuthService(repository);
    }

    @Test
    void registerCustomerSuccessfully() {
        AuthService auth = createService();

        User user = auth.registerCustomer(
            "Meelad",
            "meelad@example.com",
            "password123"
        );

        assertNotNull(user);
        assertEquals("Meelad", user.getName());
        assertEquals("Customer", user.getRole());
        assertEquals("meelad@example.com", user.getEmail());
    }

    @Test
    void registeredCustomerCanLogin() {
        AuthService auth = createService();

        auth.registerCustomer(
            "Meelad",
            "meelad@example.com",
            "password123"
        );

        User user = auth.login(
            "meelad@example.com",
            "password123"
        );

        assertNotNull(user);
        assertEquals("Meelad", user.getName());
    }

    @Test
    void duplicateEmailIsRejected() {
        AuthService auth = createService();

        auth.registerCustomer(
            "First User",
            "test2@example.com",
            "password123"
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> auth.registerCustomer(
                "Second User",
                "TEST2@example.com",
                "password456"
            )
        );
    }

    @Test
    void invalidEmailIsRejected() {
        AuthService auth = createService();

        assertThrows(
            IllegalArgumentException.class,
            () -> auth.registerCustomer(
                "Meelad",
                "invalid-email",
                "password123"
            )
        );
    }

    @Test
    void shortPasswordIsRejected() {
        AuthService auth = createService();

        assertThrows(
            IllegalArgumentException.class,
            () -> auth.registerCustomer(
                "Meelad",
                "meelad@example.com",
                "123"
            )
        );
    }

    @Test
    void emptyNameIsRejected() {
        AuthService auth = createService();

        assertThrows(
            IllegalArgumentException.class,
            () -> auth.registerCustomer(
                "",
                "meelad@example.com",
                "password123"
            )
        );
    }
}
