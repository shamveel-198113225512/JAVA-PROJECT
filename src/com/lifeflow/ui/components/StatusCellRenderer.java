package com.lifeflow.ui.components;

import com.lifeflow.ui.Theme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;


public class StatusCellRenderer extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        if (value == null) {
            return c;
        }

        JLabel label = new JLabel(value.toString());
        label.setOpaque(true);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setBorder(new EmptyBorder(5, 10, 5, 10));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        
        String status = value.toString().toUpperCase();
        switch (status) {
            case "URGENT":
                label.setBackground(Theme.DANGER_COLOR);
                label.setForeground(Color.WHITE);
                break;
            case "FULFILLED":
            case "COMPLETED":
                label.setBackground(Theme.SUCCESS_COLOR);
                label.setForeground(Color.WHITE);
                break;
            case "PENDING":
                label.setBackground(Theme.WARNING_COLOR);
                label.setForeground(Color.BLACK);
                break;
            case "CONFIRMED":
                label.setBackground(Theme.INFO_COLOR);
                label.setForeground(Color.BLACK);
                break;
            default:
                label.setBackground(Color.LIGHT_GRAY);
                label.setForeground(Color.BLACK);
        }
        
        
        if (isSelected) {
            c.setBackground(table.getSelectionBackground());
            c.setForeground(table.getSelectionForeground());
            return c;
        }
        
        return label;
    }
}
