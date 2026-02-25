package utils;

public class Configuration {
    // Configuration réseau
    public static final int PORT_UDP = 9876;
    public static final int PORT_TCP = 9877;
    public static final String SERVEUR_HOST = "localhost";

    // Seuils d'alerte (en pourcentage)
    public static final double SEUIL_CPU =  80.0;
    public static final double SEUIL_MEMOIRE = 85.0;
    public static final double SEUIL_DISQUE = 90.0;

    // Fréquence d'envoi des données (millisecondes)
    public static final int INTERVALLE_ENVOI = 5000; // 5 secondes

    // Taille du buffer pour UDP
    public static final int TAILLE_BUFFER = 4096;

    // Configuration RMI
    public static final int PORT_RMI = 1099;
    public static final String NOM_SERVICE_RMI = "ServeurSupervision";
}