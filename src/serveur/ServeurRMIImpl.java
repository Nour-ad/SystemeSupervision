package serveur;

import modele.Alerte;
import modele.DonneesAgent;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.stream.Collectors;
import modele.HistoriqueAgent;

public class ServeurRMIImpl extends UnicastRemoteObject implements IServeurRMI {

    private Map<String, DonneesAgent> donneesAgents;
    private List<Alerte> alertes;
    private Map<String, HistoriqueAgent> historiques;

    public ServeurRMIImpl(Map<String, DonneesAgent> donneesAgents,
                          List<Alerte> alertes,
                          Map<String, HistoriqueAgent> historiques)
            throws RemoteException {
        super();
        this.donneesAgents = donneesAgents;
        this.alertes = alertes;
        this.historiques = historiques;
    }

    @Override
    public Map<String, DonneesAgent> obtenirAgents() throws RemoteException {
        return new HashMap<>(donneesAgents);
    }

    @Override
    public DonneesAgent obtenirDonneesAgent(String idAgent) throws RemoteException {
        return donneesAgents.get(idAgent);
    }

    @Override
    public List<Alerte> obtenirAlertes() throws RemoteException {
        return new ArrayList<>(alertes);
    }

    @Override
    public List<Alerte> obtenirAlertesAgent(String idAgent) throws RemoteException {
        return alertes.stream()
                .filter(a -> a.getIdAgent().equals(idAgent))
                .collect(Collectors.toList());
    }

    @Override
    public void effacerAlertes() throws RemoteException {
        alertes.clear();
        System.out.println("🗑️ Alertes effacées");
    }

    @Override
    public int obtenirNombreAgents() throws RemoteException {
        return donneesAgents.size();
    }

    @Override
    public int obtenirNombreAlertes() throws RemoteException {
        return alertes.size();
    }
    @Override
    public HistoriqueAgent obtenirHistoriqueAgent(String idAgent) throws RemoteException {
        return historiques.get(idAgent);
    }

    @Override
    public Map<String, Double> obtenirStatistiquesMoyennes(String idAgent) throws RemoteException {
        HistoriqueAgent historique = historiques.get(idAgent);
        Map<String, Double> stats = new HashMap<>();

        if (historique == null || historique.getTaille() == 0) {
            stats.put("cpu", 0.0);
            stats.put("memoire", 0.0);
            stats.put("disque", 0.0);
            return stats;
        }

        List<HistoriqueAgent.PointHistorique> points = historique.getHistorique();

        double sommeCpu = 0, sommeMemoire = 0, sommeDisque = 0;
        for (HistoriqueAgent.PointHistorique point : points) {
            sommeCpu += point.getCpu();
            sommeMemoire += point.getMemoire();
            sommeDisque += point.getDisque();
        }

        int taille = points.size();
        stats.put("cpu", sommeCpu / taille);
        stats.put("memoire", sommeMemoire / taille);
        stats.put("disque", sommeDisque / taille);

        return stats;
    }
}