package esigelec.ui.eleve;

import esigelec.data.DataStore;
import esigelec.model.*;
import esigelec.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class EleveAccueilPanel extends JPanel {

    private final Utilisateur eleve;
    private final EleveFrame  parent;
    private final DataStore   ds = DataStore.getInstance();

    private JLabel nbInscLabel, statutLabel;
    private JPanel inscListPanel;

    public EleveAccueilPanel(Utilisateur eleve, EleveFrame parent) {
        this.eleve = eleve;
        this.parent = parent;
        setBackground(Theme.SURFACE);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Theme.SURFACE);
        content.setBorder(BorderFactory.createEmptyBorder(24, 26, 26, 26));

        // Bienvenue
        JPanel welcomeCard = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, Theme.NAVY, getWidth(), 0, new Color(0x253152));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            }
        };
        welcomeCard.setOpaque(false);
        welcomeCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        welcomeCard.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        GridBagConstraints wc = new GridBagConstraints();
        wc.fill = GridBagConstraints.HORIZONTAL; wc.weightx = 1; wc.gridx = 0;

        JLabel greetLbl = new JLabel("👋  Bonjour, " + eleve.getPrenom() + " !");
        greetLbl.setFont(new Font("SansSerif", Font.BOLD, 22));
        greetLbl.setForeground(Color.WHITE);
        wc.gridy=0; wc.insets=new Insets(0,0,4,0);
        welcomeCard.add(greetLbl, wc);

        JLabel greetSub = new JLabel("Promotion " + eleve.getPromo() + "  ·  " + eleve.getEmail());
        greetSub.setFont(Theme.FONT_BODY);
        greetSub.setForeground(new Color(0xffffffaa, true));
        wc.gridy=1;
        welcomeCard.add(greetSub, wc);

        content.add(welcomeCard);
        content.add(Box.createVerticalStrut(20));

        // Mini KPI
        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 12, 0));
        kpiRow.setOpaque(false);
        kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        nbInscLabel = new JLabel("0");
        nbInscLabel.setFont(Theme.FONT_KPI);
        nbInscLabel.setForeground(Theme.TEAL);

        statutLabel = new JLabel("—");
        statutLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        statutLabel.setForeground(Theme.AMBER);

        JLabel domCount = new JLabel("14");
        domCount.setFont(Theme.FONT_KPI);
        domCount.setForeground(Theme.BLUE);

        kpiRow.add(miniKpi(nbInscLabel, "Mes inscriptions", Theme.TEAL));
        kpiRow.add(miniKpi(statutLabel, "Statut principal", Theme.AMBER));
        kpiRow.add(miniKpi(domCount, "Dominantes disponibles", Theme.BLUE));
        content.add(kpiRow);
        content.add(Box.createVerticalStrut(20));

        // Mes inscriptions
        JLabel myTitle = Theme.h2Label("📋  Mes Inscriptions");
        myTitle.setAlignmentX(LEFT_ALIGNMENT);
        content.add(myTitle);
        content.add(Box.createVerticalStrut(10));

        inscListPanel = new JPanel();
        inscListPanel.setLayout(new BoxLayout(inscListPanel, BoxLayout.Y_AXIS));
        inscListPanel.setOpaque(false);
        content.add(inscListPanel);
        content.add(Box.createVerticalStrut(14));

        // Bouton accès rapide aux dominantes
        JButton exploreBtn = Theme.primaryButton("🔍  Explorer les dominantes disponibles");
        exploreBtn.setAlignmentX(LEFT_ALIGNMENT);
        exploreBtn.addActionListener(e -> parent.refreshCurrent()); // passe à l'onglet 1
        content.add(exploreBtn);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    private JPanel miniKpi(JLabel valLabel, String libelle, Color accent) {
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
        gc.fill=GridBagConstraints.HORIZONTAL; gc.weightx=1; gc.gridx=0;
        gc.gridy=0; gc.insets=new Insets(4,0,6,0);
        JLabel lib = Theme.mutedLabel(libelle);
        card.add(lib, gc);
        gc.gridy=1;
        card.add(valLabel, gc);
        return card;
    }

    public void refresh() {
        List<Inscription> insc = ds.getInscriptionsEleve(eleve.getId());
        nbInscLabel.setText(String.valueOf(insc.size()));

        if (insc.isEmpty()) {
            statutLabel.setText("Aucune");
            statutLabel.setForeground(Theme.ROSE);
        } else {
            Inscription first = insc.get(0);
            statutLabel.setText(first.getStatutLabel());
            statutLabel.setForeground(Theme.inscriptionStatutColor(first.getStatutLabel()));
        }

        inscListPanel.removeAll();
        if (insc.isEmpty()) {
            JLabel empty = Theme.mutedLabel("  Aucune inscription — explorez les dominantes ci-dessous.");
            inscListPanel.add(empty);
        } else {
            for (Inscription i : insc) {
                inscListPanel.add(buildInscCard(i));
                inscListPanel.add(Box.createVerticalStrut(8));
            }
        }
        inscListPanel.revalidate();
        inscListPanel.repaint();
    }

    private JPanel buildInscCard(Inscription i) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(Theme.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1, true),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        // Pastille couleur
        JPanel dot = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.decode(i.getDominante().getCouleur()));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            }
        };
        dot.setPreferredSize(new Dimension(6, 0));
        dot.setOpaque(false);

        // Info
        JPanel info = new JPanel(new GridLayout(2, 1, 0, 2));
        info.setOpaque(false);
        JLabel name = new JLabel(i.getDominante().getNom());
        name.setFont(Theme.FONT_BOLD);
        name.setForeground(Theme.NAVY);
        JLabel details = Theme.mutedLabel("Vœu n°" + i.getRang() + "  ·  " + i.getDateFormatee()
                + "  ·  " + i.getDominante().getCode());
        info.add(name);
        info.add(details);

        // Badge statut
        Color bColor = Theme.inscriptionStatutColor(i.getStatutLabel());
        JLabel badge = Theme.badge(i.getStatutLabel(), new Color(bColor.getRed(), bColor.getGreen(), bColor.getBlue(), 30), bColor);

        card.add(dot,   BorderLayout.WEST);
        card.add(info,  BorderLayout.CENTER);
        card.add(badge, BorderLayout.EAST);
        return card;
    }
}
