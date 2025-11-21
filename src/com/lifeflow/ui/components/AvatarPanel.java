package com.lifeflow.ui.components;

import java.awt.*;
import javax.swing.*;


public class AvatarPanel extends JPanel {
    private final String text;
    private final Color bgColor;
    private final int diameter;

    public AvatarPanel(String text, Color bgColor, int diameter) {
        this.text = text;
        this.bgColor = bgColor;
        this.diameter = diameter;
        setPreferredSize(new Dimension(diameter, diameter));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(bgColor);
        g2d.fillOval(0, 0, diameter - 1, diameter - 1);
        g2d.setColor(Color.WHITE);
        Font font = new Font("Segoe UI", Font.BOLD, diameter / 3);
        g2d.setFont(font);
        FontMetrics fm = g2d.getFontMetrics();
        int x = (diameter - fm.stringWidth(text)) / 2;
        int y = (fm.getAscent() + (diameter - (fm.getAscent() + fm.getDescent())) / 2);
        g2d.drawString(text, x, y);
        g2d.dispose();
    }
}
