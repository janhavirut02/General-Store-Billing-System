
import java.util.ArrayList;
import java.util.Scanner;

public class Store {

    private ArrayList<Product> products = new ArrayList<>();

    // Constructor
    public Store() {
        products.add(new Product("Milk", 30, 20));
        products.add(new Product("Bread", 40, 15));
        products.add(new Product("Rice", 60, 50));
        products.add(new Product("Sugar", 45, 30));
        products.add(new Product("Oil", 150, 10));
    }

    // Admin Login
    public boolean adminLogin(Scanner sc) {

        System.out.print("Enter Username: ");
        String username = sc.nextLine();

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        if (username.equals("admin") &&
            password.equals("1234")) {

            System.out.println("Login Successful!");
            return true;
        } else {
            System.out.println("Invalid Username or Password!");
            return false;
        }
    }

    // Add Product
    public void addProduct(Scanner sc) {

        System.out.print("Enter Product Name: ");
        String name = sc.nextLine();

        double price = readDouble(sc, "Enter Product Price: ");
        int quantity = readInt(sc, "Enter Product Quantity: ");

        products.add(new Product(name, price, quantity));

        System.out.println("Product Added Successfully!");
    }

    // Display Products
    public void displayProducts() {

        System.out.println("\n========== PRODUCT LIST ==========");
        System.out.println("Name\tPrice\tQuantity");

        if (products.isEmpty()) {
            System.out.println("No Products Available!");
            return;
        }

        for (Product p : products) {
            p.displayProduct();
        }
    }

    // Search Product
    private Product searchProduct(String name) {

        for (Product p : products) {

            if (p.getName().equalsIgnoreCase(name)) {
                return p;
            }
        }

        return null;
    }

    // Update Product
    public void updateProduct(Scanner sc) {

        System.out.print("Enter Product Name: ");
        String name = sc.nextLine();

        Product p = searchProduct(name);

        if (p != null) {

            System.out.println("1. Update Price");
            System.out.println("2. Update Quantity");

            System.out.print("Enter Choice: ");
            int choice = readInt(sc, "");

            switch (choice) {

                case 1:
                    double price = readDouble(sc, "Enter New Price: ");
                    p.setPrice(price);
                    System.out.println("Price Updated!");
                    break;

                case 2:
                    int quantity = readInt(sc, "Enter New Quantity: ");
                    p.setQuantity(quantity);
                    System.out.println("Quantity Updated!");
                    break;

                default:
                    System.out.println("Invalid Choice!");
            }

        } else {
            System.out.println("Product Not Found!");
        }
    }

    // Delete Product
    public void deleteProduct(Scanner sc) {

        System.out.print("Enter Product Name: ");
        String name = sc.nextLine();

        Product p = searchProduct(name);

        if (p != null) {
            products.remove(p);
            System.out.println("Product Deleted Successfully!");
        } else {
            System.out.println("Product Not Found!");
        }
    }

    // Generate Bill
    public void generateBill(Scanner sc) {

        ArrayList<BillItem> cart = new ArrayList<>();

        displayProducts();

        while (true) {

            System.out.print(
                "\nEnter Product Name (or done to finish): "
            );

            String name = sc.nextLine();

            if (name.equalsIgnoreCase("done")) {
                break;
            }

            Product p = searchProduct(name);

            if (p == null) {
                System.out.println("Product Not Found!");
                continue;
            }

            System.out.println("Available Stock: " + p.getQuantity());

            int quantity = readInt(sc, "Enter Purchase Quantity: ");

            if (quantity <= 0) {
                System.out.println("Enter a valid quantity!");
                continue;
            }

            if (quantity > p.getQuantity()) {
                System.out.println("Insufficient Stock!");
                continue;
            }

            // Add item to cart
            cart.add(new BillItem(
                p.getName(), p.getPrice(), quantity
            ));

            // Deduct stock
            p.setQuantity(p.getQuantity() - quantity);

            System.out.println("Product Added to Bill!");
        }

        if (cart.isEmpty()) {
            System.out.println("No Products Selected!");
        } else {
            Bill bill = new Bill(cart);
            bill.printBill();
        }
    }

    // Read Integer
    private int readInt(Scanner sc, String message) {

        while (true) {
            System.out.print(message);

            try {
                return Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please Enter a Valid Number!");
            }
        }
    }

    // Read Double
    private double readDouble(Scanner sc, String message) {

        while (true) {
            System.out.print(message);

            try {
                double value = Double.parseDouble(sc.nextLine());

                if (Double.isFinite(value) && value > 0) {
                    return value;
                }

                System.out.println("Enter a value greater than zero!");

            } catch (NumberFormatException e) {
                System.out.println("Please Enter a Valid Price!");
            }
        }
    }
}
