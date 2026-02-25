package modele;

import java.io.Serializable;
import java.util.Date;

public class Alerte implements Serializable {
    private static final long serialVersionUID = 1L;

    private String idAgent;
    private String typeAlerte; // "CPU", "MEMOIRE", "DISQUE"
    private double valeur;
    private String message;
    private Date timestamp;

    public Alerte(String idAgent, String typeAlerte, double valeur, String message) {
        this.idAgent = idAgent;
        this.typeAlerte = typeAlerte;
        this.valeur = valeur;
        this.message = message;
        this.timestamp = new Date();
    }

    // Getters
    public String getIdAgent() {
        return idAgent;
    }

    public String getTypeAlerte() {
        return typeAlerte;
    }

    public double getValeur() {
        return valeur;
    }

    public String getMessage() {
        return message;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return String.format("⚠️ ALERTE [%s] %s: %.2f%% - %s",
                idAgent, typeAlerte, valeur, message);
    }
}