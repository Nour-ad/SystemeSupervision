package interface_utilisateur;

import modele.HistoriqueAgent;
import serveur.IServeurRMI;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PanneauGraphiques extends JPanel {

    private IServeurRMI serveur;
    private String idAgentSelectionne;
    private GraphiquePanel graphiqueCPU;
    private GraphiquePanel graphiqueMemoire;
    private GraphiquePanel graphiqueDisque;
    private JLabel labelInfo;

    public PanneauGraphiques(IServeurRMI serveur) {
        this.serveur = serveur;
        setLayout(new BorderLayout());

        creerInterface();
    }

    private void creerInterface() {
        // Panel d'information en haut
        JPanel panelInfo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelInfo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        labelInfo = new JLabel("Sélectionnez un agent dans le tableau pour voir ses graphiques");
        labelInfo.setFont(new Font("Arial", Font.ITALIC, 12));
        panelInfo.add(labelInfo);
        add(panelInfo, BorderLayout.NORTH);

        // Panel des graphiques (3 graphiques empilés verticalement)
        JPanel panelGraphiques = new JPanel(new GridLayout(3, 1, 10, 10));
        panelGraphiques.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Créer les 3 graphiques
        graphiqueCPU = new GraphiquePanel("CPU (%)", Color.BLUE);
        graphiqueMemoire = new GraphiquePanel("Mémoire (%)", Color.GREEN);
        graphiqueDisque = new GraphiquePanel("Disque (%)", Color.ORANGE);

        panelGraphiques.add(graphiqueCPU);
        panelGraphiques.add(graphiqueMemoire);
        panelGraphiques.add(graphiqueDisque);

        add(panelGraphiques, BorderLayout.CENTER);
    }

    /**
     * Met à jour les graphiques pour l'agent sélectionné
     */
    public void setAgentSelectionne(String idAgent) {
        this.idAgentSelectionne = idAgent;
        rafraichirGraphiques();
    }

    /**
     * Rafraîchit les graphiques
     */
    public void rafraichirGraphiques() {
        if (idAgentSelectionne == null || serveur == null) {
            return;
        }

        try {
            // Récupérer l'historique de l'agent
            HistoriqueAgent historique = serveur.obtenirHistoriqueAgent(idAgentSelectionne);

            if (historique == null || historique.getTaille() == 0) {
                labelInfo.setText("Aucun historique disponible pour " + idAgentSelectionne);
                graphiqueCPU.setDonnees(null);
                graphiqueMemoire.setDonnees(null);
                graphiqueDisque.setDonnees(null);
                return;
            }

            labelInfo.setText("Historique de " + idAgentSelectionne +
                    " (" + historique.getTaille() + " points)");

            // Extraire les données
            List<HistoriqueAgent.PointHistorique> points = historique.getHistorique();
            double[] donneesCPU = new double[points.size()];
            double[] donneesMemoire = new double[points.size()];
            double[] donneesDisque = new double[points.size()];

            for (int i = 0; i < points.size(); i++) {
                HistoriqueAgent.PointHistorique point = points.get(i);
                donneesCPU[i] = point.getCpu();
                donneesMemoire[i] = point.getMemoire();
                donneesDisque[i] = point.getDisque();
            }

            // Mettre à jour les graphiques
            graphiqueCPU.setDonnees(donneesCPU);
            graphiqueMemoire.setDonnees(donneesMemoire);
            graphiqueDisque.setDonnees(donneesDisque);

        } catch (Exception e) {
            labelInfo.setText("Erreur lors du chargement de l'historique");
            e.printStackTrace();
        }
    }

    /**
     * Classe interne pour dessiner un graphique
     */
    class GraphiquePanel extends JPanel {
        private String titre;
        private Color couleur;
        private double[] donnees;

        public GraphiquePanel(String titre, Color couleur) {
            this.titre = titre;
            this.couleur = couleur;
            setBorder(BorderFactory.createTitledBorder(titre));
            setBackground(Color.WHITE);
        }

        public void setDonnees(double[] donnees) {
            this.donnees = donnees;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            if (donnees == null || donnees.length == 0) {
                g.setColor(Color.GRAY);
                g.drawString("Aucune donnée disponible", getWidth() / 2 - 70, getHeight() / 2);
                return;
            }

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int padding = 40;
            int largeurGraphique = getWidth() - 2 * padding;
            int hauteurGraphique = getHeight() - 2 * padding;

            // Dessiner les axes
            g2.setColor(Color.BLACK);
            g2.drawLine(padding, getHeight() - padding, getWidth() - padding, getHeight() - padding); // Axe X
            g2.drawLine(padding, padding, padding, getHeight() - padding); // Axe Y

            // Dessiner les graduations Y (0 à 100%)
            g2.setFont(new Font("Arial", Font.PLAIN, 10));
            for (int i = 0; i <= 5; i++) {
                int y = getHeight() - padding - (hauteurGraphique * i / 5);
                g2.drawString(i * 20 + "%", 5, y + 5);
                g2.setColor(Color.LIGHT_GRAY);
                g2.drawLine(padding, y, getWidth() - padding, y);
                g2.setColor(Color.BLACK);
            }

            // Dessiner la courbe
            g2.setColor(couleur);
            g2.setStroke(new BasicStroke(2));

            double espacement = (double) largeurGraphique / (donnees.length - 1);

            for (int i = 0; i < donnees.length - 1; i++) {
                int x1 = padding + (int) (i * espacement);
                int y1 = getHeight() - padding - (int) ((donnees[i] / 100.0) * hauteurGraphique);

                int x2 = padding + (int) ((i + 1) * espacement);
                int y2 = getHeight() - padding - (int) ((donnees[i + 1] / 100.0) * hauteurGraphique);

                g2.drawLine(x1, y1, x2, y2);
            }

            // Dessiner les points
            g2.setColor(couleur.darker());
            for (int i = 0; i < donnees.length; i++) {
                int x = padding + (int) (i * espacement);
                int y = getHeight() - padding - (int) ((donnees[i] / 100.0) * hauteurGraphique);
                g2.fillOval(x - 3, y - 3, 6, 6);
            }

            // Afficher la valeur actuelle (dernière valeur)
            if (donnees.length > 0) {
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("Arial", Font.BOLD, 12));
                String valeurActuelle = String.format("Actuel: %.2f%%", donnees[donnees.length - 1]);
                g2.drawString(valeurActuelle, getWidth() - padding - 100, padding - 10);
            }
        }
    }
}
