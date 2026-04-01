package esigelec.ui.admin;

import esigelec.data.DataStore;
import esigelec.model.Utilisateur;
import esigelec.ui.Theme;
import esigelec.ui.auth.LoginFrame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AdminFrame extends JFrame {

    private final Utilisateur admin;
    private JTabbedPane tabs;

    // Panneaux (gardés en référence pour pouvoir les rafraîchir)
    private DashboardPanel dashPanel;
    private DominantesPanel dominantesPanel;
    private ElevesPanel elevesPanel;
    private InscriptionsPanel inscriptionsPanel;

    public AdminFrame(Utilisateur admin) {
        this.admin = admin;
        setTitle("ESIGELEC — Administration");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 760);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        // ── Sidebar gauche ──
        JPanel sidebar = buildSidebar();
        add(sidebar, BorderLayout.WEST);

        // ── Zone centrale : onglets ──
        tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_BOLD);
        tabs.setBackground(Theme.SURFACE);

        dashPanel         = new DashboardPanel(this);
        dominantesPanel   = new DominantesPanel(this);
        elevesPanel       = new ElevesPanel(this);
        inscriptionsPanel = new InscriptionsPanel(this);

        tabs.addTab("📊  Tableau de bord", dashPanel);
        tabs.addTab("🎓  Dominantes",       dominantesPanel);
        tabs.addTab("👥  Étudiants",        elevesPanel);
        tabs.addTab("📋  Inscriptions",     inscriptionsPanel);

        tabs.addChangeListener(e -> refreshCurrentTab());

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
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setOpaque(true);

        // Logo
        JPanel logoPanel = new JPanel(new GridBagLayout());
        logoPanel.setOpaque(false);
        logoPanel.setBorder(BorderFactory.createEmptyBorder(24, 16, 20, 16));

        JLabel logoIcon = new JLabel("🎓", SwingConstants.CENTER);
        logoIcon.setFont(new Font("SansSerif", Font.PLAIN, 28));

        JLabel logoName = new JLabel("ESIGELEC");
        logoName.setFont(new Font("SansSerif", Font.BOLD, 15));
        logoName.setForeground(Color.WHITE);

        JLabel logoSub = new JLabel("Administration");
        logoSub.setFont(Theme.FONT_SMALL);
        logoSub.setForeground(new Color(0xffffff60, true));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx=0; gc.gridy=0; gc.insets=new Insets(0,0,6,0);
        logoPanel.add(logoIcon, gc);
        gc.gridy=1; gc.insets=new Insets(0,0,2,0);
        logoPanel.add(logoName, gc);
        gc.gridy=2;
        logoPanel.add(logoSub, gc);

        // Menu nav (synchronisé avec les onglets)
        JPanel nav = new JPanel(new GridLayout(0, 1, 0, 2));
        nav.setOpaque(false);
        nav.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        String[][] items = {
            {"📊", "Tableau de bord"},
            {"🎓", "Dominantes"},
            {"👥", "Étudiants"},
            {"📋", "Inscriptions"}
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

        // Footer sidebar : infos admin + déconnexion
        JPanel footer = new JPanel(new GridBagLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(12, 14, 16, 14));

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0xffffff20, true));

        JLabel nameLabel = new JLabel(admin.getNomComplet());
        nameLabel.setFont(Theme.FONT_BOLD);
        nameLabel.setForeground(new Color(0xffffffcc, true));

        JLabel roleLabel = new JLabel("Administrateur");
        roleLabel.setFont(Theme.FONT_SMALL);
        roleLabel.setForeground(new Color(0xffffff60, true));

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

        GridBagConstraints fc = new GridBagConstraints();
        fc.fill = GridBagConstraints.HORIZONTAL;
        fc.weightx = 1; fc.gridx = 0;
        fc.gridy=0; fc.insets=new Insets(0,0,8,0);
        footer.add(sep, fc);
        fc.gridy=1; fc.insets=new Insets(0,0,2,0);
        footer.add(nameLabel, fc);
        fc.gridy=2; fc.insets=new Insets(0,0,8,0);
        footer.add(roleLabel, fc);
        fc.gridy=3;
        footer.add(logoutBtn, fc);

        sidebar.add(logoPanel, BorderLayout.NORTH);
        sidebar.add(nav,       BorderLayout.CENTER);
        sidebar.add(footer,    BorderLayout.SOUTH);
        return sidebar;
    }

    /** Appelé à chaque changement d'onglet pour rafraîchir les données */
    public void refreshCurrentTab() {
        switch (tabs.getSelectedIndex()) {
            case 0 -> dashPanel.refresh();
            case 1 -> dominantesPanel.refresh();
            case 2 -> elevesPanel.refresh();
            case 3 -> inscriptionsPanel.refresh();
        }
    }

    /** Permet aux sous-panneaux de provoquer un refresh global */
    public void refreshAll() {
        dashPanel.refresh();
        dominantesPanel.refresh();
        elevesPanel.refresh();
        inscriptionsPanel.refresh();
    }
}
