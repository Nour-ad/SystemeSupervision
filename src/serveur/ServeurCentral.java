package serveur;

import modele.Alerte;
import modele.DonneesAgent;
import utils.Configuration;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
import modele.HistoriqueAgent;


public class ServeurCentral {

    private Map<String, DonneesAgent> donneesAgents;
    private List<Alerte> alertes;
    private RecepteurUDP recepteurUDP;
    private ServeurTCP serveurTCP;
    private Map<String, HistoriqueAgent> historiques;

    public ServeurCentral() {
        // Utiliser ConcurrentHashMap pour la sécurité multi-thread
        this.donneesAgents = new ConcurrentHashMap<>();
        this.alertes = new CopyOnWriteArrayList<>();
        this.historiques = new ConcurrentHashMap<>();
    }

    public void demarrer() {
        System.out.println("╔═══════════════════════════════════════╗");
        System.out.println("║   SERVEUR CENTRAL - V1.0              ║");
        System.out.println("╚═══════════════════════════════════════╝");
        System.out.println();

        // Démarrer le récepteur UDP
        recepteurUDP = new RecepteurUDP(donneesAgents, historiques);
        recepteurUDP.start();

        // Démarrer le serveur TCP pour les alertes
        serveurTCP = new ServeurTCP(alertes);
        serveurTCP.start();

        // Démarrer le serveur RMI
        demarrerRMI();

        System.out.println("✓ Serveur démarré avec succès !");
        System.out.println(" Commandes disponibles:");
        System.out.println("   - 'list'    : Afficher les agents connectés");
        System.out.println("   - 'alertes' : Afficher les alertes reçues");
        System.out.println("   - 'quit'    : Arrêter le serveur");
        System.out.println();

        // Boucle de commandes
        Scanner scanner = new Scanner(System.in);
        while (true) {
            String commande = scanner.nextLine().trim();

            if (commande.equalsIgnoreCase("quit")) {
                System.out.println(" Arrêt du serveur...");
                recepteurUDP.arreter();
                serveurTCP.arreter();
                break;

            } else if (commande.equalsIgnoreCase("list")) {
                afficherAgents();

            } else if (commande.equalsIgnoreCase("alertes")) {
                afficherAlertes();

            } else if (!commande.isEmpty()) {
                System.out.println(" Commande inconnue. Utilisez 'list', 'alertes' ou 'quit'");
            }
        }

        scanner.close();
        System.out.println(" Serveur arrêté. Au revoir !");
    }

    private void demarrerRMI() {
        try {
            // Créer le registry RMI
            java.rmi.registry.LocateRegistry.createRegistry(Configuration.PORT_RMI);

            // Créer l'objet distant
            ServeurRMIImpl serveurRMI = new ServeurRMIImpl(donneesAgents, alertes, historiques);

            // Enregistrer l'objet dans le registry
            java.rmi.Naming.rebind("rmi://localhost:" + Configuration.PORT_RMI +
                    "/" + Configuration.NOM_SERVICE_RMI, serveurRMI);

            System.out.println("✓ Serveur RMI démarré sur le port " + Configuration.PORT_RMI);

        } catch (Exception e) {
            System.err.println("✗ Erreur démarrage RMI: " + e.getMessage());
            e.printStackTrace();
        }
    }
    /**
     * Affiche la liste des agents et leurs données
     */
    private void afficherAgents() {
        System.out.println("\n╔════════════════════════════════════════════════╗");
        System.out.println("║           AGENTS CONNECTÉS                     ║");
        System.out.println("╚════════════════════════════════════════════════╝");

        if (donneesAgents.isEmpty()) {
            System.out.println("  Aucun agent connecté pour le moment.");
        } else {
            System.out.println("  Nombre d'agents: " + donneesAgents.size());
            System.out.println();

            for (DonneesAgent donnees : donneesAgents.values()) {
                System.out.println("  🤖 " + donnees);
            }
        }

        System.out.println("════════════════════════════════════════════════\n");
    }

    /**
     * Affiche la liste des alertes reçues
     */
    private void afficherAlertes() {
        System.out.println("\n╔════════════════════════════════════════════════╗");
        System.out.println("║           ALERTES REÇUES                       ║");
        System.out.println("╚════════════════════════════════════════════════╝");

        if (alertes.isEmpty()) {
            System.out.println("  Aucune alerte pour le moment ");
        } else {
            System.out.println("  Nombre d'alertes: " + alertes.size());
            System.out.println();

            for (Alerte alerte : alertes) {
                System.out.println("  " + alerte);
            }
        }

        System.out.println("════════════════════════════════════════════════\n");
    }

    public static void main(String[] args) {
        ServeurCentral serveur = new ServeurCentral();
        serveur.demarrer();
    }
}
