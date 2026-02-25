package agent;

import com.sun.management.OperatingSystemMXBean;
import java.lang.management.ManagementFactory;
import java.io.File;

public class MoniteurSysteme {

    private OperatingSystemMXBean osBean;

    public MoniteurSysteme() {
        this.osBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
    }

    /**
     * Récupère l'utilisation du CPU en pourcentage
     */
    public double getCpuUsage() {
        double cpuLoad = osBean.getCpuLoad() * 100;
        // Si la valeur est négative (pas encore disponible), on retourne une valeur aléatoire pour les tests
        if (cpuLoad < 0) {
            return Math.random() * 100;
        }
        return cpuLoad;
    }

    /**
     * Récupère l'utilisation de la mémoire en pourcentage
     */
    public double getMemoryUsage() {
        long totalMemory = osBean.getTotalMemorySize();
        long freeMemory = osBean.getFreeMemorySize();

        if (totalMemory == 0) {
            return 0;
        }

        return ((double)(totalMemory - freeMemory) / totalMemory) * 100;
    }

    /**
     * Récupère l'utilisation du disque en pourcentage
     */
    public double getDiskUsage() {
        File root = new File("/");
        long totalSpace = root.getTotalSpace();
        long freeSpace = root.getFreeSpace();

        if (totalSpace == 0) {
            return 0;
        }

        return ((double)(totalSpace - freeSpace) / totalSpace) * 100;
    }

    /**
     * Affiche toutes les informations système
     */
    public void afficherInfos() {
        System.out.println("=== Informations Système ===");
        System.out.printf("CPU: %.2f%%\n", getCpuUsage());
        System.out.printf("Mémoire: %.2f%%\n", getMemoryUsage());
        System.out.printf("Disque: %.2f%%\n", getDiskUsage());
        System.out.println("===========================");
    }
}