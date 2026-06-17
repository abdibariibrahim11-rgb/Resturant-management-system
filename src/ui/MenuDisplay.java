package ui;

/**
 * Displays all command line menus for the Restaurant Management System.
 * This class is responsible only for showing the available options
 * for menu items, tables, and orders.
 */
public class MenuDisplay {

    /**
     * Displays the main menu.
     */
    public void showMainMenu() {
        System.out.println("\n=============================");
        System.out.println("   RESTAURANT MANAGEMENT");
        System.out.println("=============================");
        System.out.println("1. Manage Menu Items");
        System.out.println("2. Manage Tables");
        System.out.println("3. Manage Orders");
        System.out.println("4. Exit");
        System.out.println("=============================");
    }

    /**
     * Displays the menu item management options.
     */
    public void showMenuItemMenu() {
        System.out.println("\n--- Menu Items ---");
        System.out.println("1. View All Menu Items");
        System.out.println("2. Add Menu Item");
        System.out.println("3. Update Menu Item");
        System.out.println("4. Delete Menu Item");
        System.out.println("5. Back");
    }

    /**
     * Displays the table management options.
     */
    public void showTableMenu() {
        System.out.println("\n--- Tables ---");
        System.out.println("1. View All Tables");
        System.out.println("2. Add Table");
        System.out.println("3. Update Table");
        System.out.println("4. Delete Table");
        System.out.println("5. Back");
    }

    /**
     * Displays the order management options.
     */
    public void showOrderMenu() {
        System.out.println("\n--- Orders ---");
        System.out.println("1. View All Orders");
        System.out.println("2. Create Order");
        System.out.println("3. Close Order");
        System.out.println("4. Delete Order");
        System.out.println("5. Back");
    }
}