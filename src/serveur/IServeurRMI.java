package serveur;

import modele.DonneesAgent;
import modele.Alerte;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;
import modele.HistoriqueAgent;

public interface IServeurRMI extends Remote {

    /**
     * Récupère la liste de tous les agents connectés
     */
        Map<String, DonneesAgent> obtenirAgents() throws RemoteException;

    /**
     * Récupère les données d'un agent spécifique
     */
    DonneesAgent obtenirDonneesAgent(String idAgent) throws RemoteException;

    /**
     * Récupère toutes les alertes
     */
    List<Alerte> obtenirAlertes() throws RemoteException;

    /**
     * Récupère les alertes d'un agent spécifique
     */
    List<Alerte> obtenirAlertesAgent(String idAgent) throws RemoteException;

    /**
     * Efface toutes les alertes
     */
    void effacerAlertes() throws RemoteException;

    /**
     * Récupère le nombre d'agents connectés
     */
    int obtenirNombreAgents() throws RemoteException;

    /**
     * Récupère le nombre d'alertes
     */
    int obtenirNombreAlertes() throws RemoteException;

    /**
     * Récupère l'historique d'un agent
     */
    HistoriqueAgent obtenirHistoriqueAgent(String idAgent) throws RemoteException;

    /**
     * Récupère les statistiques moyennes d'un agent
     */
    Map<String, Double> obtenirStatistiquesMoyennes(String idAgent) throws RemoteException;

}