import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Scanner;

public class Store {

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PIN = "1234";

    private enum BillOutcome {
        COMPLETED,
        CANCELLED_OR_EMPTY,
        EOF
    }

    // Demo store details (editable from Admin Section)
    private String storeName = "Sunrise General Store";
    private String storeTagline = "Daily Essentials, Groceries & Household Goods";
    private String storeAddress = "Shop No. 12, MG Road, Bengaluru - 560001";
    private String storePhone = "+91-9876543210";
    private String storeEmail = "contact@sunrisestore.example";
    private String gstNumber = "29ABCDE1234F1Z5";
    private String openingHours = "08:00 AM - 10:00 PM (Mon - Sun)";

    // Inventory and billing history
    private final ArrayList<Product> products = new ArrayList<>();
    private final ArrayList<Bill> billHistory = new ArrayList<>();
    private int nextBillNumber = 1001;

    public Store() {
        loadDemoProducts();
    }

    private void loadDemoProducts() {
        products.add(new Product("Milk", 30, 30.00));
        products.add(new Product("Bread", 25, 40.00));
        products.add(new Product("Rice", 50, 65.00));
        products.add(new Product("Sugar", 40, 48.00));
        products.add(new Product("Cooking Oil", 20, 145.00));
        products.add(new Product("Tea Powder", 15, 120.00));
    }

    public String getStoreName() {
        return storeName;
    }

    // Read non-empty name (returns null on EOF)
    private String readName(Scanner sc, String message) {
        while (true) {
            System.out.println(message);
            if (!sc.hasNextLine()) {
                return null;
            }
            String name = sc.nextLine().trim();
            if (!name.isEmpty()) {
                return name;
            }
            System.out.println("Name cannot be empty!");
        }
    }

    // Read positive integer (returns -1 on EOF)
    private int readPositiveInt(Scanner sc, String message) {
        while (true) {
            System.out.println(message);
            if (!sc.hasNextLine()) {
                return -1;
            }
            String value = sc.nextLine().trim();
            try {
                int number = Integer.parseInt(value);
                if (number > 0) {
                    return number;
                }
                System.out.println("Enter a positive number!");
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid whole number!");
            }
        }
    }

    // Read purchase quantity (returns > 0, 0 if cancelled/back, or -1 on EOF)
    private int readPurchaseQuantity(Scanner sc, String message) {
        while (true) {
            System.out.println(message);
            if (!sc.hasNextLine()) {
                return -1;
            }
            String value = sc.nextLine().trim();
            if (value.equalsIgnoreCase("cancel") || value.equalsIgnoreCase("back")) {
                return 0;
            }
            try {
                int number = Integer.parseInt(value);
                if (number > 0) {
                    return number;
                }
                System.out.println("Enter a positive number (or 'cancel' to skip)!");
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid whole number (or 'cancel' to skip)!");
            }
        }
    }

    // Read non-negative integer (returns -1 on EOF)
    private int readNonNegativeInt(Scanner sc, String message) {
        while (true) {
            System.out.println(message);
            if (!sc.hasNextLine()) {
                return -1;
            }
            String value = sc.nextLine().trim();
            try {
                int number = Integer.parseInt(value);
                if (number >= 0) {
                    return number;
                }
                System.out.println("Quantity cannot be negative!");
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid whole number!");
            }
        }
    }

    // Read positive price >= 0.01 (returns -1 on EOF)
    private double readPositiveDouble(Scanner sc, String message) {
        while (true) {
            System.out.println(message);
            if (!sc.hasNextLine()) {
                return -1;
            }
            String value = sc.nextLine().trim();
            if (!value.matches("^[+]?(\\d+(\\.\\d*)?|\\.\\d+)$")) {
                System.out.println("Enter a valid positive price!");
                continue;
            }
            try {
                double number = Double.parseDouble(value);
                if (number >= 0.01 && Double.isFinite(number)) {
                    return BigDecimal.valueOf(number)
                            .setScale(2, RoundingMode.HALF_UP)
                            .doubleValue();
                }
                System.out.println("Enter a valid price (minimum Rs. 0.01)!");
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid price!");
            }
        }
    }

    // Read optional updated field (Enter keeps current value; returns null on EOF)
    private String readOptionalUpdate(Scanner sc, String label, String currentValue) {
        System.out.println(label + " [" + currentValue + "]:");
        if (!sc.hasNextLine()) {
            return null;
        }
        String input = sc.nextLine().trim();
        return input.isEmpty() ? currentValue : input;
    }

