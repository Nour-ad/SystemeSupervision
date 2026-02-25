package interface_utilisateur;

import serveur.IServeurRMI;
import modele.DonneesAgent;
import modele.Alerte;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.Map;
import java.util.List;

import static utils.ExporteurDonnees.*;
import modele.HistoriqueAgent;
import java.util.ArrayList;
import java.util.Set;
import java.util.TreeSet;
import modele.Utilisateur;

public class MainWindow extends JFrame {

    private IServeurRMI serveur;
    private JTable tableAgents;
    private DefaultTableModel modelAgents;
    private JTextArea textAlertes;
    private JLabel labelStatut;
    private JLabel labelNbAgents;
    private JLabel labelNbAlertes;
    private Timer timer;
    private PanneauGraphiques panneauGraphiques ;
    // Filtres
    private JTextField champRechercheAgent;
    private JComboBox<String> comboFiltreTypeAlerte;
    private JComboBox<String> comboFiltreAgent;
    private List<Alerte> toutesLesAlertes; // Pour stocker toutes les alertes avant filtrage
    private Utilisateur utilisateurConnecte;



    public MainWindow(Utilisateur utilisateur) {
        this.utilisateurConnecte = utilisateur;

        // Configuration de la fenêtre
        setTitle("Système de Supervision - " + utilisateur.getNomUtilisateur() +
                " (" + utilisateur.getRole() + ")");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Initialiser la liste des alertes
        this.toutesLesAlertes = new ArrayList<>();

        // Connexion au serveur RMI
        try {
            serveur = ConnexionRMI.connecter();
            labelStatut = new JLabel("✓ Connecté au serveur");
            labelStatut.setForeground(new Color(0, 150, 0));
        } catch (Exception e) {
            labelStatut = new JLabel("✗ Erreur de connexion au serveur");
            labelStatut.setForeground(Color.RED);
            JOptionPane.showMessageDialog(this,
                    "Impossible de se connecter au serveur RMI.\n" +
                            "Assurez-vous que le serveur est démarré.",
                    "Erreur de connexion",
                    JOptionPane.ERROR_MESSAGE);
        }

        // Créer l'interface
        creerInterface();
        // Créer le menu
        creerMenu();

        // Démarrer le rafraîchissement automatique (toutes les 2 secondes)
        demarrerRafraichissement();
    }

