package model;

/**
 * Represents a drink item in the restaurant menu.
 * This class extends MenuItem and adds drink specific fields,
 * such as size and whether the drink is alcoholic.
 */
public class DrinkItem extends MenuItem {

    private String size;
    private boolean alcoholic;

    /**
     * Default constructor.
     */
    public DrinkItem() {
    }

    /**
     * Constructor with all fields.
     *
     * @param id the drink item id
     * @param name the drink item name
     * @param price the drink item price
     * @param description the drink item description
     * @param size the drink size
     * @param alcoholic true if the drink is alcoholic, false otherwise
     */
    public DrinkItem(int id, String name, double price, String description, String size, boolean alcoholic) {
        super(id, name, price, description);
        this.size = size;
        this.alcoholic = alcoholic;
    }

    /**
     * Returns the size of the drink.
     *
     * @return the drink size
     */
    public String getSize() {
        return size;
    }

    /**
     * Sets the size of the drink.
     *
     * @param size the drink size
     */
    public void setSize(String size) {
        this.size = size;
    }

    /**
     * Returns whether the drink is alcoholic.
     *
     * @return true if alcoholic, false otherwise
     */
    public boolean isAlcoholic() {
        return alcoholic;
    }

    /**
     * Sets whether the drink is alcoholic.
     *
     * @param alcoholic true if alcoholic, false otherwise
     */
    public void setAlcoholic(boolean alcoholic) {
        this.alcoholic = alcoholic;
    }
}