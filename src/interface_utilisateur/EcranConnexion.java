package interface_utilisateur;

import modele.Utilisateur;
import utils.GestionnaireUtilisateurs;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class EcranConnexion extends JDialog {

    private JTextField champUtilisateur;
    private JPasswordField champMotDePasse;
    private Utilisateur utilisateurConnecte;
    private boolean connexionReussie = false;

    public EcranConnexion(JFrame parent) {
        super(parent, "Connexion - Système de Supervision", true);
        setSize(450, 300);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        creerInterface();
    }

    private void creerInterface() {
        setLayout(new BorderLayout(10, 10));

        // Panel du titre
        JPanel panelTitre = new JPanel();
        panelTitre.setBackground(new Color(70, 130, 180));
        panelTitre.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JLabel labelTitre = new JLabel("🔐 SYSTÈME DE SUPERVISION");
        labelTitre.setFont(new Font("Arial", Font.BOLD, 20));
        labelTitre.setForeground(Color.WHITE);
        panelTitre.add(labelTitre);

        add(panelTitre, BorderLayout.NORTH);

        // Panel du formulaire
        JPanel panelFormulaire = new JPanel(new GridBagLayout());
        panelFormulaire.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Nom d'utilisateur
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        JLabel labelUtilisateur = new JLabel("Nom d'utilisateur:");
        labelUtilisateur.setFont(new Font("Arial", Font.PLAIN, 14));
        panelFormulaire.add(labelUtilisateur, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        champUtilisateur = new JTextField(15);
        champUtilisateur.setFont(new Font("Arial", Font.PLAIN, 14));
        panelFormulaire.add(champUtilisateur, gbc);

        // Mot de passe
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        JLabel labelMotDePasse = new JLabel("Mot de passe:");
        labelMotDePasse.setFont(new Font("Arial", Font.PLAIN, 14));
        panelFormulaire.add(labelMotDePasse, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        champMotDePasse = new JPasswordField(15);
        champMotDePasse.setFont(new Font("Arial", Font.PLAIN, 14));
        panelFormulaire.add(champMotDePasse, gbc);

        // Listener pour Enter
        KeyAdapter enterListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    seConnecter();
                }
            }
        };
        champUtilisateur.addKeyListener(enterListener);
        champMotDePasse.addKeyListener(enterListener);

        add(panelFormulaire, BorderLayout.CENTER);

        // Panel des boutons
        JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));

        JButton btnConnexion = new JButton("Se connecter");
        btnConnexion.setFont(new Font("Arial", Font.BOLD, 14));
        btnConnexion.setPreferredSize(new Dimension(150, 35));
        btnConnexion.setBackground(new Color(70, 130, 180));
        btnConnexion.setForeground(Color.WHITE);
        btnConnexion.setFocusPainted(false);
        btnConnexion.addActionListener(e -> seConnecter());

        JButton btnAnnuler = new JButton("Annuler");
        btnAnnuler.setFont(new Font("Arial", Font.PLAIN, 14));
        btnAnnuler.setPreferredSize(new Dimension(150, 35));
        btnAnnuler.addActionListener(e -> {
            connexionReussie = false;
            dispose();
        });

        panelBoutons.add(btnConnexion);
        panelBoutons.add(btnAnnuler);

        add(panelBoutons, BorderLayout.SOUTH);

        // Panel d'aide (comptes par défaut)
        JPanel panelAide = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelAide.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        JLabel labelAide = new JLabel("<html><i>💡 Comptes par défaut: admin/admin123 ou user/user123</i></html>");
        labelAide.setFont(new Font("Arial", Font.PLAIN, 11));
        labelAide.setForeground(Color.GRAY);
        panelAide.add(labelAide);

        add(panelAide, BorderLayout.PAGE_END);
    }

    private void seConnecter() {
        String nomUtilisateur = champUtilisateur.getText().trim();
        String motDePasse = new String(champMotDePasse.getPassword());

        if (nomUtilisateur.isEmpty() || motDePasse.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez remplir tous les champs.",
                    "Champs vides",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Authentifier
        utilisateurConnecte = GestionnaireUtilisateurs.authentifier(nomUtilisateur, motDePasse);

        if (utilisateurConnecte != null) {
            connexionReussie = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Nom d'utilisateur ou mot de passe incorrect.",
                    "Échec de connexion",
                    JOptionPane.ERROR_MESSAGE);
            champMotDePasse.setText("");
            champMotDePasse.requestFocus();
        }
    }

    public Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    public boolean estConnexionReussie() {
        return connexionReussie;
    }
}