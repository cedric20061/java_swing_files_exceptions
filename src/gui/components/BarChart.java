package gui.components;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import javax.swing.JPanel;

public class BarChart extends JPanel {

    private int[] valeurs;
    private String[] labels;

    private Color barColor = new Color(66, 135, 245);
    private Color axisColor = Color.BLACK;
    private Color textColor = Color.BLACK;

    public BarChart(int[] values, String[] labels) {
        this.valeurs = values;
        this.labels = labels;
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int width = getWidth();
        int height = getHeight();

        int margin = 50;
        int barWidth = 40;
        int spacing = 20;

        // Position de l’axe X
        int axisY = height - margin;

        // Trouver la valeur max
        int maxValue = 0;
        for (int v : valeurs) maxValue = Math.max(maxValue, v);

        // Dessiner l’axe X
        g.setColor(axisColor);
        g.drawLine(margin, axisY, width - margin, axisY);

        // Dessiner l’axe Y
        g.drawLine(margin, margin, margin, axisY);

        // Calcul du scale
        int maxBarHeight = axisY - margin;

        // Dessiner les barres
        int x = margin + spacing;

        g.setFont(new Font("Arial", Font.PLAIN, 12));

        for (int i = 0; i < valeurs.length; i++) {

            int barHeight = (int)((double) valeurs[i] / maxValue * maxBarHeight);

            // --- BARRE ---
            g.setColor(barColor);
            g.fillRect(x, axisY - barHeight, barWidth, barHeight);

            // --- CONTENU ---
            g.setColor(axisColor);
            g.drawRect(x, axisY - barHeight, barWidth, barHeight);

            // --- VALEUR ---
            g.setColor(textColor);
            g.drawString(String.valueOf(valeurs[i]), x + barWidth/4, axisY - barHeight - 5);

            // --- LABEL ---
            g.drawString(labels[i], x + barWidth/4, axisY + 15);

            x += barWidth + spacing;
        }
    }
}
