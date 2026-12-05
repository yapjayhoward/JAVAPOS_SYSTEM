package dao;

import config.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.CartItem;

public class SaleDAO {
    public void recordSale(String receiptNo, int userId, List<CartItem> items,
                           double subtotal, double discount, double tax,
                           double grandTotal, double payment, double changeAmount) throws SQLException {
        String insertSaleSql = "INSERT INTO sales (receipt_no, user_id, subtotal, discount, tax, grand_total, payment, change_amount) " +
                               "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String insertItemSql = "INSERT INTO sale_items (sale_id, product_id, quantity, unit_price, line_total) " +
                               "VALUES (?, ?, ?, ?, ?)";
        String deductStockSql = "UPDATE products SET stock = stock - ? WHERE product_id = ? AND stock >= ?";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int saleId;
                try (PreparedStatement psSale = con.prepareStatement(insertSaleSql, Statement.RETURN_GENERATED_KEYS)) {
                    psSale.setString(1, receiptNo);
                    psSale.setInt(2, userId);
                    psSale.setDouble(3, subtotal);
                    psSale.setDouble(4, discount);
                    psSale.setDouble(5, tax);
                    psSale.setDouble(6, grandTotal);
                    psSale.setDouble(7, payment);
                    psSale.setDouble(8, changeAmount);
                    psSale.executeUpdate();

                    try (ResultSet keys = psSale.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Failed to get sale_id.");
                        saleId = keys.getInt(1);
                    }
                }

                try (PreparedStatement psItem = con.prepareStatement(insertItemSql);
                     PreparedStatement psStock = con.prepareStatement(deductStockSql)) {
                    for (CartItem item : items) {
                        psStock.setInt(1, item.getQuantity());
                        psStock.setInt(2, item.getProduct().getProductId());
                        psStock.setInt(3, item.getQuantity());
                        if (psStock.executeUpdate() == 0) {
                            throw new SQLException("Insufficient stock for: " + item.getProduct().getProductName());
                        }

                        psItem.setInt(1, saleId);
                        psItem.setInt(2, item.getProduct().getProductId());
                        psItem.setInt(3, item.getQuantity());
                        psItem.setDouble(4, item.getProduct().getPrice());
                        psItem.setDouble(5, item.getLineTotal());
                        psItem.executeUpdate();
                    }
                }
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public List<Object[]> getSalesByDate(String dateYyyyMmDd) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT s.receipt_no, u.full_name, s.subtotal, s.discount, s.tax, s.grand_total, s.sale_date " +
                     "FROM sales s JOIN users u ON s.user_id = u.user_id " +
                     "WHERE DATE(s.sale_date) = ? ORDER BY s.sale_date DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, dateYyyyMmDd);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getString("receipt_no"),
                        rs.getString("full_name"),
                        rs.getDouble("subtotal"),
                        rs.getDouble("discount"),
                        rs.getDouble("tax"),
                        rs.getDouble("grand_total"),
                        rs.getTimestamp("sale_date")
                    });
                }
            }
        }
        return rows;
    }
}
