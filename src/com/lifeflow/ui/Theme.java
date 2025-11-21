package com.lifeflow.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;


public class Theme {
    
    public static final Color PRIMARY_COLOR = new Color(13, 110, 253);
    public static final Color PRIMARY_HOVER = new Color(10, 88, 202);
    public static final Color DANGER_COLOR = new Color(220, 53, 69);
    public static final Color SUCCESS_COLOR = new Color(25, 135, 84);
    public static final Color WARNING_COLOR = new Color(255, 193, 7);
    public static final Color INFO_COLOR = new Color(13, 202, 240);
    
    public static final Color BACKGROUND_COLOR = new Color(244, 247, 252);
    public static final Color SIDEBAR_COLOR = new Color(255, 255, 255);
    public static final Color CARD_BACKGROUND = new Color(255, 255, 255);
    
    public static final Color FONT_COLOR = new Color(33, 37, 41);
    public static final Color FONT_COLOR_LIGHT = new Color(108, 117, 125);

    public static final Color SELECTION_BACKGROUND = new Color(204, 229, 255);
    public static final Color SELECTION_FOREGROUND = new Color(0, 0, 0);
    
    
    public static final Font MAIN_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BOLD_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font HEADING_FONT = new Font("Segoe UI", Font.BOLD, 20);

    
    public static void stylePrimaryButton(JButton button) {
        button.setBackground(Theme.PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFont(Theme.BOLD_FONT);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 25, 10, 25));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(Theme.PRIMARY_HOVER);
            }
            public void mouseExited(MouseEvent evt) {
                button.setBackground(Theme.PRIMARY_COLOR);
            }
        });
    }

    public static void styleLinkButton(JButton button) {
        button.setForeground(Theme.PRIMARY_COLOR);
        button.setFont(Theme.MAIN_FONT);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
    
    public static void styleSidebarButton(JButton button) {
        button.setFont(Theme.BOLD_FONT);
        button.setForeground(Theme.FONT_COLOR);
        button.setBackground(Theme.SIDEBAR_COLOR);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(8, 20, 8, 20));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
    
    public static void styleTable(JTable table) {
        table.setFont(Theme.MAIN_FONT);
        table.setRowHeight(30);
        table.setGridColor(new Color(230, 230, 230));
        table.setSelectionBackground(Theme.SELECTION_BACKGROUND);
        table.setSelectionForeground(Theme.SELECTION_FOREGROUND);
        
        JTableHeader header = table.getTableHeader();
        header.setFont(Theme.BOLD_FONT);
        header.setBackground(new Color(242, 242, 242));
        header.setForeground(Theme.FONT_COLOR);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                final Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Theme.CARD_BACKGROUND : new Color(248, 249, 250));
                }
                setBorder(new EmptyBorder(5, 10, 5, 10));
                return c;
            }
        });
    }

    public static JPanel createCardWithTable(String title, JScrollPane scrollPane) {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Theme.CARD_BACKGROUND);
        tablePanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1, true));
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel tableTitle = new JLabel(title);
        tableTitle.setFont(Theme.HEADING_FONT);
        tableTitle.setBorder(new EmptyBorder(10,10,10,10));
        headerPanel.add(tableTitle, BorderLayout.WEST);

        tablePanel.add(headerPanel, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        return tablePanel;
    }

    public static JPanel createStatCard(String title, String value) {
        JPanel card = new JPanel(new BorderLayout(5, 5));
        card.setBackground(Theme.CARD_BACKGROUND);
        card.setBorder(BorderFactory.createCompoundBorder( BorderFactory.createLineBorder(new Color(222, 226, 230), 1, true), new EmptyBorder(15, 20, 15, 20)));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.MAIN_FONT);
        titleLabel.setForeground(Theme.FONT_COLOR_LIGHT);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(Theme.FONT_COLOR);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }
}
