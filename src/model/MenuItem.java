package model;

/**
 * Abstract class that represents a general menu item in the restaurant.
 * This class stores the common data shared by all menu items,
 * such as id, name, price, and description.
 * It is extended by FoodItem and DrinkItem.
 */
public abstract class MenuItem {

    protected int id;
    protected String name;
    protected double price;
    protected String description;

    /**
     * Default constructor.
     */
    public MenuItem() {
    }

    /**
     * Constructor with all common fields.
     *
     * @param id the menu item id
     * @param name the name of the menu item
     * @param price the price of the menu item
     * @param description the description of the menu item
     */
    public MenuItem(int id, String name, double price, String description) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.description = description;
    }

    // Getters and setters for common fields

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}