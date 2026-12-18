package domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EmailTest {

    @Test
    void normalizesEmail() {
        Email email = Email.forRegistration("  USER@Example.COM  ");
        assertEquals("user@example.com", email.value());
    }

    @Test
    void rejectsInvalidEmails() {
        String[] invalid = {
            "", "invalid", "@example.com",
            "a@b", "a@@b.com", "a@.com",
            "a@b.", "a b@example.com",
            "a@exam\tple.com"
        };

        for (String value : invalid) {
            assertThrows(IllegalArgumentException.class,
                    () -> Email.forRegistration(value));
        }

        assertThrows(IllegalArgumentException.class,
                () -> Email.forRegistration(null));
    }

    @Test
    void comparesIgnoringCase() {
        Email email = new Email("user@example.com");
        assertTrue(email.matchesIgnoreCase("USER@EXAMPLE.COM"));
        assertFalse(email.matchesIgnoreCase("other@example.com"));
        assertFalse(email.matchesIgnoreCase(null));
    }

    @Test
    void rejectsLongInvalidInput() {
        assertThrows(IllegalArgumentException.class,
                () -> Email.forRegistration("a@" + "b".repeat(100000)));
    }

    @Test
    void preservesExistingDotRules() {
        assertEquals("a@b.c.",
                Email.forRegistration("a@b.c.").value());

        assertEquals("a@b..",
                Email.forRegistration("a@b..").value());
    }

    @Test
    void preservesUserEmailInterface() {
        User user = new User(1, "Test", "Test@example.com",
                "password123", "Customer");

        assertEquals("Test@example.com", user.getEmail());
        assertTrue(user.matchesEmail("test@example.com"));

        user.setEmail("new@example.com");
        assertEquals("new@example.com", user.getEmail());
    }
}