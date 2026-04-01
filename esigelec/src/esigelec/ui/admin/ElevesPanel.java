package esigelec.ui.admin;

import esigelec.data.DataStore;
import esigelec.model.*;
import esigelec.ui.Theme;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class ElevesPanel extends JPanel {

    private final AdminFrame parent;
    private final DataStore  ds = DataStore.getInstance();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private JLabel countLabel;

    public ElevesPanel(AdminFrame parent) {
        this.parent = parent;
        setBackground(Theme.SURFACE);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(Theme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(22, 24, 24, 24));

        // Titre
        JPanel hdr = new JPanel(new BorderLayout(10, 0));
        hdr.setOpaque(false);
        JLabel title = Theme.titleLabel("Gestion des Étudiants");
        JLabel sub   = Theme.mutedLabel("Liste des étudiants inscrits sur la plateforme");
        JPanel tb = new JPanel(new GridLayout(2,1,0,2)); tb.setOpaque(false);
        tb.add(title); tb.add(sub);
        hdr.add(tb, BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        searchField = Theme.styledField(14);
        searchField.setToolTipText("Rechercher...");
        JButton addBtn = Theme.primaryButton("+ Ajouter");
        JButton delBtn = Theme.dangerButton("🗑 Supprimer");
        JButton planningBtn = Theme.secondaryButton("📅 Planning");
        btns.add(searchField);
        btns.add(planningBtn);
        btns.add(delBtn);
        btns.add(addBtn);
        hdr.add(btns, BorderLayout.EAST);
        content.add(hdr, BorderLayout.NORTH);

        // Table
        String[] cols = {"Prénom", "Nom", "Email", "Promotion", "Inscriptions", "Statut"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = Theme.styledTable(tableModel);

        // Renderer colonne Statut
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                String s = val != null ? val.toString() : "";
                l.setForeground(s.equals("✅ Inscrit") ? Theme.GREEN : Theme.ROSE);
                l.setFont(new Font("SansSerif", Font.BOLD, 11));
                return l;
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        content.add(sp, BorderLayout.CENTER);

        countLabel = Theme.mutedLabel("");
        content.add(countLabel, BorderLayout.SOUTH);

        // Filtrage en temps réel
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshFilter(); }
        });

        addBtn.addActionListener(e -> showAddDialog());

        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez un étudiant."); return; }
            String email = (String) tableModel.getValueAt(row, 2);
            ds.getEleves().stream().filter(u -> u.getEmail().equals(email)).findFirst()
                .ifPresent(u -> {
                    int ok = JOptionPane.showConfirmDialog(this,
                        "Supprimer l'étudiant " + u.getNomComplet() + " ?",
                        "Confirmation", JOptionPane.YES_NO_OPTION);
                    if (ok == JOptionPane.YES_OPTION) {
                        ds.supprimerUtilisateur(u.getId());
                        parent.refreshAll();
                    }
                });
        });

        planningBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez un étudiant."); return; }
            String email = (String) tableModel.getValueAt(row, 2);
            ds.getEleves().stream().filter(u -> u.getEmail().equals(email)).findFirst()
                .ifPresent(this::showPlanningDialog);
        });

        add(content, BorderLayout.CENTER);
        refresh();
    }

    private void showAddDialog() {
        JTextField prenomF = Theme.styledField(14);
        JTextField nomF    = Theme.styledField(14);
        JTextField emailF  = Theme.styledField(20);
        JTextField mdpF    = Theme.styledField(12);
        JTextField promoF  = Theme.styledField(10);
        promoF.setText("4A TIC");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Prénom :")); form.add(prenomF);
        form.add(new JLabel("Nom :"));   form.add(nomF);
        form.add(new JLabel("Email :")); form.add(emailF);
        form.add(new JLabel("Mot de passe :")); form.add(mdpF);
        form.add(new JLabel("Promotion :")); form.add(promoF);

        int res = JOptionPane.showConfirmDialog(this, form, "Nouvel Étudiant",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        String prenom = prenomF.getText().trim();
        String nom    = nomF.getText().trim();
        String email  = emailF.getText().trim();
        String mdp    = mdpF.getText().trim();
        String promo  = promoF.getText().trim();

        if (prenom.isEmpty() || nom.isEmpty() || email.isEmpty() || mdp.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tous les champs sont obligatoires.");
            return;
        }

        String id = "u" + System.currentTimeMillis();
        ds.ajouterUtilisateur(new Utilisateur(id, nom, prenom, email, mdp,
                Utilisateur.Role.ELEVE, promo));
        parent.refreshAll();
    }

    private void showPlanningDialog(Utilisateur eleve) {
        List<Inscription> insc = ds.getInscriptionsEleve(eleve.getId());
        StringBuilder sb = new StringBuilder();
        sb.append("Planning de ").append(eleve.getNomComplet()).append(" (").append(eleve.getPromo()).append(")\n\n");
        if (insc.isEmpty()) {
            sb.append("Aucune inscription enregistrée.");
        } else {
            for (Inscription i : insc) {
                sb.append("  • ").append(i.getDominante().getNom())
                  .append(" [").append(i.getStatutLabel()).append("]")
                  .append(" — ").append(i.getDateFormatee()).append("\n");
            }
        }
        JOptionPane.showMessageDialog(this, sb.toString(),
                "Planning — " + eleve.getNomComplet(), JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshFilter() {
        String q = searchField.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        for (Utilisateur u : ds.getEleves()) {
            if (q.isEmpty() || u.getNomComplet().toLowerCase().contains(q)
                    || u.getEmail().toLowerCase().contains(q)
                    || (u.getPromo() != null && u.getPromo().toLowerCase().contains(q))) {
                addRow(u);
            }
        }
    }

    private void addRow(Utilisateur u) {
        List<Inscription> insc = ds.getInscriptionsEleve(u.getId());
        String statut = insc.isEmpty() ? "❌ Sans session" : "✅ Inscrit (" + insc.size() + ")";
        tableModel.addRow(new Object[]{
            u.getPrenom(), u.getNom(), u.getEmail(), u.getPromo(), insc.size(), statut
        });
    }

    public void refresh() {
        tableModel.setRowCount(0);
        for (Utilisateur u : ds.getEleves()) addRow(u);
        countLabel.setText("  " + ds.getEleves().size() + " étudiant(s) — "
            + ds.getElevesSansInscription().size() + " sans session");
    }
}
