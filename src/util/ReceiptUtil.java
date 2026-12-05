package util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import model.CartItem;

public final class ReceiptUtil {
    private ReceiptUtil() {}

    public static String generateReceiptNo() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        return "RCP-" + LocalDateTime.now().format(fmt);
    }

    public static String formatReceipt(String receiptNo, int userId, List<CartItem> items,
                                       double subtotal, double discount, double tax,
                                       double grandTotal, double payment, double change) {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("            JAVAPOS RECEIPT             \n");
        sb.append("========================================\n");
        sb.append("Receipt No : ").append(receiptNo).append("\n");
        sb.append("Date       : ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        sb.append("Cashier ID : ").append(userId).append("\n");
        sb.append("----------------------------------------\n");
        for (CartItem item : items) {
            sb.append(String.format("%-18s %2dx %7.2f = %8.2f\n",
                item.getProduct().getProductName(),
                item.getQuantity(),
                item.getProduct().getPrice(),
                item.getLineTotal()));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("Subtotal    : %25.2f\n", subtotal));
        sb.append(String.format("Discount    : %25.2f\n", discount));
        sb.append(String.format("Tax         : %25.2f\n", tax));
        sb.append(String.format("GRAND TOTAL : %25.2f\n", grandTotal));
        sb.append(String.format("Payment     : %25.2f\n", payment));
        sb.append(String.format("Change      : %25.2f\n", change));
        sb.append("========================================\n");
        sb.append("       Thank you for your purchase!     \n");
        return sb.toString();
    }
}
