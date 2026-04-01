package esigelec.ui.admin;

import esigelec.data.DataStore;
import esigelec.model.*;
import esigelec.ui.Theme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class DashboardPanel extends JPanel {

    private final AdminFrame parent;
    private final DataStore  ds = DataStore.getInstance();

    // KPI labels
    private JLabel kpiDominantes, kpiCompletes, kpiRemplissage, kpiInscrits, kpiSansSess;

    // Panneau graphique
    private JPanel chartPanel;

    // Liste sans session
    private JPanel sansSessPanel;

    public DashboardPanel(AdminFrame parent) {
        this.parent = parent;
        setBackground(Theme.SURFACE);
        setLayout(new BorderLayout(0, 0));
        build();
    }

    private void build() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Theme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(22, 24, 24, 24));

        // Titre
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        JLabel title = Theme.titleLabel("Tableau de Bord Administrateur");
        JLabel sub   = Theme.mutedLabel("ESIGELEC Rouen · 14 dominantes · Campagne 2024-2025");
        JPanel titleTxt = new JPanel(new GridLayout(2,1,0,2));
        titleTxt.setOpaque(false);
        titleTxt.add(title);
        titleTxt.add(sub);
        titleRow.add(titleTxt, BorderLayout.WEST);
        content.add(titleRow);
        content.add(Box.createVerticalStrut(18));

        // KPI Grid
        JPanel kpiGrid = new JPanel(new GridLayout(1, 5, 12, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        kpiDominantes = new JLabel("14");
        kpiCompletes  = new JLabel("0");
        kpiRemplissage= new JLabel("0%");
        kpiInscrits   = new JLabel("0");
        kpiSansSess   = new JLabel("0");

        kpiGrid.add(kpiCard("🗂️", "Dominantes", kpiDominantes, Theme.TEAL));
        kpiGrid.add(kpiCard("✅", "Sessions Complètes", kpiCompletes, Theme.AMBER));
        kpiGrid.add(kpiCard("📈", "Taux Remplissage", kpiRemplissage, Theme.VIOLET));
        kpiGrid.add(kpiCard("👨‍🎓", "Étudiants Inscrits", kpiInscrits, Theme.BLUE));
        kpiGrid.add(kpiCard("⚠️", "Sans Session", kpiSansSess, Theme.ROSE));
        content.add(kpiGrid);
        content.add(Box.createVerticalStrut(18));

        // Charts row
        JPanel chartsRow = new JPanel(new GridLayout(1, 2, 12, 0));
        chartsRow.setOpaque(false);
        chartsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));

        chartPanel = new BarChartPanel(ds.getDominantes());
        chartPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1, true),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        JPanel donutWrapper = buildDonutCard();
        chartsRow.add(chartPanel);
        chartsRow.add(donutWrapper);
        content.add(chartsRow);
        content.add(Box.createVerticalStrut(18));

        // Étudiants sans session
        sansSessPanel = new JPanel();
        sansSessPanel.setLayout(new BoxLayout(sansSessPanel, BoxLayout.Y_AXIS));
        sansSessPanel.setOpaque(false);
        JPanel sansSessWrapper = new JPanel(new BorderLayout());
        sansSessWrapper.setOpaque(false);
        sansSessWrapper.add(buildSansSessCard(), BorderLayout.CENTER);
        content.add(sansSessWrapper);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    private JPanel kpiCard(String icon, String label, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(accent);
                g.fillRect(0, 0, getWidth(), 4);
            }
        };
        card.setBackground(Theme.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1, true),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1; gc.gridx = 0;

        JLabel iconLbl = new JLabel(icon + "  " + label);
        iconLbl.setFont(Theme.FONT_BODY);
        iconLbl.setForeground(Theme.TEXT_SEC);
        gc.gridy=0; gc.insets=new Insets(4,0,6,0);
        card.add(iconLbl, gc);

        valueLabel.setFont(Theme.FONT_KPI);
        valueLabel.setForeground(Theme.NAVY);
        gc.gridy=1; gc.insets=new Insets(0,0,0,0);
        card.add(valueLabel, gc);

        return card;
    }

    private JPanel buildDonutCard() {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Theme.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1, true),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        JLabel title = Theme.h3Label("Top Dominantes");
        card.add(title, BorderLayout.NORTH);

        JPanel legend = new JPanel(new GridLayout(0, 1, 0, 6));
        legend.setOpaque(false);

        List<Dominante> top5 = ds.getDominantes().stream()
            .sorted((a, b) -> Integer.compare(b.getInscrits(), a.getInscrits()))
            .limit(5)
            .toList();

        for (Dominante d : top5) {
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setOpaque(false);

            // Pastille colorée
            JPanel dot = new JPanel() {
                @Override protected void paintComponent(Graphics g) {
                    g.setColor(Color.decode(d.getCouleur()));
                    g.fillOval(0, 2, 10, 10);
                }
            };
            dot.setPreferredSize(new Dimension(14, 14));
            dot.setOpaque(false);

            JLabel name = new JLabel(d.getCode() + " — " + d.getNom().substring(0, Math.min(28, d.getNom().length())) + (d.getNom().length()>28?"…":""));
            name.setFont(Theme.FONT_SMALL);
            name.setForeground(Theme.TEXT_SEC);

            JProgressBar pb = Theme.progressBar(d.getInscrits(), d.getCapaciteMax(), Color.decode(d.getCouleur()));

            row.add(dot,  BorderLayout.WEST);
            row.add(name, BorderLayout.CENTER);
            row.add(pb,   BorderLayout.EAST);
            legend.add(row);
        }

        card.add(legend, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildSansSessCard() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Theme.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1, true),
            BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        // En-tête
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);
        JLabel title = Theme.h3Label("⚠️  Étudiants sans session");
        title.setForeground(Theme.ROSE);
        hdr.add(title, BorderLayout.WEST);

        JButton notifAll = Theme.dangerButton("Notifier tous");
        notifAll.addActionListener(e ->
            JOptionPane.showMessageDialog(this,
                "Notification envoyée à " + ds.getElevesSansInscription().size() + " étudiant(s).",
                "Notification", JOptionPane.INFORMATION_MESSAGE));
        hdr.add(notifAll, BorderLayout.EAST);
        card.add(hdr, BorderLayout.NORTH);

        // Table
        List<Utilisateur> sans = ds.getElevesSansInscription();
        String[] cols = {"Étudiant", "Email", "Promotion"};
        Object[][] data = sans.stream().map(u ->
            new Object[]{u.getNomComplet(), u.getEmail(), u.getPromo()}
        ).toArray(Object[][]::new);

        JTable table = Theme.styledTable(new javax.swing.table.DefaultTableModel(data, cols) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        sp.setPreferredSize(new Dimension(0, 130));
        card.add(sp, BorderLayout.CENTER);

        return card;
    }

    public void refresh() {
        long completes  = ds.getNbSessionsCompletes();
        double taux     = ds.getTauxRemplissageMoyen();
        int inscrits    = ds.getTotalInscrits();
        int sansSess    = ds.getElevesSansInscription().size();

        kpiCompletes.setText(String.valueOf(completes));
        kpiRemplissage.setText(String.format("%.0f%%", taux));
        kpiInscrits.setText(String.valueOf(inscrits));
        kpiSansSess.setText(String.valueOf(sansSess));
        kpiSansSess.setForeground(sansSess > 0 ? Theme.ROSE : Theme.GREEN);

        repaint();
    }
}
