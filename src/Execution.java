import java.util.Scanner;

public class Execution {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        Store store = new Store();

        while (true) {

            System.out.println("\n========== " + store.getStoreName().toUpperCase() + " ==========");
            System.out.println("1. Admin Section");
            System.out.println("2. Generate Customer Bill (Multi-Product)");
            System.out.println("3. Display Available Products");
            System.out.println("4. View Store Details");
            System.out.println("Q. Exit");

            System.out.println("Enter Your Choice:");

            if (!sc.hasNextLine()) {
                System.out.println("Input ended. Exiting General Store Billing System.");
                sc.close();
                return;
            }

            String choice = sc.nextLine().trim().toUpperCase();

            switch (choice) {

                case "1":
                    if (store.authenticateAdmin(sc)) {
                        runAdminMenu(sc, store);
                    }
                    break;

                case "2":
                    store.generateBill(sc);
                    break;

                case "3":
                    store.displayProducts();
                    break;

                case "4":
                    store.displayStoreDetails();
                    break;

                case "Q":
                    System.out.println("Thank You!");
                    System.out.println("Exiting " + store.getStoreName() + " Billing System.");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid Choice! Try Again.");
            }
        }
    }

    private static void runAdminMenu(Scanner sc, Store store) {

        while (true) {

            System.out.println("\n---------- ADMIN SECTION (" + store.getStoreName() + ") ----------");
            System.out.println("1. Add Product / Restock");
            System.out.println("2. Update Product Price / Stock");
            System.out.println("3. Find Product");
            System.out.println("4. Remove Product");
            System.out.println("5. Display Products");
            System.out.println("6. View Store Details");
            System.out.println("7. Update Store Details");
            System.out.println("8. View Sales & Bill History");
            System.out.println("9. View Bill Receipt");
            System.out.println("B. Back to Main Menu");

            System.out.println("Enter Admin Choice:");

            if (!sc.hasNextLine()) {
                return;
            }

            String choice = sc.nextLine().trim().toUpperCase();

            switch (choice) {

                case "1":
                    store.addProduct(sc);
                    break;

                case "2":
                    store.updateProduct(sc);
                    break;

                case "3":
                    store.findProduct(sc);
                    break;

                case "4":
                    store.removeProduct(sc);
                    break;

                case "5":
                    store.displayProducts();
                    break;

                case "6":
                    store.displayStoreDetails();
                    break;

                case "7":
                    store.updateStoreDetails(sc);
                    break;

                case "8":
                    store.displayBillHistory();
                    break;

                case "9":
                    store.viewBillReceipt(sc);
                    break;

                case "B":
                    System.out.println("Returning to Main Menu...");
                    return;

                default:
                    System.out.println("Invalid Admin Choice! Try Again.");
            }
        }
    }
}
