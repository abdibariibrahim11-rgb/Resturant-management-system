package model;

public class OrderItem {

    private int id;
    private int orderId;
    private int menuItemId;
    private int quantity;

    private String menuItemName;
    private double menuItemPrice;

    public OrderItem() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getMenuItemId() { return menuItemId; }
    public void setMenuItemId(int menuItemId) { this.menuItemId = menuItemId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getMenuItemName() { return menuItemName; }
    public void setMenuItemName(String menuItemName) { this.menuItemName = menuItemName; }

    public double getMenuItemPrice() { return menuItemPrice; }
    public void setMenuItemPrice(double menuItemPrice) { this.menuItemPrice = menuItemPrice; }
}