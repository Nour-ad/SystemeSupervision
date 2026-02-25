package agent;

import modele.Alerte;
import modele.DonneesAgent;
import utils.Configuration;
import java.io.*;
import java.net.*;

public class DetecteurAlertes {

    private String idAgent;

    public DetecteurAlertes(String idAgent) {
        this.idAgent = idAgent;
    }

    /**
     * Vérifie les données et envoie des alertes si nécessaire
     */
    public void verifierEtEnvoyer(DonneesAgent donnees) {
        // Vérifier CPU
        if (donnees.getCpuUsage() > Configuration.SEUIL_CPU) {
            Alerte alerte = new Alerte(
                    idAgent,
                    "CPU",
                    donnees.getCpuUsage(),
                    "Utilisation CPU critique : " + String.format("%.2f%%", donnees.getCpuUsage())
            );
            envoyerAlerte(alerte);
        }

        // Vérifier Mémoire
        if (donnees.getMemoryUsage() > Configuration.SEUIL_MEMOIRE) {
            Alerte alerte = new Alerte(
                    idAgent,
                    "MEMOIRE",
                    donnees.getMemoryUsage(),
                    "Utilisation mémoire critique : " + String.format("%.2f%%", donnees.getMemoryUsage())
            );
            envoyerAlerte(alerte);
        }

        // Vérifier Disque
        if (donnees.getDiskUsage() > Configuration.SEUIL_DISQUE) {
            Alerte alerte = new Alerte(
                    idAgent,
                    "DISQUE",
                    donnees.getDiskUsage(),
                    "Utilisation disque critique : " + String.format("%.2f%%", donnees.getDiskUsage())
            );
            envoyerAlerte(alerte);
        }
    }

    /**
     * Envoie une alerte au serveur via TCP
     */
    private void envoyerAlerte(Alerte alerte) {
        Socket socket = null;
        try {
            // Connexion TCP au serveur
            socket = new Socket(Configuration.SERVEUR_HOST, Configuration.PORT_TCP);

            // Envoyer l'alerte
            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
            oos.writeObject(alerte);
            oos.flush();

            System.out.println(" ALERTE envoyée: " + alerte);

        } catch (IOException e) {
            System.err.println("✗ Erreur envoi alerte: " + e.getMessage());
        } finally {
            if (socket != null) {
                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}