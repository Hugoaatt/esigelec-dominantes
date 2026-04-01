package esigelec.ui.admin;

import esigelec.data.DataStore;
import esigelec.model.Dominante;
import esigelec.ui.Theme;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class DominantesPanel extends JPanel {

    private final AdminFrame parent;
    private final DataStore  ds = DataStore.getInstance();
    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel countLabel;

    public DominantesPanel(AdminFrame parent) {
        this.parent = parent;
        setBackground(Theme.SURFACE);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Theme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(22, 24, 24, 24));

        // ── Titre + actions ──
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);
        JLabel title = Theme.titleLabel("Gestion des Dominantes");
        JLabel sub   = Theme.mutedLabel("14 dominantes ESIGELEC Rouen — Campagne 2024-2025");
        JPanel titleBlock = new JPanel(new GridLayout(2,1,0,2));
        titleBlock.setOpaque(false);
        titleBlock.add(title);
        titleBlock.add(sub);
        hdr.add(titleBlock, BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton addBtn = Theme.primaryButton("+ Ajouter");
        JButton editBtn = Theme.secondaryButton("✏️ Modifier");
        JButton delBtn  = Theme.dangerButton("🗑 Supprimer");
        btns.add(editBtn);
        btns.add(delBtn);
        btns.add(addBtn);
        hdr.add(btns, BorderLayout.EAST);
        content.add(hdr, BorderLayout.NORTH);

        // ── Table ──
        String[] cols = {"Code", "Dominante", "Département", "Inscrits", "Capacité", "Remplissage", "Statut"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                return c == 6 ? String.class : Object.class;
            }
        };
        table = Theme.styledTable(tableModel);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(3).setMaxWidth(80);
        table.getColumnModel().getColumn(4).setMaxWidth(80);
        table.getColumnModel().getColumn(5).setMaxWidth(140);
        table.getColumnModel().getColumn(6).setMaxWidth(100);

        // Renderer pour la colonne Statut (colorée) et Remplissage (barre)
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                l.setForeground(Theme.statutColor((String) val));
                l.setFont(new Font("SansSerif", Font.BOLD, 11));
                return l;
            }
        });

        table.getColumnModel().getColumn(5).setCellRenderer(new TableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int r, int c) {
                JPanel p = new JPanel(new BorderLayout(4, 0));
                p.setBackground(sel ? t.getSelectionBackground() : Theme.WHITE);
                double pct = val instanceof Double ? (Double) val : 0;
                Color color = pct >= 100 ? Theme.ROSE : pct >= 60 ? Theme.AMBER : Theme.TEAL;
                JProgressBar pb = Theme.progressBar((int) pct, 100, color);
                JLabel lbl = new JLabel(String.format("%.0f%%", pct));
                lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
                lbl.setForeground(color);
                p.add(pb, BorderLayout.CENTER);
                p.add(lbl, BorderLayout.EAST);
                return p;
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        content.add(sp, BorderLayout.CENTER);

        // ── Pied : compteur ──
        countLabel = Theme.mutedLabel("");
        content.add(countLabel, BorderLayout.SOUTH);

        // ── Actions boutons ──
        addBtn.addActionListener(e -> showAddDialog());
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une dominante."); return; }
            String id = (String) tableModel.getValueAt(row, 0); // ID caché = code ici pour simplifier
            // On retrouve par code
            ds.getDominantes().stream()
                .filter(d -> d.getCode().equals(id))
                .findFirst()
                .ifPresent(this::showEditDialog);
        });
        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une dominante."); return; }
            String code = (String) tableModel.getValueAt(row, 0);
            ds.getDominantes().stream()
                .filter(d -> d.getCode().equals(code))
                .findFirst()
                .ifPresent(d -> {
                    int ok = JOptionPane.showConfirmDialog(this,
                        "Supprimer la dominante « " + d.getNom() + " » ?",
                        "Confirmation", JOptionPane.YES_NO_OPTION);
                    if (ok == JOptionPane.YES_OPTION) {
                        ds.supprimerDominante(d.getId());
                        parent.refreshAll();
                    }
                });
        });

        add(content, BorderLayout.CENTER);
        refresh();
    }

    private void showAddDialog() {
        JTextField nomF   = Theme.styledField(20);
        JTextField codeF  = Theme.styledField(8);
        JTextField deptF  = Theme.styledField(20);
        JTextField capF   = Theme.styledField(5);
        capF.setText("25");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Nom :")); form.add(nomF);
        form.add(new JLabel("Code :")); form.add(codeF);
        form.add(new JLabel("Département :")); form.add(deptF);
        form.add(new JLabel("Capacité max :")); form.add(capF);

        int res = JOptionPane.showConfirmDialog(this, form, "Nouvelle Dominante",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            String nom  = nomF.getText().trim();
            String code = codeF.getText().trim().toUpperCase();
            String dept = deptF.getText().trim();
            int cap     = Integer.parseInt(capF.getText().trim());

            if (nom.isEmpty() || code.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nom et code obligatoires.");
                return;
            }

            String id = "d" + (ds.getDominantes().size() + 1);
            Dominante d = new Dominante(id, nom, code, dept, cap, 0, "En cours", "#2ab4a0");
            ds.ajouterDominante(d);
            parent.refreshAll();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Capacité invalide.");
        }
    }

    private void showEditDialog(Dominante d) {
        JTextField capF    = Theme.styledField(5);
        JTextField statutF = Theme.styledField(12);
        capF.setText(String.valueOf(d.getCapaciteMax()));
        statutF.setText(d.getStatut());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Nom :")); form.add(new JLabel(d.getNom()));
        form.add(new JLabel("Capacité max :")); form.add(capF);
        form.add(new JLabel("Statut :")); form.add(statutF);

        int res = JOptionPane.showConfirmDialog(this, form, "Modifier la Dominante",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            d.setCapaciteMax(Integer.parseInt(capF.getText().trim()));
            d.setStatut(statutF.getText().trim());
            parent.refreshAll();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Capacité invalide.");
        }
    }

    public void refresh() {
        tableModel.setRowCount(0);
        List<Dominante> list = ds.getDominantes();
        for (Dominante d : list) {
            tableModel.addRow(new Object[]{
                d.getCode(),
                d.getNom(),
                d.getDepartement(),
                d.getInscrits(),
                d.getCapaciteMax(),
                d.getTauxRemplissage(),
                d.getStatut()
            });
        }
        countLabel.setText("  " + list.size() + " dominante(s) — " +
            ds.getNbSessionsCompletes() + " clôturée(s)");
    }
}
