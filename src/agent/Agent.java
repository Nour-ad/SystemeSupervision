package agent;

import java.util.Scanner;

public class Agent {

    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════╗");
        System.out.println("║   AGENT DE SURVEILLANCE - V1.0    ║");
        System.out.println("╚═══════════════════════════════════╝");
        System.out.println();

        // Générer un ID unique pour cet agent
        String idAgent = "Agent-" + System.currentTimeMillis();

        // Si un nom est passé en argument, on l'utilise
        if (args.length > 0) {
            idAgent = args[0];
        }

        System.out.println(" ID de l'agent: " + idAgent);
        System.out.println(" Serveur cible: localhost:9876");
        System.out.println();

        // Créer et démarrer l'envoyeur de données
        EnvoyeurDonnees envoyeur = new EnvoyeurDonnees(idAgent);
        envoyeur.start();

        System.out.println("✓ Agent démarré avec succès !");
        System.out.println(" Envoi des données toutes les 5 secondes...");
        System.out.println(" Tapez 'quit' pour arrêter l'agent");
        System.out.println();

        // Attendre la commande "quit" pour arrêter
        Scanner scanner = new Scanner(System.in);
        while (true) {
            String commande = scanner.nextLine();
            if (commande.equalsIgnoreCase("quit")) {
                System.out.println(" Arrêt de l'agent...");
                envoyeur.arreter();
                break;
            }
        }

        scanner.close();
        System.out.println("Agent arrêté. Au revoir !");
    }
}