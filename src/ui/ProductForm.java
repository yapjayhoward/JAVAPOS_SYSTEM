package ui;

import dao.ProductDAO;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Product;

public class ProductForm extends JFrame {
    private final ProductDAO productDAO = new ProductDAO();
    private JTextField txtSearch, txtBarcode, txtName, txtCategory, txtPrice, txtStock;
    private JTable tblProducts;
    private DefaultTableModel tableModel;
    private int selectedProductId = -1;

    public ProductForm() {
        initComponents();
        loadProducts("");
    }

    private void initComponents() {
        setTitle("Product Inventory Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 480);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Search (Barcode/Name):"));
        txtSearch = new JTextField(20);
        JButton btnSearch = new JButton("Search");
        topPanel.add(txtSearch);
        topPanel.add(btnSearch);
        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Barcode", "Name", "Category", "Price", "Stock"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tblProducts = new JTable(tableModel);
        add(new JScrollPane(tblProducts), BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(12, 1, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        formPanel.setPreferredSize(new Dimension(250, 0));

        txtBarcode = new JTextField();
        txtName = new JTextField();
        txtCategory = new JTextField();
        txtPrice = new JTextField();
        txtStock = new JTextField();

        formPanel.add(new JLabel("Barcode:")); formPanel.add(txtBarcode);
        formPanel.add(new JLabel("Product Name:")); formPanel.add(txtName);
        formPanel.add(new JLabel("Category:")); formPanel.add(txtCategory);
        formPanel.add(new JLabel("Price:")); formPanel.add(txtPrice);
        formPanel.add(new JLabel("Stock:")); formPanel.add(txtStock);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");
        btnPanel.add(btnAdd); btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete); btnPanel.add(btnClear);
        formPanel.add(btnPanel);

        add(formPanel, BorderLayout.EAST);

        btnSearch.addActionListener(e -> loadProducts(txtSearch.getText().trim()));
        tblProducts.getSelectionModel().addListSelectionListener(e -> {
            int row = tblProducts.getSelectedRow();
            if (row >= 0) {
                selectedProductId = (int) tableModel.getValueAt(row, 0);
                txtBarcode.setText(tableModel.getValueAt(row, 1).toString());
                txtName.setText(tableModel.getValueAt(row, 2).toString());
                txtCategory.setText(tableModel.getValueAt(row, 3).toString());
                txtPrice.setText(tableModel.getValueAt(row, 4).toString());
                txtStock.setText(tableModel.getValueAt(row, 5).toString());
            }
        });

        btnAdd.addActionListener(e -> saveProduct(false));
        btnUpdate.addActionListener(e -> saveProduct(true));
        btnDelete.addActionListener(e -> deleteProduct());
        btnClear.addActionListener(e -> clearFields());
    }

    private void loadProducts(String search) {
        try {
            tableModel.setRowCount(0);
            List<Product> list = productDAO.findAll(search);
            for (Product p : list) {
                tableModel.addRow(new Object[]{
                    p.getProductId(), p.getBarcode(), p.getProductName(),
                    p.getCategory(), p.getPrice(), p.getStock()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void saveProduct(boolean isUpdate) {
        try {
            if (isUpdate && selectedProductId == -1) {
                JOptionPane.showMessageDialog(this, "Select a product to update.");
                return;
            }
            Product p = new Product(
                selectedProductId,
                txtBarcode.getText().trim(),
                txtName.getText().trim(),
                txtCategory.getText().trim(),
                Double.parseDouble(txtPrice.getText().trim()),
                Integer.parseInt(txtStock.getText().trim())
            );
            if (isUpdate) productDAO.update(p);
            else productDAO.insert(p);

            clearFields();
            loadProducts("");
            JOptionPane.showMessageDialog(this, isUpdate ? "Product updated!" : "Product added!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid input or DB error: " + ex.getMessage());
        }
    }

    private void deleteProduct() {
        if (selectedProductId == -1) {
            JOptionPane.showMessageDialog(this, "Select a product to delete.");
            return;
        }
        try {
            productDAO.deactivate(selectedProductId);
            clearFields();
            loadProducts("");
            JOptionPane.showMessageDialog(this, "Product deactivated.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void clearFields() {
        selectedProductId = -1;
        txtBarcode.setText("");
        txtName.setText("");
        txtCategory.setText("");
        txtPrice.setText("");
        txtStock.setText("");
        tblProducts.clearSelection();
    }
}
