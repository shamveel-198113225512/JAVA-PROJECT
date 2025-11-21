package com.lifeflow.ui.components;

import com.lifeflow.services.DataService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.UUID;


public class ActionButtonEditor extends DefaultCellEditor {
    protected JButton button;
    private String label;
    private boolean isPushed;
    private final JTable table;
    private final String actionCommand;

    public ActionButtonEditor(JCheckBox checkBox, JTable table, String command) {
        super(checkBox);
        this.table = table;
        this.actionCommand = command;
        button = new JButton();
        button.setOpaque(true);
        button.addActionListener(e -> fireEditingStopped());
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        label = (value == null) ? "" : value.toString();
        button.setText(label);
        isPushed = true;
        return button;
    }
    
    @Override
    public Object getCellEditorValue() {
        if (isPushed) {
            int selectedRow = table.convertRowIndexToModel(table.getEditingRow());
            if(selectedRow != -1) {
                if ("Cancel Appointment".equals(actionCommand)) {
                    int confirm = JOptionPane.showConfirmDialog(button, "Are you sure you want to cancel this appointment?", "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        DefaultTableModel model = (DefaultTableModel) table.getModel();
                        UUID appointmentId = (UUID) model.getValueAt(selectedRow, 0);
                        DataService.getAppointments().removeIf(app -> app.id().equals(appointmentId));
                        model.removeRow(selectedRow);
                    }
                }
            }
        }
        isPushed = false;
        return label;
    }

    @Override
    public boolean stopCellEditing() {
        isPushed = false;
        return super.stopCellEditing();
    }
}
