package com.lifeflow.ui.components;

import com.lifeflow.ui.Theme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.TableCellRenderer;
import java.awt.*;


public class ActionButtonRenderer extends JButton implements TableCellRenderer {
    public ActionButtonRenderer() {
        setOpaque(true);
    }
    
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        setText((value == null) ? "" : value.toString());
        setBackground(Theme.DANGER_COLOR);
        setForeground(Color.WHITE);
        setBorder(new EmptyBorder(5, 15, 5, 15));
        setFont(Theme.BOLD_FONT);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return this;
    }
}
