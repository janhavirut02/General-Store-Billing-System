
import java.util.ArrayList;

public class Bill {

    private ArrayList<BillItem> items;

    public Bill(ArrayList<BillItem> items) {
        this.items = items;
    }

    public void printBill() {

        double total = 0;

        System.out.println("\n========== CUSTOMER BILL ==========");
        System.out.println("Product\tPrice\tQty\tAmount");

        for (BillItem item : items) {
            item.displayItem();
            total = total + item.getAmount();
        }

        System.out.println("-----------------------------------");
        System.out.println("Grand Total: Rs. " + total);
        System.out.println("Thank You! Visit Again.");
    }
}
