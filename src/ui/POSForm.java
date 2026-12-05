package ui;

import dao.ProductDAO;
import dao.SaleDAO;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.CartItem;
import model.Product;
import util.ReceiptUtil;

public class POSForm extends JFrame {
    private final int userId;
    private final ProductDAO productDAO = new ProductDAO();
    private final SaleDAO saleDAO = new SaleDAO();
    private final List<CartItem> cart = new ArrayList<>();

    private JTextField txtSearch, txtQty, txtDiscount, txtTax, txtPayment;
    private JLabel lblSubtotal, lblGrandTotal, lblChange;
    private JTable tblProducts, tblCart;
    private DefaultTableModel productModel, cartModel;

    public POSForm(int userId) {
        this.userId = userId;
        initComponents();
        loadProducts("");
    }

    private void initComponents() {
        setTitle("JavaPOS - Point of Sale");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(950, 540);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2, 10, 10));

        // Left Panel: Product Selection
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setBorder(BorderFactory.createTitledBorder("Products"));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtSearch = new JTextField(15);
        JButton btnSearch = new JButton("Search");
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        leftPanel.add(searchPanel, BorderLayout.NORTH);

        productModel = new DefaultTableModel(new String[]{"ID", "Barcode", "Name", "Price", "Stock"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblProducts = new JTable(productModel);
        leftPanel.add(new JScrollPane(tblProducts), BorderLayout.CENTER);

        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        txtQty = new JTextField("1", 5);
        JButton btnAddToCart = new JButton("Add to Cart");
        addPanel.add(new JLabel("Qty:"));
        addPanel.add(txtQty);
        addPanel.add(btnAddToCart);
        leftPanel.add(addPanel, BorderLayout.SOUTH);

        // Right Panel: Cart & Checkout
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Cart & Checkout"));

        cartModel = new DefaultTableModel(new String[]{"Product", "Price", "Qty", "Line Total"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCart = new JTable(cartModel);
        rightPanel.add(new JScrollPane(tblCart), BorderLayout.CENTER);

        JPanel checkoutPanel = new JPanel(new GridLayout(7, 2, 5, 5));
        lblSubtotal = new JLabel("0.00");
        txtDiscount = new JTextField("0.00");
        txtTax = new JTextField("0.00");
        lblGrandTotal = new JLabel("0.00");
        lblGrandTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
        txtPayment = new JTextField("0.00");
        lblChange = new JLabel("0.00");

        JButton btnRemove = new JButton("Remove Item");
        JButton btnCheckout = new JButton("Checkout");

        checkoutPanel.add(new JLabel("Subtotal:")); checkoutPanel.add(lblSubtotal);
        checkoutPanel.add(new JLabel("Discount:")); checkoutPanel.add(txtDiscount);
        checkoutPanel.add(new JLabel("Tax:")); checkoutPanel.add(txtTax);
        checkoutPanel.add(new JLabel("Grand Total:")); checkoutPanel.add(lblGrandTotal);
        checkoutPanel.add(new JLabel("Payment:")); checkoutPanel.add(txtPayment);
        checkoutPanel.add(new JLabel("Change:")); checkoutPanel.add(lblChange);
        checkoutPanel.add(btnRemove); checkoutPanel.add(btnCheckout);

        rightPanel.add(checkoutPanel, BorderLayout.SOUTH);

        add(leftPanel);
        add(rightPanel);

        // Events
        btnSearch.addActionListener(e -> loadProducts(txtSearch.getText().trim()));
        btnAddToCart.addActionListener(e -> addToCart());
        btnRemove.addActionListener(e -> removeFromCart());
        btnCheckout.addActionListener(e -> checkout());

        DocumentListener liveCalc = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updateTotals(); }
            @Override public void removeUpdate(DocumentEvent e) { updateTotals(); }
            @Override public void changedUpdate(DocumentEvent e) { updateTotals(); }
        };
        txtDiscount.getDocument().addDocumentListener(liveCalc);
        txtTax.getDocument().addDocumentListener(liveCalc);
        txtPayment.getDocument().addDocumentListener(liveCalc);
    }

    private void loadProducts(String search) {
        try {
            productModel.setRowCount(0);
            for (Product p : productDAO.findAll(search)) {
                productModel.addRow(new Object[]{p.getProductId(), p.getBarcode(), p.getProductName(), p.getPrice(), p.getStock()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void addToCart() {
        int row = tblProducts.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a product.");
            return;
        }
        try {
            int qty = Integer.parseInt(txtQty.getText().trim());
            int stock = (int) productModel.getValueAt(row, 4);
            if (qty <= 0 || qty > stock) {
                JOptionPane.showMessageDialog(this, "Invalid quantity or insufficient stock.");
                return;
            }
            int id = (int) productModel.getValueAt(row, 0);
            String barcode = productModel.getValueAt(row, 1).toString();
            String name = productModel.getValueAt(row, 2).toString();
            double price = (double) productModel.getValueAt(row, 3);

            for (CartItem item : cart) {
                if (item.getProduct().getProductId() == id) {
                    if (item.getQuantity() + qty > stock) {
                        JOptionPane.showMessageDialog(this, "Exceeds available stock.");
                        return;
                    }
                    item.setQuantity(item.getQuantity() + qty);
                    refreshCart();
                    return;
                }
            }
            cart.add(new CartItem(new Product(id, barcode, name, "", price, stock), qty));
            refreshCart();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid quantity.");
        }
    }

    private void removeFromCart() {
        int row = tblCart.getSelectedRow();
        if (row >= 0) {
            cart.remove(row);
            refreshCart();
        }
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        for (CartItem item : cart) {
            cartModel.addRow(new Object[]{
                item.getProduct().getProductName(),
                item.getProduct().getPrice(),
                item.getQuantity(),
                String.format("%.2f", item.getLineTotal())
            });
        }
        updateTotals();
    }

    private void updateTotals() {
        double subtotal = cart.stream().mapToDouble(CartItem::getLineTotal).sum();
        double discount = parseDoubleSafe(txtDiscount.getText());
        double tax = parseDoubleSafe(txtTax.getText());
        double grandTotal = Math.max(0, subtotal - discount + tax);
        double payment = parseDoubleSafe(txtPayment.getText());
        double change = payment - grandTotal;

        lblSubtotal.setText(String.format("%.2f", subtotal));
        lblGrandTotal.setText(String.format("%.2f", grandTotal));
        lblChange.setText(String.format("%.2f", Math.max(0, change)));
    }

    private void checkout() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty.");
            return;
        }
        updateTotals();
        double subtotal = parseDoubleSafe(lblSubtotal.getText());
        double discount = parseDoubleSafe(txtDiscount.getText());
        double tax = parseDoubleSafe(txtTax.getText());
        double grandTotal = parseDoubleSafe(lblGrandTotal.getText());
        double payment = parseDoubleSafe(txtPayment.getText());

        if (payment < grandTotal) {
            JOptionPane.showMessageDialog(this, "Payment is less than Grand Total.");
            return;
        }
        double change = payment - grandTotal;
        String receiptNo = ReceiptUtil.generateReceiptNo();

        try {
            saleDAO.recordSale(receiptNo, userId, cart, subtotal, discount, tax, grandTotal, payment, change);
            String receiptText = ReceiptUtil.formatReceipt(receiptNo, userId, cart, subtotal, discount, tax, grandTotal, payment, change);

            JTextArea area = new JTextArea(receiptText, 18, 42);
            area.setFont(new Font("Monospaced", Font.PLAIN, 12));
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Sale Completed - Receipt", JOptionPane.INFORMATION_MESSAGE);

            cart.clear();
            txtPayment.setText("0.00");
            txtDiscount.setText("0.00");
            txtTax.setText("0.00");
            refreshCart();
            loadProducts("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Checkout error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private double parseDoubleSafe(String text) {
        try { return Double.parseDouble(text.trim()); }
        catch (Exception e) { return 0.0; }
    }
}