    private void creerInterface() {
        // Panel principal
        setLayout(new BorderLayout(10, 10));

        // === HEADER ===
        JPanel panelHeader = creerHeader();
        add(panelHeader, BorderLayout.NORTH);

        // === CENTRE : Onglets ===
        JTabbedPane tabbedPane = new JTabbedPane();

        // Onglet 1 : Vue tableau + alertes
        JSplitPane splitPaneTableau = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPaneTableau.setDividerLocation(400);

        JPanel panelAgents = creerPanelAgents();
        splitPaneTableau.setTopComponent(panelAgents);

        JPanel panelAlertes = creerPanelAlertes();
        splitPaneTableau.setBottomComponent(panelAlertes);

        tabbedPane.addTab("📊 Tableau de bord", splitPaneTableau);

        // Onglet 2 : Graphiques
        panneauGraphiques = new PanneauGraphiques(serveur);
        tabbedPane.addTab("📈 Graphiques", panneauGraphiques);

        add(tabbedPane, BorderLayout.CENTER);
    }
    private JPanel creerHeader() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(240, 240, 240));

        // Titre
        JLabel titre = new JLabel("🖥️ SYSTÈME DE SUPERVISION");
        titre.setFont(new Font("Arial", Font.BOLD, 24));
        titre.setHorizontalAlignment(SwingConstants.CENTER);

        // Panel statistiques
        JPanel panelStats = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelStats.setBackground(new Color(240, 240, 240));

        labelNbAgents = new JLabel("Agents: 0");
        labelNbAgents.setFont(new Font("Arial", Font.BOLD, 14));

        labelNbAlertes = new JLabel("Alertes: 0");
        labelNbAlertes.setFont(new Font("Arial", Font.BOLD, 14));
        labelNbAlertes.setForeground(Color.RED);

        // Afficher l'utilisateur connecté
        JLabel labelUtilisateur = new JLabel("👤 " + utilisateurConnecte.getNomUtilisateur());
        labelUtilisateur.setFont(new Font("Arial", Font.BOLD, 14));
        if (utilisateurConnecte.estAdmin()) {
            labelUtilisateur.setForeground(new Color(200, 0, 0)); // Rouge pour admin
        } else {
            labelUtilisateur.setForeground(new Color(0, 100, 200)); // Bleu pour user
        }
        panelStats.add(labelUtilisateur);
        panelStats.add(Box.createHorizontalStrut(20));
        panelStats.add(labelStatut);
        panelStats.add(Box.createHorizontalStrut(20));
        panelStats.add(labelNbAgents);
        panelStats.add(Box.createHorizontalStrut(20));
        panelStats.add(labelNbAlertes);

        // Boutons
        JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBoutons.setBackground(new Color(240, 240, 240));

        JButton btnRafraichir = new JButton("🔄 Rafraîchir");
        btnRafraichir.addActionListener(e -> rafraichirDonnees());

        JButton btnEffacerAlertes = new JButton("🗑️ Effacer alertes");
        btnEffacerAlertes.addActionListener(e -> effacerAlertes());

        panelBoutons.add(btnRafraichir);
        panelBoutons.add(btnEffacerAlertes);

        panel.add(titre, BorderLayout.NORTH);
        panel.add(panelStats, BorderLayout.CENTER);
        panel.add(panelBoutons, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel creerPanelAgents() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Agents Connectés"));

        // Panel de recherche en haut
        JPanel panelRecherche = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelRecherche.add(new JLabel("🔍 Rechercher agent:"));

        champRechercheAgent = new JTextField(20);
        champRechercheAgent.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                filtrerAgents();
            }
        });
        panelRecherche.add(champRechercheAgent);

        JButton btnEffacerRecherche = new JButton("✖");
        btnEffacerRecherche.setToolTipText("Effacer la recherche");
        btnEffacerRecherche.addActionListener(e -> {
            champRechercheAgent.setText("");
            filtrerAgents();
        });
        panelRecherche.add(btnEffacerRecherche);

        panel.add(panelRecherche, BorderLayout.NORTH);

        // Créer le modèle de table
        String[] colonnes = {"ID Agent", "CPU (%)", "Mémoire (%)", "Disque (%)", "Dernière mise à jour"};
        modelAgents = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableAgents = new JTable(modelAgents);
        tableAgents.setRowHeight(25);
        tableAgents.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        // Ajouter un listener pour la sélection d'agent
        tableAgents.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int ligne = tableAgents.getSelectedRow();
                if (ligne >= 0) {
                    String idAgent = (String) tableAgents.getValueAt(ligne, 0);
                    if (panneauGraphiques != null) {
                        panneauGraphiques.setAgentSelectionne(idAgent);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tableAgents);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel creerPanelAlertes() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Alertes"));

        // Panel de filtres en haut
        JPanel panelFiltres = new JPanel(new FlowLayout(FlowLayout.LEFT));

        // Filtre par type
        panelFiltres.add(new JLabel("🔽 Type:"));
        String[] typesAlertes = {"TOUTES", "CPU", "MEMOIRE", "DISQUE"};
        comboFiltreTypeAlerte = new JComboBox<>(typesAlertes);
        comboFiltreTypeAlerte.addActionListener(e -> filtrerAlertes());
        panelFiltres.add(comboFiltreTypeAlerte);

        panelFiltres.add(Box.createHorizontalStrut(20));

        // Filtre par agent
        panelFiltres.add(new JLabel("🤖 Agent:"));
        comboFiltreAgent = new JComboBox<>();
        comboFiltreAgent.addItem("TOUS");
        comboFiltreAgent.addActionListener(e -> filtrerAlertes());
        panelFiltres.add(comboFiltreAgent);

        panel.add(panelFiltres, BorderLayout.NORTH);

        // Zone de texte pour les alertes
        textAlertes = new JTextArea();
        textAlertes.setEditable(false);
        textAlertes.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JScrollPane scrollPane = new JScrollPane(textAlertes);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void demarrerRafraichissement() {
        // Rafraîchir toutes les 2 secondes
        timer = new Timer(2000, e -> {
            rafraichirDonnees();
            if (panneauGraphiques != null) {
                panneauGraphiques.rafraichirGraphiques();
            }
        });
        timer.start();

        // Premier rafraîchissement immédiat
        rafraichirDonnees();
    }

    private void rafraichirDonnees() {
        if (serveur == null) return;

        try {
            // Récupérer les statistiques
            int nbAgents = serveur.obtenirNombreAgents();
            int nbAlertes = serveur.obtenirNombreAlertes();

            labelNbAgents.setText("Agents: " + nbAgents);
            labelNbAlertes.setText("Alertes: " + nbAlertes);

            // Rafraîchir la table des agents
            rafraichirTableAgents();

            // Rafraîchir les alertes
            rafraichirAlertes();

        } catch (Exception e) {
            labelStatut.setText("✗ Erreur de communication");
            labelStatut.setForeground(Color.RED);
        }
    }
    private void rafraichirTableAgents() {
        filtrerAgents(); // Utiliser le filtrage au lieu de tout rafraîchir
    }

    private void rafraichirAlertes() {
        try {
            List<Alerte> alertes = serveur.obtenirAlertes();
            toutesLesAlertes = new ArrayList<>(alertes);

            // Mettre à jour la liste des agents dans le filtre
            String agentActuel = (String) comboFiltreAgent.getSelectedItem();
            comboFiltreAgent.removeAllItems();
            comboFiltreAgent.addItem("TOUS");

            // Récupérer les agents uniques depuis les alertes
            Set<String> agentsUniques = new TreeSet<>();
            for (Alerte alerte : alertes) {
                agentsUniques.add(alerte.getIdAgent());
            }
            for (String agent : agentsUniques) {
                comboFiltreAgent.addItem(agent);
            }

            // Restaurer la sélection si possible
            if (agentActuel != null) {
                comboFiltreAgent.setSelectedItem(agentActuel);
            }

            // Appliquer les filtres
            filtrerAlertes();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void effacerAlertes() {
        // Vérifier les permissions
        if (!utilisateurConnecte.estAdmin()) {
            JOptionPane.showMessageDialog(this,
                    "Seuls les administrateurs peuvent effacer les alertes.",
                    "Permission refusée",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int choix = JOptionPane.showConfirmDialog(this,
                    "Êtes-vous sûr de vouloir effacer toutes les alertes ?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION);

            if (choix == JOptionPane.YES_OPTION) {
                serveur.effacerAlertes();
                rafraichirDonnees();
                JOptionPane.showMessageDialog(this, "Alertes effacées avec succès !");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de l'effacement des alertes",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Utiliser le Look & Feel du système
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Lancer l'interface
        SwingUtilities.invokeLater(() -> {
            // Afficher l'écran de connexion
            EcranConnexion ecranConnexion = new EcranConnexion(null);
            ecranConnexion.setVisible(true);

            // Si connexion réussie, ouvrir l'interface principale
            if (ecranConnexion.estConnexionReussie()) {
                Utilisateur utilisateur = ecranConnexion.getUtilisateurConnecte();
                MainWindow window = new MainWindow(utilisateur);
                window.setVisible(true);
            } else {
                System.exit(0); // Quitter si connexion annulée
            }
        });
    }
    /**
     * Crée la barre de menu
     */
    private void creerMenu() {
        JMenuBar menuBar = new JMenuBar();

        // Menu Fichier
        JMenu menuFichier = new JMenu("Fichier");

        // Export agents CSV
        JMenuItem itemExportAgentsCSV = new JMenuItem(" Exporter agents (CSV)");
        itemExportAgentsCSV.addActionListener(e -> exporterAgentsCSV());

        // Export alertes TXT
        JMenuItem itemExportAlertesTXT = new JMenuItem(" Exporter alertes (TXT)");
        itemExportAlertesTXT.addActionListener(e -> exporterAlertesTXT());

        // Export historique CSV
        JMenuItem itemExportHistorique = new JMenuItem(" Exporter historique agent (CSV)");
        itemExportHistorique.addActionListener(e -> exporterHistoriqueCSV());

        // Export rapport complet
        JMenuItem itemRapportComplet = new JMenuItem(" Générer rapport complet (TXT)");
        itemRapportComplet.addActionListener(e -> genererRapportComplet());

        menuFichier.add(itemExportAgentsCSV);
        menuFichier.add(itemExportAlertesTXT);
        menuFichier.add(itemExportHistorique);
        menuFichier.addSeparator();
        menuFichier.add(itemRapportComplet);
        menuFichier.addSeparator();

        // Quitter
        JMenuItem itemQuitter = new JMenuItem(" Quitter");
        itemQuitter.addActionListener(e -> System.exit(0));
        menuFichier.add(itemQuitter);

        menuBar.add(menuFichier);

        setJMenuBar(menuBar);
    }
    /**
     * Exporte les agents en CSV
     */
    private void exporterAgentsCSV() {
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Enregistrer les agents en CSV");
            fileChooser.setSelectedFile(new File("agents_" + System.currentTimeMillis() + ".csv"));

            int resultat = fileChooser.showSaveDialog(this);
            if (resultat == JFileChooser.APPROVE_OPTION) {
                File fichier = fileChooser.getSelectedFile();
                Map<String, DonneesAgent> agents = serveur.obtenirAgents();

                utils.ExporteurDonnees.exporterAgentsCSV(agents, fichier);

                JOptionPane.showMessageDialog(this,
                        "Export réussi !\n" + agents.size() + " agent(s) exporté(s) vers:\n" + fichier.getAbsolutePath(),
                        "Export réussi",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de l'export: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    /**
     * Exporte les alertes en TXT
     */
    private void exporterAlertesTXT() {
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Enregistrer les alertes en TXT");
            fileChooser.setSelectedFile(new File("alertes_" + System.currentTimeMillis() + ".txt"));

            int resultat = fileChooser.showSaveDialog(this);
            if (resultat == JFileChooser.APPROVE_OPTION) {
                File fichier = fileChooser.getSelectedFile();
                List<Alerte> alertes = serveur.obtenirAlertes();

                utils.ExporteurDonnees.exporterAlertesTXT(alertes, fichier);

                JOptionPane.showMessageDialog(this,
                        "Export réussi !\n" + alertes.size() + " alerte(s) exportée(s) vers:\n" + fichier.getAbsolutePath(),
                        "Export réussi",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de l'export: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    /**
     * Exporte l'historique de l'agent sélectionné en CSV
     */
    private void exporterHistoriqueCSV() {
        int ligne = tableAgents.getSelectedRow();
        if (ligne < 0) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez d'abord sélectionner un agent dans le tableau.",
                    "Aucun agent sélectionné",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String idAgent = (String) tableAgents.getValueAt(ligne, 0);

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Enregistrer l'historique en CSV");
            fileChooser.setSelectedFile(new File("historique_" + idAgent + ".csv"));

            int resultat = fileChooser.showSaveDialog(this);
            if (resultat == JFileChooser.APPROVE_OPTION) {
                File fichier = fileChooser.getSelectedFile();
                HistoriqueAgent historique = serveur.obtenirHistoriqueAgent(idAgent);

                if (historique == null || historique.getTaille() == 0) {
                    JOptionPane.showMessageDialog(this,
                            "Aucun historique disponible pour cet agent.",
                            "Historique vide",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                utils.ExporteurDonnees.exporterHistoriqueCSV(historique, fichier);

                JOptionPane.showMessageDialog(this,
                        "Export réussi !\n" + historique.getTaille() + " point(s) exporté(s) vers:\n" + fichier.getAbsolutePath(),
                        "Export réussi",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de l'export: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    /**
     * Génère un rapport complet
     */
    private void genererRapportComplet() {
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Enregistrer le rapport complet");
            fileChooser.setSelectedFile(new File("rapport_" + System.currentTimeMillis() + ".txt"));

            int resultat = fileChooser.showSaveDialog(this);
            if (resultat == JFileChooser.APPROVE_OPTION) {
                File fichier = fileChooser.getSelectedFile();
                Map<String, DonneesAgent> agents = serveur.obtenirAgents();
                List<Alerte> alertes = serveur.obtenirAlertes();

                utils.ExporteurDonnees.exporterRapportComplet(agents, alertes, fichier);

                JOptionPane.showMessageDialog(this,
                        "Rapport généré avec succès !\nFichier: " + fichier.getAbsolutePath(),
                        "Rapport généré",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de la génération du rapport: " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    /**
     * Filtre les agents selon la recherche
     */
    private void filtrerAgents() {
        try {
            String recherche = champRechercheAgent.getText().toLowerCase().trim();
            Map<String, DonneesAgent> agents = serveur.obtenirAgents();

            // Sauvegarder la sélection
            int ligneSelectionnee = tableAgents.getSelectedRow();
            String idAgentSelectionne = null;
            if (ligneSelectionnee >= 0) {
                idAgentSelectionne = (String) tableAgents.getValueAt(ligneSelectionnee, 0);
            }

            // Vider la table
            modelAgents.setRowCount(0);

            // Remplir avec les agents filtrés
            int nouvelleLigneSelection = -1;
            int index = 0;

            for (DonneesAgent donnees : agents.values()) {
                // Filtrer par ID
                if (recherche.isEmpty() || donnees.getIdAgent().toLowerCase().contains(recherche)) {
                    Object[] ligne = {
                            donnees.getIdAgent(),
                            String.format("%.2f", donnees.getCpuUsage()),
                            String.format("%.2f", donnees.getMemoryUsage()),
                            String.format("%.2f", donnees.getDiskUsage()),
                            donnees.getTimestamp()
                    };
                    modelAgents.addRow(ligne);

                    if (idAgentSelectionne != null && donnees.getIdAgent().equals(idAgentSelectionne)) {
                        nouvelleLigneSelection = index;
                    }
                    index++;
                }
            }

            // Restaurer la sélection
            if (nouvelleLigneSelection >= 0) {
                tableAgents.setRowSelectionInterval(nouvelleLigneSelection, nouvelleLigneSelection);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    /**
     * Filtre les alertes selon les critères sélectionnés
     */
    private void filtrerAlertes() {
        String typeSelectionne = (String) comboFiltreTypeAlerte.getSelectedItem();
        String agentSelectionne = (String) comboFiltreAgent.getSelectedItem();

        StringBuilder sb = new StringBuilder();
        int compteur = 0;

        for (Alerte alerte : toutesLesAlertes) {
            boolean afficher = true;

            // Filtrer par type
            if (!"TOUTES".equals(typeSelectionne)) {
                if (!alerte.getTypeAlerte().equals(typeSelectionne)) {
                    afficher = false;
                }
            }

            // Filtrer par agent
            if (!"TOUS".equals(agentSelectionne)) {
                if (!alerte.getIdAgent().equals(agentSelectionne)) {
                    afficher = false;
                }
            }

            if (afficher) {
                sb.append(alerte.toString()).append("\n");
                compteur++;
            }
        }

        if (compteur == 0) {
            sb.append("Aucune alerte ne correspond aux filtres sélectionnés. ✅\n");
        } else {
            sb.insert(0, String.format("=== %d alerte(s) affichée(s) ===\n\n", compteur));
        }

        textAlertes.setText(sb.toString());
        textAlertes.setCaretPosition(0);
    }
}
