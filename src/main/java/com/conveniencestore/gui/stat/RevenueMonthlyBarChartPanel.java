package com.conveniencestore.gui.stat;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Map;

import com.conveniencestore.gui.utils.StatTheme;


public class RevenueMonthlyBarChartPanel extends JPanel {

    private  Map<String, Double> data;
    public void setData(Map<String, Double> newData) {
        this.data.clear();
        this.data.putAll(newData);
        repaint();
    }

    public RevenueMonthlyBarChartPanel(Map<String, Double> data) {
        this.data = data;
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int padding = 50;
        int width = getWidth() - padding * 2;
        int height = getHeight() - padding * 2;

        // Axis
        g2.setColor(Color.GRAY);
        g2.drawLine(padding, padding, padding, padding + height);
        g2.drawLine(padding, padding + height, padding + width, padding + height);

        if (data == null || data.isEmpty()) return;

        double max = data.values().stream()
                .mapToDouble(Double::doubleValue).max().orElse(1);

        int barWidth = width / data.size() - 20;
        int x = padding + 20;

        for (var entry : data.entrySet()) {
            int barHeight = (int) (entry.getValue() / max * height);
            int y = padding + height - barHeight;

            g2.setColor(StatTheme.GREEN_PRIMARY);
            g2.fillRoundRect(x, y, barWidth, barHeight, 8, 8);

            g2.setColor(Color.BLACK);
            g2.drawString(entry.getKey(), x, padding + height + 20);

            x += barWidth + 20;
        }
    }
}