    // Search product by name (case-insensitive)
    private Product searchProduct(String name) {
        if (name == null) {
            return null;
        }
        String trimmedName = name.trim();
        for (Product p : products) {
            if (p.getProductName() != null
                    && p.getProductName().equalsIgnoreCase(trimmedName)) {
                return p;
            }
        }
        return null;
    }

    // Restore reserved stock if billing is cancelled or input ends unexpectedly
    private void restoreBillStock(ArrayList<BillItem> billItems) {
        for (BillItem item : billItems) {
            Product p = item.getProduct();
            p.setQuantity(p.getQuantity() + item.getQuantity());
        }
    }

    // Admin authentication with demo credentials shown clearly
    public boolean authenticateAdmin(Scanner sc) {
        System.out.println("\n---------- ADMIN LOGIN ----------");
        System.out.println("Demo Credentials -> Username: " + ADMIN_USERNAME
                + " | PIN: " + ADMIN_PIN);
        System.out.println("(Type 'back' as username to return to Main Menu)");

        for (int attempt = 1; attempt <= 3; attempt++) {
            System.out.println("Enter Admin Username:");
            if (!sc.hasNextLine()) {
                return false;
            }
            String username = sc.nextLine().trim();
            if (username.equalsIgnoreCase("back")) {
                return false;
            }

            System.out.println("Enter Admin PIN:");
            if (!sc.hasNextLine()) {
                return false;
            }
            String pin = sc.nextLine().trim();

            if (ADMIN_USERNAME.equalsIgnoreCase(username) && ADMIN_PIN.equals(pin)) {
                System.out.println("Admin Login Successful! Welcome to " + storeName + ".");
                return true;
            }

            System.out.println("Invalid credentials! Attempts remaining: " + (3 - attempt));
        }

        System.out.println("Too many failed attempts. Returning to Main Menu.");
        return false;
    }

    // View demo store details
    public void displayStoreDetails() {
        System.out.println("\n========== STORE DETAILS ==========");
        System.out.println("Store Name     : " + storeName);
        System.out.println("Tagline        : " + storeTagline);
        System.out.println("Address        : " + storeAddress);
        System.out.println("Phone          : " + storePhone);
        System.out.println("Email          : " + storeEmail);
        System.out.println("GSTIN          : " + gstNumber);
        System.out.println("Opening Hours  : " + openingHours);
        System.out.println("Products Listed: " + products.size());
        System.out.println("Bills Generated: " + billHistory.size());
        System.out.println("===================================");
    }

    // Admin: Update store details
    public void updateStoreDetails(Scanner sc) {
        System.out.println("\n----- UPDATE STORE DETAILS -----");
        System.out.println("Press Enter to keep the current value.");

        String newName = readOptionalUpdate(sc, "Store Name", storeName);
        if (newName == null) return;
        String newTagline = readOptionalUpdate(sc, "Tagline", storeTagline);
        if (newTagline == null) return;
        String newAddress = readOptionalUpdate(sc, "Address", storeAddress);
        if (newAddress == null) return;
        String newPhone = readOptionalUpdate(sc, "Phone", storePhone);
        if (newPhone == null) return;
        String newEmail = readOptionalUpdate(sc, "Email", storeEmail);
        if (newEmail == null) return;
        String newGst = readOptionalUpdate(sc, "GSTIN", gstNumber);
        if (newGst == null) return;
        String newHours = readOptionalUpdate(sc, "Opening Hours", openingHours);
        if (newHours == null) return;

        storeName = newName;
        storeTagline = newTagline;
        storeAddress = newAddress;
        storePhone = newPhone;
        storeEmail = newEmail;
        gstNumber = newGst;
        openingHours = newHours;

        System.out.println("Store Details Updated Successfully!");
    }

