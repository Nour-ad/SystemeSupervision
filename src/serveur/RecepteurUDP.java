package serveur;

import modele.DonneesAgent;
import utils.Configuration;
import java.net.*;
import java.io.*;
import java.util.*;
import modele.HistoriqueAgent;

public class RecepteurUDP extends Thread {

    private DatagramSocket socket;
    private Map<String, DonneesAgent> donneesAgents;
    private boolean actif;
    private static final long TIMEOUT_AGENT = 10000;
    private Map<String, HistoriqueAgent> historiques;// 10 secondes

    public RecepteurUDP(Map<String, DonneesAgent> donneesAgents,
                        Map<String, HistoriqueAgent> historiques) {
        this.donneesAgents = donneesAgents;
        this.historiques = historiques;
        this.actif = true;

        try {
            this.socket = new DatagramSocket(Configuration.PORT_UDP);
            System.out.println("✓ Serveur UDP démarré sur le port " + Configuration.PORT_UDP);
        } catch (SocketException e) {
            System.err.println("✗ Erreur création socket UDP: " + e.getMessage());
            e.printStackTrace();
        }

        // Démarrer le thread de nettoyage des agents inactifs
        demarrerNettoyageAgents();
    }

    @Override
    public void run() {
        System.out.println(" En écoute des agents...");

        byte[] buffer = new byte[Configuration.TAILLE_BUFFER];

        while (actif) {
            try {
                // 1. Créer un paquet pour recevoir les données
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

                // 2. Attendre et recevoir un paquet (bloquant)
                socket.receive(packet);

                // 3. Désérialiser les données (bytes → objet Java)
                ByteArrayInputStream bais = new ByteArrayInputStream(packet.getData());
                ObjectInputStream ois = new ObjectInputStream(bais);
                DonneesAgent donnees = (DonneesAgent) ois.readObject();

                // 4. Stocker les données dans la map (thread-safe)
                synchronized (donneesAgents) {
                    donneesAgents.put(donnees.getIdAgent(), donnees);
                }
                // 5. Mettre à jour l'historique
                synchronized (historiques) {
                    HistoriqueAgent historique = historiques.get(donnees.getIdAgent());
                    if (historique == null) {
                        historique = new HistoriqueAgent(donnees.getIdAgent());
                        historiques.put(donnees.getIdAgent(), historique);
                    }
                    historique.ajouterPoint(donnees);
                }
                // 6. Afficher confirmation
                System.out.println(" Reçu de " + packet.getAddress() + ": " + donnees);

            } catch (IOException e) {
                if (actif) {
                    System.err.println("✗ Erreur de réception: " + e.getMessage());
                }
            } catch (ClassNotFoundException e) {
                System.err.println("✗ Erreur de désérialisation: " + e.getMessage());
            }
        }

        // Fermer le socket à la fin
        if (socket != null && !socket.isClosed()) {
            socket.close();
            System.out.println(" Socket UDP fermé");
        }
    }

    /**
     * Démarre un thread qui nettoie les agents inactifs
     */
    private void demarrerNettoyageAgents() {
        Thread nettoyeur = new Thread(() -> {
            while (actif) {
                try {
                    Thread.sleep(5000); // Vérifier toutes les 5 secondes
                    nettoyerAgentsInactifs();
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        nettoyeur.setDaemon(true);
        nettoyeur.start();
    }

    /**
     * Supprime les agents qui n'ont pas envoyé de données depuis TIMEOUT_AGENT millisecondes
     */
    private void nettoyerAgentsInactifs() {
        long maintenant = System.currentTimeMillis();
        List<String> agentsASupprimer = new ArrayList<>();

        synchronized (donneesAgents) {
            for (Map.Entry<String, DonneesAgent> entry : donneesAgents.entrySet()) {
                DonneesAgent donnees = entry.getValue();
                long derniereActivite = donnees.getTimestamp().getTime();

                // Si l'agent n'a pas envoyé de données depuis TIMEOUT_AGENT
                if (maintenant - derniereActivite > TIMEOUT_AGENT) {
                    agentsASupprimer.add(entry.getKey());
                }
            }

            // Supprimer les agents inactifs
            for (String idAgent : agentsASupprimer) {
                donneesAgents.remove(idAgent);
                System.out.println(" Agent déconnecté (timeout): " + idAgent);
            }
        }
    }

    /**
     * Arrête la réception
     */
    public void arreter() {
        actif = false;
        if (socket != null) {
            socket.close();
        }
    }
}