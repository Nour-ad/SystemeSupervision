package utils;

import modele.Utilisateur;
import modele.Utilisateur.RoleUtilisateur;
import java.util.HashMap;
import java.util.Map;

public class GestionnaireUtilisateurs {

    private static Map<String, Utilisateur> utilisateurs = new HashMap<>();

    // Initialiser avec des utilisateurs par défaut
    static {
        // Créer un admin par défaut
        utilisateurs.put("admin", new Utilisateur("admin", "admin123", RoleUtilisateur.ADMIN));

        // Créer quelques utilisateurs normaux
        utilisateurs.put("user", new Utilisateur("user", "user123", RoleUtilisateur.UTILISATEUR));
        utilisateurs.put("operateur", new Utilisateur("operateur", "oper123", RoleUtilisateur.UTILISATEUR));
    }

    /**
     * Authentifie un utilisateur
     * @return L'utilisateur si authentification réussie, null sinon
     */
    public static Utilisateur authentifier(String nomUtilisateur, String motDePasse) {
        Utilisateur user = utilisateurs.get(nomUtilisateur);

        if (user != null && user.getMotDePasse().equals(motDePasse)) {
            return user;
        }

        return null;
    }

    /**
     * Ajoute un nouvel utilisateur (uniquement pour les admins)
     */
    public static boolean ajouterUtilisateur(String nomUtilisateur, String motDePasse, RoleUtilisateur role) {
        if (utilisateurs.containsKey(nomUtilisateur)) {
            return false; // L'utilisateur existe déjà
        }

        utilisateurs.put(nomUtilisateur, new Utilisateur(nomUtilisateur, motDePasse, role));
        return true;
    }

    /**
     * Récupère tous les utilisateurs
     */
    public static Map<String, Utilisateur> obtenirTousLesUtilisateurs() {
        return new HashMap<>(utilisateurs);
    }

    /**
     * Supprime un utilisateur
     */
    public static boolean supprimerUtilisateur(String nomUtilisateur) {
        if ("admin".equals(nomUtilisateur)) {
            return false; // Ne pas supprimer l'admin principal
        }
        return utilisateurs.remove(nomUtilisateur) != null;
    }
}