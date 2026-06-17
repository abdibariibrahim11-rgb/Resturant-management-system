package model;

/**
 * Represents a physical table in the restaurant.
 * This class stores the table id, table number, capacity,
 * and whether the table is currently occupied.
 */
public class RestaurantTable {

    private int id;
    private int tableNumber;
    private int capacity;
    private boolean occupied;

    /**
     * Default constructor.
     */
    public RestaurantTable() {
    }

    /**
     * Constructor with all fields.
     *
     * @param id the table id
     * @param tableNumber the visible table number in the restaurant
     * @param capacity the maximum number of seats
     * @param occupied true if the table is occupied, false otherwise
     */
    public RestaurantTable(int id, int tableNumber, int capacity, boolean occupied) {
        this.id = id;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
        this.occupied = occupied;
    }

    // Getters and setters for table fields

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(int tableNumber) {
        this.tableNumber = tableNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public void setOccupied(boolean occupied) {
        this.occupied = occupied;
    }
}