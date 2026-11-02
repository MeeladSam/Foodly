package service;

import domain.MenuItem;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class MenuServiceTest {

    @Test
    void testGetAvailableMenuValidRestaurant() throws Exception {
        MenuService service = new MenuService();

        List<MenuItem> menu = service.getAvailableMenu(1);

        assertEquals(2, menu.size());
    }
    
    
    

    @Test
    void testGetAvailableMenuZeroId() throws Exception {
        MenuService service = new MenuService();

        assertTrue(service.getAvailableMenu(0).isEmpty());
    }
    
    
    

    @Test
    void testGetAvailableMenuNegativeId() throws Exception {
        MenuService service = new MenuService();

        assertTrue(service.getAvailableMenu(-1).isEmpty());
    }
}