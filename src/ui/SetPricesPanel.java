package ui;

import model.ServicePrice;
import model.User;
import service.PriceService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// Manager
// appear in Set Prices page
// allow manager to update service price
public class SetPricesPanel extends JPanel {
    private final User me;
    private JTable table;
    private DefaultTableModel tableModel;

    public SetPricesPanel(User me) {
        this.me = me;
        initializeUI();
    }

    private void initializeUI() {
        setBackground(new Color(250, 250, 250));
        setLayout(new BorderLayout(0, 20));
        setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel lblTitle = new JLabel("Service Pricing Configuration");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        add(lblTitle, BorderLayout.NORTH);

        JPanel tableContainer = new JPanel(new BorderLayout());
        tableContainer.setBackground(Color.WHITE);
        tableContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                new EmptyBorder(10, 10, 10, 10)
        ));

        String[] cols = {"Service Type", "Current Base Price (RM)", "Last Updated"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        
        // load prices from text file
        ServicePrice currentPrices = PriceService.load();
        double normPrice = currentPrices != null ? currentPrices.getPriceFor("NORMAL") : 80.00;
        double majPrice = currentPrices != null ? currentPrices.getPriceFor("MAJOR") : 250.00;

        tableModel.addRow(new Object[]{"NORMAL", String.format("%.2f", normPrice), "Live Data"});
        tableModel.addRow(new Object[]{"MAJOR", String.format("%.2f", majPrice), "Live Data"});

        table = new JTable(tableModel);
        table.setShowGrid(false);
        table.setRowHeight(40);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(242, 244, 247));
        
        tableContainer.add(new JScrollPane(table), BorderLayout.CENTER);
        add(tableContainer, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomBar.setBackground(new Color(250, 250, 250));
        
        JButton btnUpdate = new JButton("Update Selected Price");
        btnUpdate.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnUpdate.setOpaque(true); btnUpdate.setContentAreaFilled(true); btnUpdate.setBorderPainted(false);
        btnUpdate.setBackground(new Color(30, 40, 55)); btnUpdate.setForeground(Color.WHITE);
        btnUpdate.setPreferredSize(new Dimension(180, 40));
        
        btnUpdate.addActionListener(e -> updatePrice());
        
        bottomBar.add(btnUpdate);
        add(bottomBar, BorderLayout.SOUTH);
    }

    // allow manager update price
    private void updatePrice() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a service to update.", "Notice", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String serviceType = (String) tableModel.getValueAt(row, 0);
        String currentPrice = (String) tableModel.getValueAt(row, 1);

        String newPrice = JOptionPane.showInputDialog(this, 
                "Enter new base price for " + serviceType + " Service (RM):", currentPrice);

        if (newPrice != null && !newPrice.trim().isEmpty()) {
            try {
                double price = Double.parseDouble(newPrice.trim());
                if (price < 0) throw new NumberFormatException();
                
                ServicePrice prices = PriceService.load();
                
                if (serviceType.equalsIgnoreCase("NORMAL")) {
                    prices.setNormalPrice(price); 
                } else if (serviceType.equalsIgnoreCase("MAJOR")) {
                    prices.setMajorPrice(price); 
                }
                
                PriceService.save(prices); 

                tableModel.setValueAt(String.format("%.2f", price), row, 1);
                tableModel.setValueAt("Just Now", row, 2);
                
                JOptionPane.showMessageDialog(this, "Price updated successfully!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid positive number.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}