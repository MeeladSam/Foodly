package domain;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Cart {

    private int restaurantId;
    private final Map<Integer, MenuItem> items = new LinkedHashMap<>();
    private final Map<Integer, Integer> quantities = new LinkedHashMap<>();

    public void add(MenuItem item) {
        if (!isEmpty() && item.getRestaurantId() != restaurantId) {
            throw new IllegalArgumentException("Cart already holds items from another restaurant.");
        }

        restaurantId = item.getRestaurantId();
        items.put(item.getId(), item);
        quantities.merge(item.getId(), 1, Integer::sum);
    }

    public void decrease(int menuItemId) {
        Integer quantity = quantities.get(menuItemId);

        if (quantity == null) {
            return;
        }

        if (quantity <= 1) {
            quantities.remove(menuItemId);
            items.remove(menuItemId);
        } else {
            quantities.put(menuItemId, quantity - 1);
        }
    }

    public void clear() {
        items.clear();
        quantities.clear();
    }

    public boolean isEmpty() {
        return quantities.isEmpty();
    }

    public int getRestaurantId() {
        return restaurantId;
    }

    public List<MenuItem> getItems() {
        return new ArrayList<>(items.values());
    }

    public int getQuantity(int menuItemId) {
        return quantities.getOrDefault(menuItemId, 0);
    }

    public Map<Integer, Integer> getQuantities() {
        return new LinkedHashMap<>(quantities);
    }

    public int getItemCount() {
        int count = 0;
        for (int quantity : quantities.values()) {
            count += quantity;
        }
        return count;
    }

    public double getSubtotal() {
        double subtotal = 0;
        for (MenuItem item : items.values()) {
            subtotal += item.getPrice() * quantities.get(item.getId());
        }
        return subtotal;
    }
}
