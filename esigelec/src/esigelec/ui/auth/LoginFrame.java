package esigelec.ui.auth;

import esigelec.data.DataStore;
import esigelec.model.Utilisateur;
import esigelec.ui.Theme;
import esigelec.ui.admin.AdminFrame;
import esigelec.ui.eleve.EleveFrame;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Optional;

public class LoginFrame extends JFrame {

    private JTextField    emailField;
    private JPasswordField passField;
    private JLabel        errorLabel;

    public LoginFrame() {
        setTitle("ESIGELEC — Connexion");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setSize(440, 560);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        // Panneau principal avec fond dégradé
        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, Theme.NAVY, 0, getHeight(), Theme.NAVY_LIGHT);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        // ── Header logo ──
        JPanel header = new JPanel(new GridBagLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(40, 30, 10, 30));

        JPanel logoBox = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.TEAL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 28));
                FontMetrics fm = g2.getFontMetrics();
                String t = "🎓";
                g2.drawString(t, (getWidth() - fm.stringWidth(t)) / 2,
                              (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }
        };
        logoBox.setOpaque(false);
        logoBox.setPreferredSize(new Dimension(64, 64));

        JLabel schoolLabel = new JLabel("ESIGELEC Rouen", SwingConstants.CENTER);
        schoolLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        schoolLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Plateforme de gestion des dominantes", SwingConstants.CENTER);
        subtitleLabel.setFont(Theme.FONT_SUB);
        subtitleLabel.setForeground(new Color(0xffffff80, true));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 0; gc.insets = new Insets(0,0,12,0);
        header.add(logoBox, gc);
        gc.gridy = 1; gc.insets = new Insets(0,0,4,0);
        header.add(schoolLabel, gc);
        gc.gridy = 2;
        header.add(subtitleLabel, gc);

        // ── Formulaire ──
        JPanel formCard = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            }
        };
        formCard.setLayout(new GridBagLayout());
        formCard.setOpaque(false);
        formCard.setBorder(BorderFactory.createEmptyBorder(30, 36, 30, 36));

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;

        // Titre connexion
        JLabel loginTitle = new JLabel("Connexion");
        loginTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        loginTitle.setForeground(Theme.NAVY);
        c.gridx=0; c.gridy=0; c.insets = new Insets(0,0,4,0);
        formCard.add(loginTitle, c);

        JLabel loginSub = new JLabel("Entrez vos identifiants ESIGELEC");
        loginSub.setFont(Theme.FONT_SMALL);
        loginSub.setForeground(Theme.TEXT_MUTED);
        c.gridy=1; c.insets = new Insets(0,0,24,0);
        formCard.add(loginSub, c);

        // Email
        JLabel emailLbl = new JLabel("Adresse e-mail");
        emailLbl.setFont(Theme.FONT_BOLD);
        emailLbl.setForeground(Theme.NAVY);
        c.gridy=2; c.insets = new Insets(0,0,6,0);
        formCard.add(emailLbl, c);

        emailField = Theme.styledField(20);
        emailField.setText("admin@esigelec.fr");
        c.gridy=3; c.insets = new Insets(0,0,16,0);
        formCard.add(emailField, c);

        // Mot de passe
        JLabel passLbl = new JLabel("Mot de passe");
        passLbl.setFont(Theme.FONT_BOLD);
        passLbl.setForeground(Theme.NAVY);
        c.gridy=4; c.insets = new Insets(0,0,6,0);
        formCard.add(passLbl, c);

        passField = Theme.styledPassField(20);
        passField.setText("admin123");
        c.gridy=5; c.insets = new Insets(0,0,8,0);
        formCard.add(passField, c);

        // Erreur
        errorLabel = new JLabel("");
        errorLabel.setFont(Theme.FONT_SMALL);
        errorLabel.setForeground(Theme.ROSE);
        c.gridy=6; c.insets = new Insets(0,0,16,0);
        formCard.add(errorLabel, c);

        // Bouton connexion
        JButton loginBtn = Theme.primaryButton("Se connecter");
        loginBtn.setPreferredSize(new Dimension(0, 42));
        c.gridy=7; c.insets = new Insets(0,0,20,0);
        formCard.add(loginBtn, c);

        // Séparateur comptes de démo
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.BORDER);
        c.gridy=8; c.insets = new Insets(0,0,12,0);
        formCard.add(sep, c);

        JLabel demoLbl = new JLabel("Comptes de démonstration :");
        demoLbl.setFont(Theme.FONT_SMALL);
        demoLbl.setForeground(Theme.TEXT_MUTED);
        c.gridy=9; c.insets = new Insets(0,0,6,0);
        formCard.add(demoLbl, c);

        // Boutons démo rapide
        JPanel demoBtns = new JPanel(new GridLayout(1, 2, 8, 0));
        demoBtns.setOpaque(false);
        JButton demoAdmin = Theme.secondaryButton("👤 Admin");
        JButton demoEleve = Theme.secondaryButton("🎓 Élève (Lucas)");
        demoBtns.add(demoAdmin);
        demoBtns.add(demoEleve);
        c.gridy=10; c.insets = new Insets(0,0,0,0);
        formCard.add(demoBtns, c);

        // ── Actions ──
        ActionListener doLogin = e -> tentativeConnexion();
        loginBtn.addActionListener(doLogin);
        passField.addActionListener(doLogin);
        emailField.addActionListener(doLogin);

        demoAdmin.addActionListener(e -> {
            emailField.setText("admin@esigelec.fr");
            passField.setText("admin123");
            tentativeConnexion();
        });
        demoEleve.addActionListener(e -> {
            emailField.setText("l.bernard@etu.esigelec.fr");
            passField.setText("lucas123");
            tentativeConnexion();
        });

        // ── Assemblage ──
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(0, 24, 40, 24));
        GridBagConstraints cc = new GridBagConstraints();
        cc.fill = GridBagConstraints.BOTH;
        cc.weightx = 1; cc.weighty = 1;
        center.add(formCard, cc);

        root.add(header, BorderLayout.NORTH);
        root.add(center, BorderLayout.CENTER);

        // Footer
        JLabel footer = new JLabel("© 2024 ESIGELEC — Technopôle du Madrillet, Rouen", SwingConstants.CENTER);
        footer.setFont(Theme.FONT_SMALL);
        footer.setForeground(new Color(0xffffff60, true));
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void tentativeConnexion() {
        String email = emailField.getText().trim();
        String pass  = new String(passField.getPassword());

        if (email.isEmpty() || pass.isEmpty()) {
            errorLabel.setText("Veuillez remplir tous les champs.");
            return;
        }

        Optional<Utilisateur> user = DataStore.getInstance().authentifier(email, pass);

        if (user.isPresent()) {
            dispose();
            if (user.get().isAdmin()) {
                new AdminFrame(user.get()).setVisible(true);
            } else {
                new EleveFrame(user.get()).setVisible(true);
            }
        } else {
            errorLabel.setText("❌ Identifiants incorrects.");
            passField.setText("");
        }
    }
}
