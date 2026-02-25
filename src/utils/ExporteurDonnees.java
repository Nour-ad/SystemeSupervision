package utils;

import modele.Alerte;
import modele.DonneesAgent;
import modele.HistoriqueAgent;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class ExporteurDonnees {

    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    /**
     * Exporte les données des agents en CSV
     */
    public static void exporterAgentsCSV(Map<String, DonneesAgent> agents, File fichier) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fichier))) {
            // En-tête
            writer.println("ID Agent,CPU (%),Mémoire (%),Disque (%),Date/Heure");

            // Données
            for (DonneesAgent donnees : agents.values()) {
                writer.printf("%s,%.2f,%.2f,%.2f,%s%n",
                        donnees.getIdAgent(),
                        donnees.getCpuUsage(),
                        donnees.getMemoryUsage(),
                        donnees.getDiskUsage(),
                        dateFormat.format(donnees.getTimestamp())
                );
            }
        }
    }

    /**
     * Exporte l'historique d'un agent en CSV
     */
    public static void exporterHistoriqueCSV(HistoriqueAgent historique, File fichier) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fichier))) {
            // En-tête
            writer.println("Date/Heure,CPU (%),Mémoire (%),Disque (%)");

            // Données
            for (HistoriqueAgent.PointHistorique point : historique.getHistorique()) {
                writer.printf("%s,%.2f,%.2f,%.2f%n",
                        dateFormat.format(point.getTimestamp()),
                        point.getCpu(),
                        point.getMemoire(),
                        point.getDisque()
                );
            }
        }
    }

    /**
     * Exporte les alertes en TXT
     */
    public static void exporterAlertesTXT(List<Alerte> alertes, File fichier) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fichier))) {
            writer.println("═══════════════════════════════════════════════════════════");
            writer.println("          RAPPORT D'ALERTES - SYSTÈME DE SUPERVISION");
            writer.println("═══════════════════════════════════════════════════════════");
            writer.println("Date de génération : " + dateFormat.format(new Date()));
            writer.println("Nombre total d'alertes : " + alertes.size());
            writer.println("═══════════════════════════════════════════════════════════");
            writer.println();

            if (alertes.isEmpty()) {
                writer.println("✓ Aucune alerte enregistrée.");
            } else {
                // Grouper par agent
                Map<String, Integer> compteurParAgent = new java.util.HashMap<>();
                for (Alerte alerte : alertes) {
                    compteurParAgent.merge(alerte.getIdAgent(), 1, Integer::sum);
                }

                writer.println("RÉSUMÉ PAR AGENT :");
                writer.println("─────────────────────────────────────────────────────────");
                for (Map.Entry<String, Integer> entry : compteurParAgent.entrySet()) {
                    writer.printf("  • %s : %d alerte(s)%n", entry.getKey(), entry.getValue());
                }
                writer.println();

                writer.println("DÉTAIL DES ALERTES :");
                writer.println("─────────────────────────────────────────────────────────");

                for (int i = 0; i < alertes.size(); i++) {
                    Alerte alerte = alertes.get(i);
                    writer.printf("%n[ALERTE #%d]%n", i + 1);
                    writer.printf("  Agent       : %s%n", alerte.getIdAgent());
                    writer.printf("  Type        : %s%n", alerte.getTypeAlerte());
                    writer.printf("  Valeur      : %.2f%%%n", alerte.getValeur());
                    writer.printf("  Message     : %s%n", alerte.getMessage());
                    writer.printf("  Date/Heure  : %s%n", dateFormat.format(alerte.getTimestamp()));
                    writer.println("  " + "─".repeat(55));
                }
            }

            writer.println();
            writer.println("═══════════════════════════════════════════════════════════");
            writer.println("               FIN DU RAPPORT");
            writer.println("═══════════════════════════════════════════════════════════");
        }
    }

    /**
     * Exporte un rapport complet (agents + alertes) en TXT
     */
    public static void exporterRapportComplet(Map<String, DonneesAgent> agents,
                                              List<Alerte> alertes,
                                              File fichier) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(fichier))) {
            writer.println("═══════════════════════════════════════════════════════════");
            writer.println("          RAPPORT COMPLET - SYSTÈME DE SUPERVISION");
            writer.println("═══════════════════════════════════════════════════════════");
            writer.println("Date de génération : " + dateFormat.format(new Date()));
            writer.println("═══════════════════════════════════════════════════════════");
            writer.println();

            // Section Agents
            writer.println("┌─────────────────────────────────────────────────────────┐");
            writer.println("│                   AGENTS CONNECTÉS                      │");
            writer.println("└─────────────────────────────────────────────────────────┘");
            writer.println();
            writer.println("Nombre d'agents actifs : " + agents.size());
            writer.println();

            if (agents.isEmpty()) {
                writer.println("Aucun agent connecté.");
            } else {
                for (DonneesAgent donnees : agents.values()) {
                    writer.printf("• %s%n", donnees.getIdAgent());
                    writer.printf("    CPU     : %.2f%%%n", donnees.getCpuUsage());
                    writer.printf("    Mémoire : %.2f%%%n", donnees.getMemoryUsage());
                    writer.printf("    Disque  : %.2f%%%n", donnees.getDiskUsage());
                    writer.printf("    Dernière activité : %s%n",
                            dateFormat.format(donnees.getTimestamp()));
                    writer.println();
                }
            }

            writer.println();

            // Section Alertes
            writer.println("┌─────────────────────────────────────────────────────────┐");
            writer.println("│                        ALERTES                          │");
            writer.println("└─────────────────────────────────────────────────────────┘");
            writer.println();
            writer.println("Nombre total d'alertes : " + alertes.size());
            writer.println();

            if (alertes.isEmpty()) {
                writer.println("✓ Aucune alerte enregistrée.");
            } else {
                // Afficher les 20 dernières alertes
                int debut = Math.max(0, alertes.size() - 20);
                for (int i = debut; i < alertes.size(); i++) {
                    writer.println(alertes.get(i));
                }

                if (alertes.size() > 20) {
                    writer.printf("%n... (%d alertes supplémentaires non affichées)%n",
                            alertes.size() - 20);
                }
            }

            writer.println();
            writer.println("═══════════════════════════════════════════════════════════");
            writer.println("                    FIN DU RAPPORT");
            writer.println("═══════════════════════════════════════════════════════════");
        }
    }
}