    // Admin: Add Product / Restock
    public void addProduct(Scanner sc) {
        System.out.println("\n----- ADD PRODUCT -----");

        String name = readName(sc, "Enter Product Name:");
        if (name == null) {
            return;
        }

        if (name.equalsIgnoreCase("done")
                || name.equalsIgnoreCase("cancel")
                || name.equalsIgnoreCase("view")
                || name.equalsIgnoreCase("remove")) {
            System.out.println("'" + name + "' is reserved for billing commands.");
            return;
        }

        Product existing = searchProduct(name);

        if (existing != null) {
            System.out.println("Product already exists!");
            System.out.println("Available Quantity: " + existing.getQuantity());
            System.out.printf("Current Price: Rs. %.2f%n", existing.getPrice());

            while (true) {
                System.out.println("1. Add More Stock");
                System.out.println("2. Cancel");

                if (!sc.hasNextLine()) {
                    return;
                }

                String choice = sc.nextLine().trim();

                if (choice.equals("1")) {
                    int extra = readPositiveInt(sc, "Enter Additional Quantity:");
                    if (extra <= 0) {
                        return;
                    }
                    if (extra > Integer.MAX_VALUE - existing.getQuantity()) {
                        System.out.println("Cannot add stock: total quantity exceeds maximum limit ("
                                + Integer.MAX_VALUE + ").");
                        return;
                    }
                    existing.setQuantity(existing.getQuantity() + extra);
                    System.out.println("Stock Updated Successfully!");
                    return;
                } else if (choice.equals("2")) {
                    System.out.println("Operation Cancelled!");
                    return;
                } else {
                    System.out.println("Invalid Choice! Enter 1 or 2.");
                }
            }
        }

        int quantity = readPositiveInt(sc, "Enter Quantity:");
        if (quantity <= 0) {
            return;
        }

        double price = readPositiveDouble(sc, "Enter Price:");
        if (price <= 0) {
            return;
        }

        if (!Double.isFinite(quantity * price)) {
            System.out.println("Total value (quantity * price) is too large!");
            return;
        }

        products.add(new Product(name, quantity, price));
        System.out.println("Product Added Successfully!");
    }

    // Admin: Update product quantity or price
    public void updateProduct(Scanner sc) {
        System.out.println("\n----- UPDATE PRODUCT -----");

        if (products.isEmpty()) {
            System.out.println("No Products Available!");
            return;
        }

        displayProducts();
        String input = readName(sc, "Enter Product Name or No.:");
        if (input == null) {
            return;
        }

        Product p = resolveProductSelection(input);
        if (p == null) {
            System.out.println("Product Not Found!");
            return;
        }

        System.out.println("\nCurrent Details:");
        System.out.println(p);

        while (true) {
            System.out.println("\n1. Update Quantity");
            System.out.println("2. Update Price");
            System.out.println("3. Cancel");
            System.out.println("Enter Your Choice:");

            if (!sc.hasNextLine()) {
                return;
            }
            String choice = sc.nextLine().trim();

            if (choice.equals("1")) {
                int newQty = readNonNegativeInt(sc, "Enter New Quantity:");
                if (newQty < 0) {
                    return;
                }
                if (!Double.isFinite(newQty * p.getPrice())) {
                    System.out.println("Total value (quantity * price) is too large!");
                    return;
                }
                p.setQuantity(newQty);
                System.out.println("Quantity Updated Successfully!");
                return;
            } else if (choice.equals("2")) {
                double newPrice = readPositiveDouble(sc, "Enter New Price:");
                if (newPrice <= 0) {
                    return;
                }
                if (!Double.isFinite(p.getQuantity() * newPrice)) {
                    System.out.println("Total value (quantity * price) is too large!");
                    return;
                }
                p.setPrice(newPrice);
                System.out.println("Price Updated Successfully!");
                return;
            } else if (choice.equals("3")) {
                System.out.println("Update Cancelled!");
                return;
            } else {
                System.out.println("Invalid Choice! Enter 1, 2, or 3.");
            }
        }
    }

    // Find Product (supports name or item number)
    public void findProduct(Scanner sc) {
        System.out.println("\n----- FIND PRODUCT -----");

        if (products.isEmpty()) {
            System.out.println("No Products Available!");
            return;
        }

        String input = readName(sc, "Enter Product Name or No.:");
        if (input == null) {
            return;
        }

        Product p = resolveProductSelection(input);
        if (p != null) {
            System.out.println("\nProduct Found!");
            System.out.println(p);
        } else {
            System.out.println("Product Not Found!");
        }
    }

