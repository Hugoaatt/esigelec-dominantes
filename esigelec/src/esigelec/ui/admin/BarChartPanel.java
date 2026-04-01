package esigelec.ui.admin;

import esigelec.model.Dominante;
import esigelec.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Graphique en barres horizontales — taux de remplissage par dominante.
 */
public class BarChartPanel extends JPanel {

    private List<Dominante> dominantes;

    public BarChartPanel(List<Dominante> dominantes) {
        this.dominantes = dominantes;
        setBackground(Theme.WHITE);
        setPreferredSize(new Dimension(400, 220));
    }

    public void setDominantes(List<Dominante> d) {
        this.dominantes = d;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int pad = 14;
        int w = getWidth() - 2 * pad;
        int h = getHeight() - 2 * pad;

        // Titre
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.setColor(Theme.NAVY);
        g2.drawString("Taux de remplissage par dominante", pad, pad + 13);

        // Lignes de grille
        g2.setColor(Theme.BORDER);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
        int[] pcts = {0, 25, 50, 75, 100};
        int chartLeft = 80;
        int chartW    = w - chartLeft;
        int chartTop  = pad + 24;
        int chartH    = h - 24;

        for (int pct : pcts) {
            int x = chartLeft + pad + (int)(chartW * pct / 100.0);
            g2.setColor(Theme.BORDER);
            g2.drawLine(x, chartTop, x, chartTop + chartH);
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString(pct + "%", x - 8, chartTop + chartH + 12);
        }

        if (dominantes == null || dominantes.isEmpty()) return;

        int n = Math.min(dominantes.size(), 14);
        int barH  = Math.max(8, (chartH - 4) / n - 4);
        int gap   = Math.max(3, (chartH - n * barH) / (n + 1));

        for (int i = 0; i < n; i++) {
            Dominante d = dominantes.get(i);
            int y = chartTop + gap + i * (barH + gap);

            // Nom court
            String code = d.getCode();
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            g2.setColor(Theme.TEXT_SEC);
            g2.drawString(code, pad, y + barH / 2 + 4);

            // Fond barre
            int barX = chartLeft + pad;
            g2.setColor(Theme.BORDER);
            g2.fillRoundRect(barX, y, chartW, barH, 6, 6);

            // Barre remplie
            double taux = d.getTauxRemplissage() / 100.0;
            int fillW = (int)(chartW * taux);
            if (fillW > 0) {
                Color c = Color.decode(d.getCouleur());
                g2.setColor(c);
                g2.fillRoundRect(barX, y, fillW, barH, 6, 6);
            }

            // Pourcentage
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            g2.setColor(Theme.NAVY);
            String pctStr = String.format("%.0f%%", d.getTauxRemplissage());
            g2.drawString(pctStr, barX + chartW + 4, y + barH / 2 + 4);
        }
    }
}
