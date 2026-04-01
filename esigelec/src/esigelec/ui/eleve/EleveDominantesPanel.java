package esigelec.ui.eleve;

import esigelec.data.DataStore;
import esigelec.model.*;
import esigelec.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class EleveDominantesPanel extends JPanel {

    private final Utilisateur eleve;
    private final EleveFrame  parent;
    private final DataStore   ds = DataStore.getInstance();

    private JPanel cardsGrid;
    private JTextField searchField;
    private JComboBox<String> filterDept;
    private JLabel countLabel;

    public EleveDominantesPanel(Utilisateur eleve, EleveFrame parent) {
        this.eleve = eleve;
        this.parent = parent;
        setBackground(Theme.SURFACE);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 14));
        wrapper.setBackground(Theme.SURFACE);
        wrapper.setBorder(BorderFactory.createEmptyBorder(22, 26, 26, 26));

        // ── Titre + filtres ──
        JPanel hdr = new JPanel(new BorderLayout(10, 0));
        hdr.setOpaque(false);
        JLabel title = Theme.titleLabel("Toutes les Dominantes");
        JLabel sub   = Theme.mutedLabel("14 dominantes ESIGELEC Rouen — cliquez pour vous inscrire");
        JPanel tb = new JPanel(new GridLayout(2,1,0,2)); tb.setOpaque(false);
        tb.add(title); tb.add(sub);
        hdr.add(tb, BorderLayout.WEST);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filters.setOpaque(false);
        searchField = Theme.styledField(12);
        searchField.setToolTipText("Rechercher...");
        filterDept = new JComboBox<>(new String[]{
            "Tous les départements",
            "Info & Télécom",
            "Systèmes Embarqués",
            "Génie Élec. & Énergies",
            "Élec. & Télécom",
            "Humanités, Langues & Gestion"
        });
        filterDept.setFont(Theme.FONT_BODY);
        filters.add(searchField);
        filters.add(filterDept);
        hdr.add(filters, BorderLayout.EAST);
        wrapper.add(hdr, BorderLayout.NORTH);

        // ── Grille de cartes ──
        cardsGrid = new JPanel(new GridLayout(0, 2, 12, 12));
        cardsGrid.setOpaque(false);

        JScrollPane scroll = new JScrollPane(cardsGrid);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        wrapper.add(scroll, BorderLayout.CENTER);

        countLabel = Theme.mutedLabel("");
        wrapper.add(countLabel, BorderLayout.SOUTH);

        // Filtres dynamiques
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshFilter(); }
        });
        filterDept.addActionListener(e -> refreshFilter());

        add(wrapper, BorderLayout.CENTER);
        refresh();
    }

    private void refreshFilter() {
        String q    = searchField.getText().trim().toLowerCase();
        String dept = (String) filterDept.getSelectedItem();

        cardsGrid.removeAll();
        int count = 0;
        for (Dominante d : ds.getDominantes()) {
            boolean matchQ = q.isEmpty()
                    || d.getNom().toLowerCase().contains(q)
                    || d.getCode().toLowerCase().contains(q);
            boolean matchD = dept.equals("Tous les départements")
                    || d.getDepartement().equals(dept);
            if (matchQ && matchD) {
                cardsGrid.add(buildCard(d));
                count++;
            }
        }
        countLabel.setText("  " + count + " dominante(s) affichée(s)");
        cardsGrid.revalidate();
        cardsGrid.repaint();
    }

    private JPanel buildCard(Dominante d) {
        boolean dejaInscrit = ds.eleveDejaInscrit(eleve.getId(), d.getId());
        boolean complet     = d.estComplet();
        boolean fermee      = !d.estOuverte();

        JPanel card = new JPanel(new BorderLayout(0, 8)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                // Bande colorée en haut
                g2.setColor(Color.decode(d.getCouleur()));
                g2.fillRoundRect(0, 0, getWidth(), 5, 12, 12);
                g2.fillRect(0, 3, getWidth(), 5);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1, true),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        // ── En-tête carte ──
        JPanel cardHdr = new JPanel(new BorderLayout(6, 0));
        cardHdr.setOpaque(false);

        JLabel codeBadge = new JLabel(d.getCode());
        codeBadge.setFont(new Font("SansSerif", Font.BOLD, 11));
        codeBadge.setForeground(Color.decode(d.getCouleur()));
        codeBadge.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.decode(d.getCouleur()), 1, true),
            BorderFactory.createEmptyBorder(2, 7, 2, 7)
        ));

        JLabel statutBadge = Theme.badge(d.getStatut(),
            new Color(Theme.statutColor(d.getStatut()).getRed(),
                      Theme.statutColor(d.getStatut()).getGreen(),
                      Theme.statutColor(d.getStatut()).getBlue(), 28),
            Theme.statutColor(d.getStatut()));

        cardHdr.add(codeBadge,   BorderLayout.WEST);
        cardHdr.add(statutBadge, BorderLayout.EAST);
        card.add(cardHdr, BorderLayout.NORTH);

        // ── Corps ──
        JPanel body = new JPanel(new GridLayout(0, 1, 0, 4));
        body.setOpaque(false);

        JLabel nomLbl = new JLabel("<html><b>" + d.getNom() + "</b></html>");
        nomLbl.setFont(Theme.FONT_H3);
        nomLbl.setForeground(Theme.NAVY);

        JLabel deptLbl = Theme.mutedLabel("📂  " + d.getDepartement());

        // Barre de remplissage
        JPanel progRow = new JPanel(new BorderLayout(6, 0));
        progRow.setOpaque(false);
        Color barColor = d.getTauxRemplissage() >= 100 ? Theme.ROSE
                       : d.getTauxRemplissage() >= 70  ? Theme.AMBER
                       : Theme.GREEN;
        JProgressBar pb = Theme.progressBar(d.getInscrits(), d.getCapaciteMax(), barColor);
        JLabel progLbl = Theme.mutedLabel(d.getInscrits() + " / " + d.getCapaciteMax());
        progRow.add(pb,       BorderLayout.CENTER);
        progRow.add(progLbl,  BorderLayout.EAST);

        body.add(nomLbl);
        body.add(deptLbl);
        body.add(Box.createVerticalStrut(4));
        body.add(progRow);
        card.add(body, BorderLayout.CENTER);

        // ── Bouton inscription ──
        JPanel foot = new JPanel(new BorderLayout());
        foot.setOpaque(false);

        JButton inscBtn;
        if (dejaInscrit) {
            inscBtn = Theme.secondaryButton("✅ Déjà inscrit");
            inscBtn.setEnabled(false);
        } else if (complet || fermee) {
            inscBtn = Theme.secondaryButton("🔒 " + (complet ? "Complet" : "Clôturée"));
            inscBtn.setEnabled(false);
        } else {
            inscBtn = Theme.primaryButton("S'inscrire →");
            inscBtn.addActionListener(e -> inscrire(d));
        }
        foot.add(inscBtn, BorderLayout.EAST);
        card.add(foot, BorderLayout.SOUTH);

        return card;
    }

    private void inscrire(Dominante d) {
        // Choisir le rang
        String[] rangs = {"1er vœu", "2e vœu", "3e vœu"};
        String choix = (String) JOptionPane.showInputDialog(this,
            "Inscrire à : " + d.getNom() + "\n\nChoisissez le rang de ce vœu :",
            "Inscription", JOptionPane.QUESTION_MESSAGE, null, rangs, rangs[0]);

        if (choix == null) return;
        int rang = switch (choix) {
            case "2e vœu" -> 2;
            case "3e vœu" -> 3;
            default       -> 1;
        };

        String result = ds.ajouterInscription(eleve.getId(), d.getId(), rang);
        if (result.startsWith("OK")) {
            JOptionPane.showMessageDialog(this,
                "✅ Inscription enregistrée pour :\n" + d.getNom() + "\n\nStatut : En attente de validation.",
                "Inscription réussie", JOptionPane.INFORMATION_MESSAGE);
            parent.refreshAll();
        } else {
            JOptionPane.showMessageDialog(this, result, "Erreur", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void refresh() {
        refreshFilter();
    }
}
