package persistence;

import domain.MenuItem;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class MenuItemRepositoryTest {

    @Test
    void testFindAvailableReturnsOnlyAvailableItems() throws Exception {
        MenuItemRepository repo = new MenuItemRepository(new InMemoryDatabase());

        List<MenuItem> items = repo.findAvailableByRestaurantId(1);

        assertEquals(2, items.size());
        for (MenuItem item : items) {
            assertTrue(item.isAvailable());
        }
    }

    @Test
    void testUnavailableItemIsHidden() throws Exception {
        MenuItemRepository repo = new MenuItemRepository(new InMemoryDatabase());

        List<MenuItem> items = repo.findAvailableByRestaurantId(1);

        for (MenuItem item : items) {
            assertNotEquals("Double Burger", item.getName());
        }
    }

    @Test
    void testItemPropertiesIsCorrect() throws Exception {
        MenuItemRepository repo = new MenuItemRepository(new InMemoryDatabase());

        List<MenuItem> items = repo.findAvailableByRestaurantId(1);

        MenuItem beefBurger = items.stream()
                .filter(i -> i.getName().equals("Beef Burger"))
                .findFirst()
                .orElse(null);

        assertNotNull(beefBurger);
        assertEquals(25.0, beefBurger.getPrice(), 0.001);
        assertEquals(1, beefBurger.getId());
        assertEquals("Beef burger with cheese", beefBurger.getDescription());
    }

    @Test
    void testItemsBelongToRequestedRestaurant() throws Exception {
        MenuItemRepository repo = new MenuItemRepository(new InMemoryDatabase());

        List<MenuItem> items = repo.findAvailableByRestaurantId(2);

        assertEquals(2, items.size());
        for (MenuItem item : items) {
            assertEquals(2, item.getRestaurantId());
        }
    }

    @Test
    void testUnknownRestaurantReturnsEmptyList() throws Exception {
        MenuItemRepository repo = new MenuItemRepository(new InMemoryDatabase());

        List<MenuItem> items = repo.findAvailableByRestaurantId(9999);

        assertNotNull(items);
        assertTrue(items.isEmpty());
    }

    @Test
    void testFindByIdExists() {
        MenuItemRepository repo = new MenuItemRepository(new InMemoryDatabase());

        MenuItem item = repo.findById(3);

        assertNotNull(item);
        assertEquals("Double Burger", item.getName());
        assertFalse(item.isAvailable());
    }

    @Test
    void testFindByIdNotFound() {
        MenuItemRepository repo = new MenuItemRepository(new InMemoryDatabase());

        assertNull(repo.findById(999));
    }
}