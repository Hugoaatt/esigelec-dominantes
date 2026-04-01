package esigelec.ui.admin;

import esigelec.data.DataStore;
import esigelec.model.*;
import esigelec.ui.Theme;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class InscriptionsPanel extends JPanel {

    private final AdminFrame parent;
    private final DataStore  ds = DataStore.getInstance();
    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel countLabel;

    public InscriptionsPanel(AdminFrame parent) {
        this.parent = parent;
        setBackground(Theme.SURFACE);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Theme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(22, 24, 24, 24));

        // Titre + actions
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);
        JLabel title = Theme.titleLabel("Gestion des Inscriptions");
        JLabel sub   = Theme.mutedLabel("Valider, refuser ou supprimer les demandes d'inscription");
        JPanel tb = new JPanel(new GridLayout(2,1,0,2)); tb.setOpaque(false);
        tb.add(title); tb.add(sub);
        hdr.add(tb, BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton valBtn  = Theme.primaryButton("✅ Valider");
        JButton refBtn  = Theme.dangerButton("❌ Refuser");
        JButton supBtn  = Theme.secondaryButton("🗑 Supprimer");
        JButton addBtn  = Theme.secondaryButton("+ Inscrire manuellement");
        btns.add(addBtn);
        btns.add(supBtn);
        btns.add(refBtn);
        btns.add(valBtn);
        hdr.add(btns, BorderLayout.EAST);
        content.add(hdr, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Étudiant", "Dominante", "Rang", "Date", "Statut"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = Theme.styledTable(tableModel);
        table.getColumnModel().getColumn(0).setMaxWidth(80);
        table.getColumnModel().getColumn(3).setMaxWidth(50);
        table.getColumnModel().getColumn(5).setMaxWidth(100);

        // Renderer Statut
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                l.setForeground(Theme.inscriptionStatutColor(val != null ? val.toString() : ""));
                l.setFont(new Font("SansSerif", Font.BOLD, 11));
                return l;
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        content.add(sp, BorderLayout.CENTER);

        countLabel = Theme.mutedLabel("");
        content.add(countLabel, BorderLayout.SOUTH);

        // Actions
        valBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une inscription."); return; }
            String id = (String) tableModel.getValueAt(row, 0);
            ds.validerInscription(id);
            parent.refreshAll();
        });

        refBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une inscription."); return; }
            String id = (String) tableModel.getValueAt(row, 0);
            ds.refuserInscription(id);
            parent.refreshAll();
        });

        supBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une inscription."); return; }
            String id = (String) tableModel.getValueAt(row, 0);
            int ok = JOptionPane.showConfirmDialog(this, "Supprimer cette inscription ?",
                    "Confirmation", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                ds.supprimerInscription(id);
                parent.refreshAll();
            }
        });

        addBtn.addActionListener(e -> showManualAddDialog());

        add(content, BorderLayout.CENTER);
        refresh();
    }

    private void showManualAddDialog() {
        // Sélecteur élève
        List<Utilisateur> eleves = ds.getEleves();
        JComboBox<Utilisateur> eleveBox = new JComboBox<>(eleves.toArray(new Utilisateur[0]));
        eleveBox.setRenderer((list, val, idx, sel, foc) -> {
            JLabel l = new JLabel(val == null ? "" : val.getNomComplet() + " (" + val.getPromo() + ")");
            l.setFont(Theme.FONT_BODY);
            return l;
        });

        // Sélecteur dominante
        List<Dominante> doms = ds.getDominantes();
        JComboBox<Dominante> domBox = new JComboBox<>(doms.toArray(new Dominante[0]));

        JSpinner rangSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 3, 1));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Étudiant :")); form.add(eleveBox);
        form.add(new JLabel("Dominante :")); form.add(domBox);
        form.add(new JLabel("Rang du vœu :")); form.add(rangSpinner);

        int res = JOptionPane.showConfirmDialog(this, form, "Inscription manuelle",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        Utilisateur eleve = (Utilisateur) eleveBox.getSelectedItem();
        Dominante dom     = (Dominante)   domBox.getSelectedItem();
        int rang = (Integer) rangSpinner.getValue();

        if (eleve == null || dom == null) return;

        String result = ds.ajouterInscription(eleve.getId(), dom.getId(), rang);
        if (result.startsWith("OK")) {
            JOptionPane.showMessageDialog(this, "Inscription ajoutée avec succès !");
        } else {
            JOptionPane.showMessageDialog(this, result, "Erreur", JOptionPane.WARNING_MESSAGE);
        }
        parent.refreshAll();
    }

    public void refresh() {
        tableModel.setRowCount(0);
        List<Inscription> list = ds.getInscriptions();
        for (Inscription i : list) {
            tableModel.addRow(new Object[]{
                i.getId(),
                i.getEleve().getNomComplet(),
                i.getDominante().getNom(),
                "Vœu " + i.getRang(),
                i.getDateFormatee(),
                i.getStatutLabel()
            });
        }
        long val = list.stream().filter(i -> i.getStatut() == Inscription.Statut.VALIDEE).count();
        long att = list.stream().filter(i -> i.getStatut() == Inscription.Statut.EN_ATTENTE).count();
        countLabel.setText("  " + list.size() + " inscription(s) — " + val + " validée(s), " + att + " en attente");
    }
}
