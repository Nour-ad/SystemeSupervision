package test;

import serveur.IServeurRMI;
import modele.DonneesAgent;
import modele.Alerte;
import utils.Configuration;
import java.rmi.Naming;
import java.util.Map;
import java.util.List;

public class ClientRMITest {

    public static void main(String[] args) {
        System.out.println("╔═══════════════════════════════════════╗");
        System.out.println("║   CLIENT RMI - TEST                   ║");
        System.out.println("╚═══════════════════════════════════════╝");
        System.out.println();

        try {
            // 1. Se connecter au serveur RMI
            String url = "rmi://localhost:" + Configuration.PORT_RMI +
                    "/" + Configuration.NOM_SERVICE_RMI;

            System.out.println(" Connexion au serveur RMI...");
            IServeurRMI serveur = (IServeurRMI) Naming.lookup(url);
            System.out.println("✓ Connecté au serveur RMI !");
            System.out.println();

            // 2. Tester les méthodes RMI
            System.out.println(" Récupération des statistiques...");
            int nombreAgents = serveur.obtenirNombreAgents();
            int nombreAlertes = serveur.obtenirNombreAlertes();

            System.out.println("   - Agents connectés : " + nombreAgents);
            System.out.println("   - Alertes reçues   : " + nombreAlertes);
            System.out.println();

            // 3. Récupérer la liste des agents
            if (nombreAgents > 0) {
                System.out.println(" Liste des agents :");
                Map<String, DonneesAgent> agents = serveur.obtenirAgents();

                for (DonneesAgent donnees : agents.values()) {
                    System.out.println("   " + donnees);
                }
                System.out.println();
            }

            // 4. Récupérer les alertes
            if (nombreAlertes > 0) {
                System.out.println(" Liste des alertes :");
                List<Alerte> alertes = serveur.obtenirAlertes();

                // Afficher seulement les 5 dernières
                int debut = Math.max(0, alertes.size() - 5);
                for (int i = debut; i < alertes.size(); i++) {
                    System.out.println("   " + alertes.get(i));
                }

                if (alertes.size() > 5) {
                    System.out.println("   ... (" + (alertes.size() - 5) + " alertes supplémentaires)");
                }
                System.out.println();
            }

            System.out.println("✓ Test RMI réussi ! ");

        } catch (Exception e) {
            System.err.println("✗ Erreur lors du test RMI :");
            e.printStackTrace();
        }
    }
}
