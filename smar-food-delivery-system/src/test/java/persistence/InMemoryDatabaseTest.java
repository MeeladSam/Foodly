package persistence;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class InMemoryDatabaseTest {

    @Test
    void testSampleDataLoaded() {
        InMemoryDatabase database = new InMemoryDatabase();

        assertEquals(2, database.getUsers().size());
        assertEquals(10, database.getRestaurants().size());
        assertEquals(48, database.getMenuItems().size());
    }

    @Test
    void testSharedInstanceIsAlwaysTheSame() {
        assertSame(InMemoryDatabase.getShared(), InMemoryDatabase.getShared());
    }

    @Test
    void testNewInstancesAreIndependent() {
        InMemoryDatabase first = new InMemoryDatabase();
        InMemoryDatabase second = new InMemoryDatabase();

        first.getMenuItems().clear();

        assertEquals(0, first.getMenuItems().size());
        assertEquals(48, second.getMenuItems().size());
        assertNotSame(InMemoryDatabase.getShared(), first);
    }
}
