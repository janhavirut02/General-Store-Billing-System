
import java.util.Scanner;

public class Execution {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        Store store = new Store();

        System.out.println("================================");
        System.out.println("     GENERAL STORE SYSTEM");
        System.out.println("================================");

        // Admin Login
        if (!store.adminLogin(sc)) {
            System.out.println("Access Denied!");
            sc.close();
            return;
        }

        int choice;

        do {

            System.out.println("\n========== ADMIN MENU ==========");
            System.out.println("1. Add Product");
            System.out.println("2. Display Products");
            System.out.println("3. Update Product");
            System.out.println("4. Delete Product");
            System.out.println("5. Generate Bill");
            System.out.println("6. Exit");

            System.out.print("Enter Your Choice: ");

            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                choice = 0;
            }

            switch (choice) {

                case 1:
                    store.addProduct(sc);
                    break;

                case 2:
                    store.displayProducts();
                    break;

                case 3:
                    store.updateProduct(sc);
                    break;

                case 4:
                    store.deleteProduct(sc);
                    break;

                case 5:
                    store.generateBill(sc);
                    break;

                case 6:
                    System.out.println("Thank You!");
                    break;

                default:
                    System.out.println("Invalid Choice!");
            }

        } while (choice != 6);

        sc.close();
    }
}
