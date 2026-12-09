import java.math.BigDecimal;
import java.math.RoundingMode;

public class BillItem {

    private final Product product;
    private final double unitPrice;
    private int quantity;

    public BillItem(Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null.");
        }
        setQuantity(quantity);
        this.product = product;
        this.unitPrice = product.getPrice();
    }

    public Product getProduct() {
        return product;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Bill item quantity must be positive.");
        }
        this.quantity = quantity;
    }

    // Calculate subtotal using unit price at the time of billing, rounded to 2 decimals
    public double getSubtotal() {
        return BigDecimal.valueOf(unitPrice)
                .multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    @Override
    public String toString() {
        return String.format("%s x %d = Rs. %.2f",
                product.getProductName(),
                quantity,
                getSubtotal());
    }
}