    // Admin: Remove Product (supports name or item number)
    public void removeProduct(Scanner sc) {
        System.out.println("\n----- REMOVE PRODUCT -----");

        if (products.isEmpty()) {
            System.out.println("No Products Available!");
            return;
        }

        displayProducts();
        String input = readName(sc, "Enter Product Name or No.:");
        if (input == null) {
            return;
        }

        Product p = resolveProductSelection(input);
        if (p != null) {
            products.remove(p);
            System.out.println("Product Removed Successfully!");
        } else {
            System.out.println("Product Not Found!");
        }
    }

    // Display Products (numbered for quick reference)
    public void displayProducts() {
        System.out.println("\n----- AVAILABLE PRODUCTS (" + storeName + ") -----");

        if (products.isEmpty()) {
            System.out.println("No Products Available!");
            return;
        }

        int nameWidth = 20;
        for (Product p : products) {
            nameWidth = Math.max(nameWidth, p.getProductName().length() + 2);
        }

        int totalWidth = 5 + nameWidth + 1 + 12 + 1 + 15;
        String singleLine = "-".repeat(totalWidth);

        System.out.printf("%-4s %-" + nameWidth + "s %-12s %-15s%n",
                "No.", "Product", "Quantity", "Price");
        System.out.println(singleLine);

        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            System.out.printf("%-4d %-" + nameWidth + "s %-12d Rs. %-10.2f%n",
                    (i + 1),
                    p.getProductName(),
                    p.getQuantity(),
                    p.getPrice());
        }
    }

    private boolean hasAnyAvailableStock() {
        for (Product p : products) {
            if (p.getQuantity() > 0) {
                return true;
            }
        }
        return false;
    }

    // Resolve product input by exact name first, then by 1-based item number
    private Product resolveProductSelection(String input) {
        Product byName = searchProduct(input);
        if (byName != null) {
            return byName;
        }
        try {
            int index = Integer.parseInt(input);
            if (index >= 1 && index <= products.size()) {
                return products.get(index - 1);
            }
        } catch (NumberFormatException ignored) {
            // Not a numeric index; handled as product not found
        }
        return null;
    }

    // Generate one or more multi-product customer bills
    public void generateBill(Scanner sc) {
        while (true) {
            if (products.isEmpty()) {
                System.out.println("No Products Available!");
                return;
            }

            if (!hasAnyAvailableStock()) {
                System.out.println("All Products are Out of Stock!");
                return;
            }

            BillOutcome outcome = generateSingleBill(sc);
            if (outcome != BillOutcome.COMPLETED) {
                return;
            }

            if (!hasAnyAvailableStock()) {
                System.out.println("\nAll remaining stock is now sold out.");
                return;
            }

            while (true) {
                System.out.println("\nDo you want to generate another bill? (Y/N):");
                if (!sc.hasNextLine()) {
                    return;
                }
                String again = sc.nextLine().trim();
                if (again.equalsIgnoreCase("Y") || again.equalsIgnoreCase("YES")) {
                    break;
                } else if (again.equalsIgnoreCase("N") || again.equalsIgnoreCase("NO")) {
                    return;
                } else {
                    System.out.println("Please enter Y or N.");
                }
            }
        }
    }

    private BillOutcome generateSingleBill(Scanner sc) {
        ArrayList<BillItem> billItems = new ArrayList<>();

        System.out.println("\n========== GENERATE MULTI-PRODUCT BILL ==========");
        displayProducts();

        System.out.println("\nEnter Customer Name (press Enter for Walk-in Customer):");
        if (!sc.hasNextLine()) {
            return BillOutcome.EOF;
        }
        String customerName = sc.nextLine().trim();

        while (true) {
            System.out.println("\nEnter Product Name or No. (comma-separated for multiple, 'view', 'remove', 'done', 'cancel'):");

            if (!sc.hasNextLine()) {
                restoreBillStock(billItems);
                System.out.println("Input ended. Billing cancelled.");
                return BillOutcome.EOF;
            }

            String input = sc.nextLine().trim();

            if (input.equalsIgnoreCase("done")) {
                break;
            }

            if (input.equalsIgnoreCase("cancel")) {
                restoreBillStock(billItems);
                System.out.println("Billing Cancelled! Reserved stock restored.");
                return BillOutcome.CANCELLED_OR_EMPTY;
            }

            if (input.equalsIgnoreCase("view")) {
                displayCurrentBillCart(billItems);
                continue;
            }

            if (input.equalsIgnoreCase("remove")) {
                if (!removeItemFromBill(sc, billItems)) {
                    restoreBillStock(billItems);
                    System.out.println("Input ended. Billing cancelled.");
                    return BillOutcome.EOF;
                }
                continue;
            }

            if (input.isEmpty()) {
                System.out.println("Product name or number cannot be empty!");
                continue;
            }

            Product singleProduct = resolveProductSelection(input);
            if (singleProduct != null) {
                if (!addProductToBill(sc, billItems, singleProduct)) {
                    restoreBillStock(billItems);
                    System.out.println("Input ended. Billing cancelled.");
                    return BillOutcome.EOF;
                }
                continue;
            }

            if (input.contains(",")) {
                String[] tokens = input.split(",");
                for (String token : tokens) {
                    String itemInput = token.trim();
                    if (itemInput.isEmpty()) {
                        continue;
                    }
                    Product p = resolveProductSelection(itemInput);
                    if (p == null) {
                        System.out.println("Product Not Found: '" + itemInput + "'");
                        continue;
                    }
                    if (!addProductToBill(sc, billItems, p)) {
                        restoreBillStock(billItems);
                        System.out.println("Input ended. Billing cancelled.");
                        return BillOutcome.EOF;
                    }
                }
                continue;
            }

            System.out.println("Product Not Found!");
        }

        if (billItems.isEmpty()) {
            System.out.println("No Products Purchased!");
            return BillOutcome.CANCELLED_OR_EMPTY;
        }

        String billNo = "BILL-" + (nextBillNumber++);
        Bill bill = new Bill(billNo, customerName, billItems);
        billHistory.add(bill);
        bill.printBill(storeName, storeAddress, storePhone, gstNumber);
        return BillOutcome.COMPLETED;
    }

    // Add a selected product to the active bill (returns false only on EOF)
    private boolean addProductToBill(Scanner sc, ArrayList<BillItem> billItems, Product p) {
        System.out.println("Selected: " + p.getProductName()
                + " | Price: Rs. " + String.format("%.2f", p.getPrice())
                + " | Available Quantity: " + p.getQuantity());

        if (p.getQuantity() == 0) {
            System.out.println("Product is Out of Stock!");
            return true;
        }

        while (true) {
            int quantity = readPurchaseQuantity(sc,
                    "Enter Purchase Quantity for " + p.getProductName() + " (or 'cancel' to skip):");
            if (quantity < 0) {
                return false;
            }
            if (quantity == 0) {
                System.out.println("Skipped " + p.getProductName() + ".");
                return true;
            }
            if (quantity > p.getQuantity()) {
                System.out.println("Insufficient Stock! Available Quantity: " + p.getQuantity());
                continue;
            }

            double addedSubtotal = quantity * p.getPrice();
            if (!Double.isFinite(addedSubtotal)) {
                System.out.println("Subtotal is too large to calculate!");
                return true;
            }

            BillItem existingItem = null;
            for (BillItem item : billItems) {
                if (item.getProduct() == p) {
                    existingItem = item;
                    break;
                }
            }

            BillItem targetItem;
            if (existingItem != null) {
                existingItem.setQuantity(existingItem.getQuantity() + quantity);
                targetItem = existingItem;
            } else {
                targetItem = new BillItem(p, quantity);
                billItems.add(targetItem);
            }

            p.setQuantity(p.getQuantity() - quantity);

            BigDecimal runningTotal = BigDecimal.ZERO;
            for (BillItem item : billItems) {
                runningTotal = runningTotal.add(BigDecimal.valueOf(item.getSubtotal()));
            }

            System.out.println("Product Added to Bill Successfully!");
            System.out.printf("Item Subtotal: Rs. %.2f | Products in Bill: %d | Running Total: Rs. %.2f%n",
                    targetItem.getSubtotal(), billItems.size(),
                    runningTotal.setScale(2, RoundingMode.HALF_UP).doubleValue());
            return true;
        }
    }

    private void displayCurrentBillCart(ArrayList<BillItem> billItems) {
        System.out.println("\n----- CURRENT BILL CART -----");
        if (billItems.isEmpty()) {
            System.out.println("Bill cart is empty.");
            return;
        }

        BigDecimal runningTotal = BigDecimal.ZERO;
        for (int i = 0; i < billItems.size(); i++) {
            BillItem item = billItems.get(i);
            runningTotal = runningTotal.add(BigDecimal.valueOf(item.getSubtotal()));
            System.out.printf("%d. %-20s x %-4d @ Rs. %-8.2f = Rs. %.2f%n",
                    (i + 1),
                    item.getProduct().getProductName(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getSubtotal());
        }
        System.out.printf("Running Total: Rs. %.2f%n",
                runningTotal.setScale(2, RoundingMode.HALF_UP).doubleValue());
    }

    // Remove an item from the active bill and restore stock (returns false only on EOF)
    private boolean removeItemFromBill(Scanner sc, ArrayList<BillItem> billItems) {
        if (billItems.isEmpty()) {
            System.out.println("Bill cart is empty.");
            return true;
        }

        displayCurrentBillCart(billItems);
        System.out.println("Enter item No. or Product Name to remove (or 'cancel' to keep all):");
        if (!sc.hasNextLine()) {
            return false;
        }

        String choice = sc.nextLine().trim();
        if (choice.isEmpty() || choice.equalsIgnoreCase("cancel") || choice.equalsIgnoreCase("back")) {
            return true;
        }

        BillItem toRemove = null;
        try {
            int idx = Integer.parseInt(choice);
            if (idx >= 1 && idx <= billItems.size()) {
                toRemove = billItems.get(idx - 1);
            }
        } catch (NumberFormatException ignored) {
            for (BillItem item : billItems) {
                if (item.getProduct().getProductName().equalsIgnoreCase(choice)) {
                    toRemove = item;
                    break;
                }
            }
        }

        if (toRemove == null) {
            System.out.println("Item not found in current bill!");
            return true;
        }

        Product p = toRemove.getProduct();
        p.setQuantity(p.getQuantity() + toRemove.getQuantity());
        billItems.remove(toRemove);
        System.out.println("Removed " + p.getProductName() + " from bill and restored stock.");
        return true;
    }

    // Admin: View all generated bills and total sales
    public void displayBillHistory() {
        System.out.println("\n========== SALES & BILL HISTORY ==========");

        if (billHistory.isEmpty()) {
            System.out.println("No Bills Generated Yet!");
            return;
        }

        int customerWidth = 20;
        for (Bill bill : billHistory) {
            customerWidth = Math.max(customerWidth, bill.getCustomerName().length() + 2);
        }

        int totalWidth = 12 + 1 + 21 + 1 + customerWidth + 1 + 8 + 1 + 12;
        String doubleLine = "=".repeat(totalWidth);
        String singleLine = "-".repeat(totalWidth);
        String rowFmt = "%-12s %-21s %-" + customerWidth + "s %-8d %12.2f%n";

        System.out.printf("%-12s %-21s %-" + customerWidth + "s %-8s %12s%n",
                "Bill No", "Date & Time", "Customer", "Items", "Total (Rs.)");
        System.out.println(singleLine);

        BigDecimal totalSales = BigDecimal.ZERO;
        for (Bill bill : billHistory) {
            double total = bill.getGrandTotal();
            totalSales = totalSales.add(BigDecimal.valueOf(total));
            System.out.printf(rowFmt,
                    bill.getBillNumber(),
                    bill.getFormattedDate(),
                    bill.getCustomerName(),
                    bill.getItems().size(),
                    total);
        }

        System.out.println(singleLine);
        System.out.printf("Total Bills: %d | Total Revenue: Rs. %.2f%n",
                billHistory.size(), totalSales.setScale(2, RoundingMode.HALF_UP).doubleValue());
        System.out.println(doubleLine);
    }

    // Admin: View or reprint a specific past bill by Bill No
    public void viewBillReceipt(Scanner sc) {
        System.out.println("\n----- VIEW BILL RECEIPT -----");

        if (billHistory.isEmpty()) {
            System.out.println("No Bills Generated Yet!");
            return;
        }

        String input = readName(sc, "Enter Bill No (e.g. BILL-1001 or 1001):");
        if (input == null) {
            return;
        }

        String normalized = input.toUpperCase().startsWith("BILL-")
                ? input.toUpperCase()
                : "BILL-" + input;

        for (Bill bill : billHistory) {
            if (bill.getBillNumber().equalsIgnoreCase(input)
                    || bill.getBillNumber().equalsIgnoreCase(normalized)) {
                bill.printBill(storeName, storeAddress, storePhone, gstNumber);
                return;
            }
        }

        System.out.println("Bill Not Found!");
    }
}
