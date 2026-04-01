package esigelec.ui.eleve;

import esigelec.data.DataStore;
import esigelec.model.*;
import esigelec.ui.Theme;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class EleveInscriptionsPanel extends JPanel {

    private final Utilisateur eleve;
    private final EleveFrame  parent;
    private final DataStore   ds = DataStore.getInstance();

    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel countLabel;
    private JPanel detailPanel;

    public EleveInscriptionsPanel(Utilisateur eleve, EleveFrame parent) {
        this.eleve = eleve;
        this.parent = parent;
        setBackground(Theme.SURFACE);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(Theme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(22, 26, 26, 26));

        // ── Titre ──
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);

        JLabel title = Theme.titleLabel("Mes Inscriptions");
        JLabel sub   = Theme.mutedLabel("Suivi de vos demandes d'inscription aux dominantes");
        JPanel tb = new JPanel(new GridLayout(2,1,0,2));
        tb.setOpaque(false);
        tb.add(title);
        tb.add(sub);
        hdr.add(tb, BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton annulerBtn = Theme.dangerButton("🗑  Annuler l'inscription");
        JButton detailBtn  = Theme.secondaryButton("🔍  Détails");
        btns.add(detailBtn);
        btns.add(annulerBtn);
        hdr.add(btns, BorderLayout.EAST);
        content.add(hdr, BorderLayout.NORTH);

        // ── Tableau ──
        String[] cols = {"ID", "Dominante", "Code", "Département", "Rang", "Date", "Statut"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = Theme.styledTable(tableModel);

        // Largeurs
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.getColumnModel().getColumn(2).setMaxWidth(70);
        table.getColumnModel().getColumn(4).setMaxWidth(60);
        table.getColumnModel().getColumn(6).setMaxWidth(110);

        // Renderer Statut coloré
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                String s = val != null ? val.toString() : "";
                l.setForeground(Theme.inscriptionStatutColor(s));
                l.setFont(new Font("SansSerif", Font.BOLD, 11));
                return l;
            }
        });

        // Renderer Rang avec étoiles
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                int rang = val instanceof Integer ? (Integer) val : 0;
                l.setText("⭐".repeat(rang) + "  (V" + rang + ")");
                l.setFont(Theme.FONT_SMALL);
                return l;
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        // ── Panneau de détail sélection ──
        detailPanel = buildDetailPanel(null);

        // Split : table en haut, détail en bas
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, sp, detailPanel);
        split.setDividerLocation(280);
        split.setResizeWeight(0.65);
        split.setBorder(null);
        split.setBackground(Theme.SURFACE);
        content.add(split, BorderLayout.CENTER);

        countLabel = Theme.mutedLabel("");
        content.add(countLabel, BorderLayout.SOUTH);

        // ── Selection listener ──
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    String id = (String) tableModel.getValueAt(row, 0);
                    ds.getInscriptions().stream()
                        .filter(i -> i.getId().equals(id) && i.getEleve().getId().equals(eleve.getId()))
                        .findFirst()
                        .ifPresent(insc -> {
                            split.setBottomComponent(buildDetailPanel(insc));
                            split.revalidate();
                        });
                }
            }
        });

        // ── Actions boutons ──
        annulerBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Sélectionnez une inscription à annuler.");
                return;
            }
            String id = (String) tableModel.getValueAt(row, 0);
            String nom = (String) tableModel.getValueAt(row, 1);

            int ok = JOptionPane.showConfirmDialog(this,
                    "Annuler votre inscription à :\n« " + nom + " » ?",
                    "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok == JOptionPane.YES_OPTION) {
                ds.supprimerInscription(id);
                parent.refreshAll();
                JOptionPane.showMessageDialog(this, "Inscription annulée.");
            }
        });

        detailBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Sélectionnez une inscription.");
                return;
            }
            String id = (String) tableModel.getValueAt(row, 0);
            ds.getInscriptions().stream()
                .filter(i -> i.getId().equals(id))
                .findFirst()
                .ifPresent(this::showDetailDialog);
        });

        add(content, BorderLayout.CENTER);
        refresh();
    }

    // ── Panneau de détail intégré (sous la table) ──────────────────────────
    private JPanel buildDetailPanel(Inscription insc) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Theme.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        if (insc == null) {
            JLabel hint = Theme.mutedLabel("Sélectionnez une inscription pour voir les détails.");
            hint.setHorizontalAlignment(SwingConstants.CENTER);
            panel.add(hint, BorderLayout.CENTER);
            return panel;
        }

        Dominante d = insc.getDominante();

        // Titre détail
        JLabel detailTitle = Theme.h3Label("Détail — " + d.getNom());
        panel.add(detailTitle, BorderLayout.NORTH);

        // Grille d'infos
        JPanel grid = new JPanel(new GridLayout(0, 4, 14, 8));
        grid.setOpaque(false);

        grid.add(infoCell("Code", d.getCode()));
        grid.add(infoCell("Département", d.getDepartement()));
        grid.add(infoCell("Capacité", d.getInscrits() + " / " + d.getCapaciteMax()));
        grid.add(infoCell("Statut dominante", d.getStatut()));
        grid.add(infoCell("Rang de vœu", "Vœu n°" + insc.getRang()));
        grid.add(infoCell("Date d'inscription", insc.getDateFormatee()));
        grid.add(infoCell("ID inscription", insc.getId()));

        // Statut badge
        Color sc = Theme.inscriptionStatutColor(insc.getStatutLabel());
        JPanel statutCell = new JPanel(new BorderLayout(0, 4));
        statutCell.setOpaque(false);
        JLabel statutKey = Theme.mutedLabel("Statut");
        JLabel statutVal = Theme.badge("  " + insc.getStatutLabel() + "  ",
            new Color(sc.getRed(), sc.getGreen(), sc.getBlue(), 30), sc);
        statutCell.add(statutKey, BorderLayout.NORTH);
        statutCell.add(statutVal, BorderLayout.CENTER);
        grid.add(statutCell);

        panel.add(grid, BorderLayout.CENTER);

        // Barre de remplissage
        JPanel progRow = new JPanel(new BorderLayout(8, 0));
        progRow.setOpaque(false);
        Color barColor = d.getTauxRemplissage() >= 100 ? Theme.ROSE
                       : d.getTauxRemplissage() >= 70  ? Theme.AMBER
                       : Theme.GREEN;
        JProgressBar pb = Theme.progressBar(d.getInscrits(), d.getCapaciteMax(), barColor);
        pb.setPreferredSize(new Dimension(0, 8));
        JLabel pct = Theme.mutedLabel(String.format("Taux de remplissage : %.0f%%", d.getTauxRemplissage()));
        progRow.add(pb,  BorderLayout.CENTER);
        progRow.add(pct, BorderLayout.EAST);
        panel.add(progRow, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel infoCell(String key, String val) {
        JPanel cell = new JPanel(new BorderLayout(0, 4));
        cell.setOpaque(false);
        JLabel keyLbl = Theme.mutedLabel(key);
        JLabel valLbl = new JLabel(val);
        valLbl.setFont(Theme.FONT_BOLD);
        valLbl.setForeground(Theme.NAVY);
        cell.add(keyLbl, BorderLayout.NORTH);
        cell.add(valLbl, BorderLayout.CENTER);
        return cell;
    }

    // ── Dialog de détail complet (popup) ──────────────────────────────────
    private void showDetailDialog(Inscription i) {
        Dominante d = i.getDominante();
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════\n");
        sb.append("  DÉTAIL DE L'INSCRIPTION\n");
        sb.append("═══════════════════════════════════════\n\n");
        sb.append("  Étudiant     : ").append(eleve.getNomComplet()).append("\n");
        sb.append("  Promotion    : ").append(eleve.getPromo()).append("\n\n");
        sb.append("  Dominante    : ").append(d.getNom()).append("\n");
        sb.append("  Code         : ").append(d.getCode()).append("\n");
        sb.append("  Département  : ").append(d.getDepartement()).append("\n");
        sb.append("  Places       : ").append(d.getInscrits()).append(" / ").append(d.getCapaciteMax()).append("\n");
        sb.append("  Remplissage  : ").append(String.format("%.0f%%", d.getTauxRemplissage())).append("\n\n");
        sb.append("  Rang du vœu  : Vœu n°").append(i.getRang()).append("\n");
        sb.append("  Date         : ").append(i.getDateFormatee()).append("\n");
        sb.append("  ID           : ").append(i.getId()).append("\n");
        sb.append("  Statut       : ").append(i.getStatutLabel()).append("\n");

        JTextArea area = new JTextArea(sb.toString());
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);
        area.setBackground(Theme.SURFACE);
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(420, 300));

        JOptionPane.showMessageDialog(this, sp,
            "Détail — " + i.getId(), JOptionPane.PLAIN_MESSAGE);
    }

    // ── Refresh ──────────────────────────────────────────────────────────
    public void refresh() {
        tableModel.setRowCount(0);
        List<Inscription> list = ds.getInscriptionsEleve(eleve.getId());

        for (Inscription i : list) {
            tableModel.addRow(new Object[]{
                i.getId(),
                i.getDominante().getNom(),
                i.getDominante().getCode(),
                i.getDominante().getDepartement(),
                i.getRang(),
                i.getDateFormatee(),
                i.getStatutLabel()
            });
        }

        long validees   = list.stream().filter(i -> i.getStatut() == Inscription.Statut.VALIDEE).count();
        long enAttente  = list.stream().filter(i -> i.getStatut() == Inscription.Statut.EN_ATTENTE).count();
        long refusees   = list.stream().filter(i -> i.getStatut() == Inscription.Statut.REFUSEE).count();

        countLabel.setText(String.format("  %d inscription(s) — %d validée(s), %d en attente, %d refusée(s)",
            list.size(), validees, enAttente, refusees));
    }
}
