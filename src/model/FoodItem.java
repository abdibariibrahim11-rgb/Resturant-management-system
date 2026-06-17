package model;

/**
 * Represents a food item in the restaurant menu.
 * This class extends MenuItem and adds a field to indicate
 * whether the food item is vegetarian.
 */
public class FoodItem extends MenuItem {

    private boolean vegetarian;

    /**
     * Default constructor.
     */
    public FoodItem() {
    }

    /**
     * Constructor with all fields.
     *
     * @param id the food item id
     * @param name the food item name
     * @param price the food item price
     * @param description the food item description
     * @param vegetarian true if the item is vegetarian, false otherwise
     */
    public FoodItem(int id, String name, double price, String description, boolean vegetarian) {
        super(id, name, price, description);
        this.vegetarian = vegetarian;
    }

    /**
     * Returns whether this food item is vegetarian.
     *
     * @return true if vegetarian, false otherwise
     */
    public boolean isVegetarian() {
        return vegetarian;
    }

    /**
     * Sets the vegetarian status of this food item.
     *
     * @param vegetarian true if vegetarian, false otherwise
     */
    public void setVegetarian(boolean vegetarian) {
        this.vegetarian = vegetarian;
    }
}