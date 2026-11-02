package service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class AuthServiceTest {

    @Test
    void testLoginSuccess() throws Exception {
        AuthService auth = new AuthService();

        assertNotNull(auth.login("test@example.com", "test_hash"));
    }

    @Test
    void testLoginWrongPassword() throws Exception {
        AuthService auth = new AuthService();

        assertNull(auth.login("test@example.com", "wrong123"));
    }

    @Test
    void testLoginWrongEmail() throws Exception {
        AuthService auth = new AuthService();

        assertNull(auth.login("wrong@example.com", "test_hash"));
    }
}