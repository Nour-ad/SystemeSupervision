package modele;

import java.io.Serializable;

public class Utilisateur implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nomUtilisateur;
    private String motDePasse;
    private RoleUtilisateur role;

    public enum RoleUtilisateur {
        ADMIN,
        UTILISATEUR
    }

    public Utilisateur(String nomUtilisateur, String motDePasse, RoleUtilisateur role) {
        this.nomUtilisateur = nomUtilisateur;
        this.motDePasse = motDePasse;
        this.role = role;
    }

    public String getNomUtilisateur() {
        return nomUtilisateur;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public RoleUtilisateur getRole() {
        return role;
    }

    public boolean estAdmin() {
        return role == RoleUtilisateur.ADMIN;
    }

    @Override
    public String toString() {
        return nomUtilisateur + " (" + role + ")";
    }
}