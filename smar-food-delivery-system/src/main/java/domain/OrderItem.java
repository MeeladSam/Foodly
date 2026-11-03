package domain;

public class OrderItem {

    private final int menuItemId;
    private final String name;
    private final int quantity;
    private final double unitPrice;

    public OrderItem(int menuItemId, String name, int quantity, double unitPrice) {
        this.menuItemId = menuItemId;
        this.name = name;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public int getMenuItemId() {
        return menuItemId;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getLineTotal() {
        return unitPrice * quantity;
    }
}
