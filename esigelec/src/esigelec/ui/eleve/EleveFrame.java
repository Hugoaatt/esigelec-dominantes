package esigelec.ui.eleve;

import esigelec.model.Utilisateur;
import esigelec.ui.Theme;
import esigelec.ui.auth.LoginFrame;

import javax.swing.*;
import java.awt.*;

public class EleveFrame extends JFrame {

    private final Utilisateur eleve;
    private JTabbedPane tabs;

    private EleveAccueilPanel   accueilPanel;
    private EleveDominantesPanel dominantesPanel;
    private EleveInscriptionsPanel inscriptionsPanel;

    public EleveFrame(Utilisateur eleve) {
        this.eleve = eleve;
        setTitle("ESIGELEC — Espace Étudiant : " + eleve.getNomComplet());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 700);
        setMinimumSize(new Dimension(800, 560));
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        // Sidebar
        add(buildSidebar(), BorderLayout.WEST);

        // Onglets
        tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_BOLD);
        tabs.setBackground(Theme.SURFACE);

        accueilPanel       = new EleveAccueilPanel(eleve, this);
        dominantesPanel    = new EleveDominantesPanel(eleve, this);
        inscriptionsPanel  = new EleveInscriptionsPanel(eleve, this);

        tabs.addTab("🏠  Accueil",       accueilPanel);
        tabs.addTab("🎓  Dominantes",    dominantesPanel);
        tabs.addTab("📋  Mes Inscriptions", inscriptionsPanel);

        tabs.addChangeListener(e -> refreshCurrent());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Theme.NAVY);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        sidebar.setLayout(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(195, 0));
        sidebar.setOpaque(true);

        // Logo
        JPanel logoPanel = new JPanel(new GridBagLayout());
        logoPanel.setOpaque(false);
        logoPanel.setBorder(BorderFactory.createEmptyBorder(22, 14, 18, 14));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx=0; gc.fill=GridBagConstraints.HORIZONTAL; gc.weightx=1;

        JLabel logoIcon = new JLabel("🎓", SwingConstants.CENTER);
        logoIcon.setFont(new Font("SansSerif", Font.PLAIN, 26));
        gc.gridy=0; gc.insets=new Insets(0,0,6,0);
        logoPanel.add(logoIcon, gc);

        JLabel logoName = new JLabel("ESIGELEC", SwingConstants.CENTER);
        logoName.setFont(new Font("SansSerif", Font.BOLD, 14));
        logoName.setForeground(Color.WHITE);
        gc.gridy=1; gc.insets=new Insets(0,0,2,0);
        logoPanel.add(logoName, gc);

        JLabel logoSub = new JLabel("Espace Étudiant", SwingConstants.CENTER);
        logoSub.setFont(Theme.FONT_SMALL);
        logoSub.setForeground(new Color(0xffffff60, true));
        gc.gridy=2;
        logoPanel.add(logoSub, gc);

        // Carte étudiant dans la sidebar
        JPanel eleveCard = new JPanel(new GridBagLayout());
        eleveCard.setOpaque(false);
        eleveCard.setBorder(BorderFactory.createEmptyBorder(4, 10, 10, 10));

        JPanel avatarBox = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.TEAL);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 16));
                String initials = eleve.getPrenom().substring(0,1) + eleve.getNom().substring(0,1);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(initials, (getWidth()-fm.stringWidth(initials))/2,
                              (getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
        };
        avatarBox.setOpaque(false);
        avatarBox.setPreferredSize(new Dimension(48, 48));

        GridBagConstraints ec = new GridBagConstraints();
        ec.gridx=0; ec.gridy=0; ec.insets=new Insets(0,0,8,0);
        eleveCard.add(avatarBox, ec);

        JLabel nameLabel = new JLabel(eleve.getNomComplet(), SwingConstants.CENTER);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        nameLabel.setForeground(new Color(0xffffffcc, true));
        ec.gridy=1; ec.insets=new Insets(0,0,2,0);
        eleveCard.add(nameLabel, ec);

        JLabel promoLabel = new JLabel(eleve.getPromo() != null ? eleve.getPromo() : "", SwingConstants.CENTER);
        promoLabel.setFont(Theme.FONT_SMALL);
        promoLabel.setForeground(new Color(0xffffff60, true));
        ec.gridy=2; ec.insets=new Insets(0,0,0,0);
        eleveCard.add(promoLabel, ec);

        // Nav
        JPanel nav = new JPanel(new GridLayout(0, 1, 0, 2));
        nav.setOpaque(false);
        nav.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        String[][] items = {
            {"🏠", "Accueil"},
            {"🎓", "Dominantes"},
            {"📋", "Mes Inscriptions"}
        };
        for (int i = 0; i < items.length; i++) {
            final int idx = i;
            JButton btn = new JButton(items[i][0] + "  " + items[i][1]);
            btn.setFont(Theme.FONT_BODY);
            btn.setForeground(new Color(0xffffff99, true));
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setOpaque(false);
            btn.setBorderPainted(false);
            btn.setContentAreaFilled(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            btn.addActionListener(e -> tabs.setSelectedIndex(idx));
            nav.add(btn);
        }

        // Footer
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(10, 14, 16, 14));

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0xffffff20, true));

        JButton logoutBtn = new JButton("Déconnexion");
        logoutBtn.setFont(Theme.FONT_SMALL);
        logoutBtn.setForeground(Theme.ROSE);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        footer.add(sep, BorderLayout.NORTH);
        footer.add(logoutBtn, BorderLayout.SOUTH);

        sidebar.add(logoPanel,  BorderLayout.NORTH);
        JPanel middle = new JPanel(new BorderLayout());
        middle.setOpaque(false);
        middle.add(eleveCard, BorderLayout.NORTH);
        middle.add(nav,       BorderLayout.CENTER);
        sidebar.add(middle, BorderLayout.CENTER);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    public void refreshCurrent() {
        switch (tabs.getSelectedIndex()) {
            case 0 -> accueilPanel.refresh();
            case 1 -> dominantesPanel.refresh();
            case 2 -> inscriptionsPanel.refresh();
        }
    }

    public void refreshAll() {
        accueilPanel.refresh();
        dominantesPanel.refresh();
        inscriptionsPanel.refresh();
    }
}
