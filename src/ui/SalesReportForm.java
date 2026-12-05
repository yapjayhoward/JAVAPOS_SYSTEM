package ui;

import dao.SaleDAO;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SalesReportForm extends JFrame {
    private final SaleDAO saleDAO = new SaleDAO();
    private JTextField txtDate;
    private JTable tblSales;
    private DefaultTableModel tableModel;
    private JLabel lblTotalSales;

    public SalesReportForm() {
        initComponents();
        loadReport(txtDate.getText().trim());
    }

    private void initComponents() {
        setTitle("Daily Sales Report");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(760, 420);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        txtDate = new JTextField(LocalDate.now().toString(), 12);
        JButton btnFilter = new JButton("Load Report");
        topPanel.add(txtDate);
        topPanel.add(btnFilter);
        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"Receipt No", "Cashier", "Subtotal", "Discount", "Tax", "Grand Total", "Date/Time"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblSales = new JTable(tableModel);
        add(new JScrollPane(tblSales), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        lblTotalSales = new JLabel("Total Sales: 0.00");
        lblTotalSales.setFont(new Font("SansSerif", Font.BOLD, 14));
        bottomPanel.add(lblTotalSales);
        add(bottomPanel, BorderLayout.SOUTH);

        btnFilter.addActionListener(e -> loadReport(txtDate.getText().trim()));
    }

    private void loadReport(String dateStr) {
        try {
            tableModel.setRowCount(0);
            List<Object[]> rows = saleDAO.getSalesByDate(dateStr);
            double total = 0;
            for (Object[] r : rows) {
                tableModel.addRow(r);
                total += (double) r[5];
            }
            lblTotalSales.setText(String.format("Total Sales (%d transactions): %.2f", rows.size(), total));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading report: " + ex.getMessage());
        }
    }
}
