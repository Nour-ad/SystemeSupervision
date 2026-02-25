package interface_utilisateur;

import serveur.IServeurRMI;
import utils.Configuration;
import java.rmi.Naming;

public class ConnexionRMI {

    private static IServeurRMI serveur;

    /**
     * Se connecte au serveur RMI
     */
    public static IServeurRMI connecter() throws Exception {
        if (serveur == null) {
            String url = "rmi://localhost:" + Configuration.PORT_RMI +
                    "/" + Configuration.NOM_SERVICE_RMI;
            serveur = (IServeurRMI) Naming.lookup(url);
            System.out.println("✓ Connecté au serveur RMI");
        }
        return serveur;
    }

    /**
     * Récupère le serveur RMI (doit être connecté avant)
     */
    public static IServeurRMI getServeur() {
        return serveur;
    }

    /**
     * Vérifie si la connexion est établie
     */
    public static boolean estConnecte() {
        return serveur != null;
    }
}