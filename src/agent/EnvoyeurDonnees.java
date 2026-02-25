package agent;

import modele.DonneesAgent;
import utils.Configuration;
import java.net.*;
import java.io.*;

public class EnvoyeurDonnees extends Thread {

    private String idAgent;
    private MoniteurSysteme moniteur;
    private DatagramSocket socket;
    private boolean actif;

    public EnvoyeurDonnees(String idAgent) {
        this.idAgent = idAgent;
        this.moniteur = new MoniteurSysteme();
        this.actif = true;

        try {
            this.socket = new DatagramSocket();
            System.out.println("✓ Socket UDP créé pour l'agent: " + idAgent);
        } catch (SocketException e) {
            System.err.println("✗ Erreur création socket UDP: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        System.out.println(" Démarrage de l'envoi des données...");

        // Créer le détecteur d'alertes
        DetecteurAlertes detecteur = new DetecteurAlertes(idAgent);

        while (actif) {
            try {
                // 1. Collecter les données du système
                DonneesAgent donnees = new DonneesAgent(
                        idAgent,
                        moniteur.getCpuUsage(),
                        moniteur.getMemoryUsage(),
                        moniteur.getDiskUsage()
                );

                // 2. Vérifier les alertes AVANT d'envoyer via UDP
                detecteur.verifierEtEnvoyer(donnees);

                // 3. Sérialiser les données (les transformer en bytes)
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ObjectOutputStream oos = new ObjectOutputStream(baos);
                oos.writeObject(donnees);
                oos.flush();
                byte[] data = baos.toByteArray();

                // 4. Créer le paquet UDP
                InetAddress adresseServeur = InetAddress.getByName(Configuration.SERVEUR_HOST);
                DatagramPacket packet = new DatagramPacket(
                        data,
                        data.length,
                        adresseServeur,
                        Configuration.PORT_UDP
                );

                // 5. Envoyer le paquet
                socket.send(packet);
                System.out.println(" Envoyé: " + donnees);

                // 6. Attendre avant le prochain envoi
                Thread.sleep(Configuration.INTERVALLE_ENVOI);

            } catch (IOException e) {
                System.err.println("✗ Erreur d'envoi: " + e.getMessage());
            } catch (InterruptedException e) {
                System.out.println("⏸ Thread interrompu");
                actif = false;
            }
        }

        // Fermer le socket à la fin
        if (socket != null && !socket.isClosed()) {
            socket.close();
            System.out.println("aSocket fermé");
        }
    }

    /**
     * Arrête l'envoi des données
     */
    public void arreter() {
        actif = false;
        this.interrupt();
    }
}