package modele;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class HistoriqueAgent implements Serializable {
    private static final long serialVersionUID = 1L;

    private String idAgent;
    private List<PointHistorique> historique;
    private static final int TAILLE_MAX = 100; // Garder les 100 dernières valeurs

    public HistoriqueAgent(String idAgent) {
        this.idAgent = idAgent;
        this.historique = new ArrayList<>();
    }

    /**
     * Ajoute un point dans l'historique
     */
    public void ajouterPoint(DonneesAgent donnees) {
        PointHistorique point = new PointHistorique(
                donnees.getTimestamp(),
                donnees.getCpuUsage(),
                donnees.getMemoryUsage(),
                donnees.getDiskUsage()
        );

        historique.add(point);

        // Limiter la taille de l'historique
        if (historique.size() > TAILLE_MAX) {
            historique.remove(0);
        }
    }

    public String getIdAgent() {
        return idAgent;
    }

    public List<PointHistorique> getHistorique() {
        return new ArrayList<>(historique);
    }

    public int getTaille() {
        return historique.size();
    }

    /**
     * Classe interne pour représenter un point dans l'historique
     */
    public static class PointHistorique implements Serializable {
        private static final long serialVersionUID = 1L;

        private Date timestamp;
        private double cpu;
        private double memoire;
        private double disque;

        public PointHistorique(Date timestamp, double cpu, double memoire, double disque) {
            this.timestamp = timestamp;
            this.cpu = cpu;
            this.memoire = memoire;
            this.disque = disque;
        }

        public Date getTimestamp() {
            return timestamp;
        }

        public double getCpu() {
            return cpu;
        }

        public double getMemoire() {
            return memoire;
        }

        public double getDisque() {
            return disque;
        }
    }
}