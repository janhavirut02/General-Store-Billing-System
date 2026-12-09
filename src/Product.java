

public class Product {

    private String productName;
    private int quantity;
    private double price;

    // Default constructor
    public Product() {
        this.productName = "";
    }

    // Parameterized constructor
    public Product(String productName, int quantity, double price) {
        setProductName(productName);
        setQuantity(quantity);
        setPrice(price);
    }

    // Getters and Setters
    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        if (productName == null || productName.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }
        this.productName = productName.trim();
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (price <= 0 || !Double.isFinite(price)) {
            throw new IllegalArgumentException("Price must be a valid positive number.");
        }
        this.price = price;
    }

    // Display product details
    @Override
    public String toString() {
        return String.format(
                "Product Name: %s%nQuantity: %d%nPrice: Rs. %.2f",
                productName, quantity, price);
    }
}