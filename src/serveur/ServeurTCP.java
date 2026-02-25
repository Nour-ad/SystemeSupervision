package serveur;

import modele.Alerte;
import utils.Configuration;
import java.net.*;
import java.io.*;
import java.util.*;

public class ServeurTCP extends Thread {

    private ServerSocket serverSocket;
    private List<Alerte> alertes;
    private boolean actif;

    public ServeurTCP(List<Alerte> alertes) {
        this.alertes = alertes;
        this.actif = true;

        try {
            this.serverSocket = new ServerSocket(Configuration.PORT_TCP);
            System.out.println("✓ Serveur TCP démarré sur le port " + Configuration.PORT_TCP);
        } catch (IOException e) {
            System.err.println("✗ Erreur création serveur TCP: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        System.out.println(" En écoute des alertes TCP...");

        while (actif) {
            try {
                // Attendre une connexion d'un agent
                Socket clientSocket = serverSocket.accept();

                // Traiter l'alerte dans un thread séparé
                new Thread(() -> traiterAlerte(clientSocket)).start();

            } catch (IOException e) {
                if (actif) {
                    System.err.println("✗ Erreur acceptation connexion: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Traite une alerte reçue d'un agent
     */
    private void traiterAlerte(Socket socket) {
        try {
            // Recevoir l'alerte
            ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
            Alerte alerte = (Alerte) ois.readObject();

            // Stocker l'alerte
            synchronized (alertes) {
                alertes.add(alerte);
            }

            // Afficher l'alerte avec style
            System.out.println("\n" + "═".repeat(60));
            System.out.println(" ALERTE REÇUE ");
            System.out.println(alerte);
            System.out.println("═".repeat(60) + "\n");

            // Fermer la connexion
            socket.close();

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("✗ Erreur traitement alerte: " + e.getMessage());
        }
    }

    /**
     * Arrête le serveur TCP
     */
    public void arreter() {
        actif = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
                System.out.println("🔒 Serveur TCP fermé");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
