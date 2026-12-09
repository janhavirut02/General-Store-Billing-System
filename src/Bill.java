import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Bill {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");

    private final String billNumber;
    private final String customerName;
    private final LocalDateTime createdAt;
    private final List<BillItem> items;

    public Bill(String billNumber, String customerName, List<BillItem> items) {
        if (billNumber == null || billNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Bill number cannot be empty.");
        }
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Bill must contain at least one item.");
        }
        this.billNumber = billNumber.trim();
        this.customerName = (customerName == null || customerName.trim().isEmpty())
                ? "Walk-in Customer"
                : customerName.trim();
        this.createdAt = LocalDateTime.now();
        this.items = new ArrayList<>(items);
    }

    public String getBillNumber() {
        return billNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getFormattedDate() {
        return createdAt.format(DATE_FORMAT);
    }

    public List<BillItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public int getTotalUnits() {
        int totalUnits = 0;
        for (BillItem item : items) {
            totalUnits += item.getQuantity();
        }
        return totalUnits;
    }

    public double getGrandTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (BillItem item : items) {
            total = total.add(BigDecimal.valueOf(item.getSubtotal()));
        }
        return total.setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    // Print formatted multi-product customer bill with store header
    public void printBill(String storeName, String storeAddress, String storePhone, String gstNumber) {
        String contactLine = "Phone: " + storePhone + " | GSTIN: " + gstNumber;
        String grandTotalStr = String.format("Rs. %.2f", getGrandTotal());

        int nameWidth = 18;
        for (BillItem item : items) {
            nameWidth = Math.max(nameWidth, item.getProduct().getProductName().length() + 2);
        }

        int totalColWidth = Math.max(12, grandTotalStr.length());
        int fixedColsWidth = 1 + 8 + 1 + 10 + 1 + totalColWidth;
        int minHeaderWidth = Math.max(
                storeName.length() + 4,
                Math.max(storeAddress.length() + 4, contactLine.length() + 4));

        if (nameWidth + fixedColsWidth < minHeaderWidth) {
            nameWidth = minHeaderWidth - fixedColsWidth;
        }

        int totalWidth = nameWidth + fixedColsWidth;
        String doubleLine = "=".repeat(totalWidth);
        String singleLine = "-".repeat(totalWidth);
        String headerFormat = "%-" + nameWidth + "s %8s %10s %" + totalColWidth + "s%n";
        String rowFormat = "%-" + nameWidth + "s %8d %10.2f %" + totalColWidth + ".2f%n";

        System.out.println("\n");
        System.out.println(doubleLine);
        System.out.println(centerText(storeName.toUpperCase(), totalWidth));
        System.out.println(centerText(storeAddress, totalWidth));
        System.out.println(centerText(contactLine, totalWidth));
        System.out.println(singleLine);
        System.out.println(centerText("CUSTOMER BILL", totalWidth));
        System.out.println(singleLine);
        System.out.printf("Bill No  : %s%n", billNumber);
        System.out.printf("Date     : %s%n", getFormattedDate());
        System.out.printf("Customer : %s%n", customerName);
        System.out.println(singleLine);

        System.out.printf(headerFormat, "Product", "Qty", "Price", "Total");
        System.out.println(singleLine);

        for (BillItem item : items) {
            System.out.printf(rowFormat,
                    item.getProduct().getProductName(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getSubtotal());
        }

        System.out.println(singleLine);
        System.out.printf("Items: %d (%d units)%n", items.size(), getTotalUnits());
        int labelWidth = totalWidth - totalColWidth - 1;
        System.out.printf("%-" + labelWidth + "s %" + totalColWidth + "s%n",
                "Grand Total:", grandTotalStr);
        System.out.println(doubleLine);
        System.out.println(centerText("THANK YOU! VISIT AGAIN!", totalWidth));
        System.out.println(doubleLine);
    }

    private static String centerText(String text, int width) {
        if (text == null) {
            return "";
        }
        if (text.length() >= width) {
            return text;
        }
        int leftPadding = (width - text.length()) / 2;
        return " ".repeat(leftPadding) + text;
    }
}
