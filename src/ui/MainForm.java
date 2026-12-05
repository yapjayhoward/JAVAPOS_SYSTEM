package ui;

import java.awt.*;
import javax.swing.*;

public class MainForm extends JFrame {
    private final int userId;
    private final String role;
    private JLabel lblUser;
    private JButton btnProducts;
    private JButton btnNewSale;
    private JButton btnSalesReport;
    private JButton btnLogout;
    private JButton btnExit;

    public MainForm(int userId, String fullName, String role) {
        initComponents();
        this.userId = userId;
        this.role = role;
        lblUser.setText("User: " + fullName + " (" + role + ")");
        btnProducts.setEnabled(role.equals("ADMIN"));
    }

    private void initComponents() {
        setTitle("JavaPOS Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 320);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        lblUser = new JLabel("User: ");
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 14));
        mainPanel.add(lblUser, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(3, 2, 10, 10));
        btnProducts = new JButton("Products");
        btnNewSale = new JButton("New Sale");
        btnSalesReport = new JButton("Sales Report");
        btnLogout = new JButton("Logout");
        btnExit = new JButton("Exit");

        grid.add(btnProducts);
        grid.add(btnNewSale);
        grid.add(btnSalesReport);
        grid.add(btnLogout);
        grid.add(btnExit);

        mainPanel.add(grid, BorderLayout.CENTER);

        btnProducts.addActionListener(this::btnProductsActionPerformed);
        btnNewSale.addActionListener(this::btnNewSaleActionPerformed);
        btnSalesReport.addActionListener(e -> new SalesReportForm().setVisible(true));
        btnLogout.addActionListener(this::btnLogoutActionPerformed);
        btnExit.addActionListener(e -> System.exit(0));

        add(mainPanel);
    }

    private void btnProductsActionPerformed(java.awt.event.ActionEvent evt) {
        new ProductForm().setVisible(true);
    }

    private void btnNewSaleActionPerformed(java.awt.event.ActionEvent evt) {
        new POSForm(userId).setVisible(true);
    }

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {
        dispose();
        new LoginForm().setVisible(true);
    }
}
