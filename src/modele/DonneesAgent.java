package modele;

import java.io.Serializable;
import java.util.Date;

public class DonneesAgent implements Serializable {
    private static final long serialVersionUID = 1L;

    private String idAgent;
    private double cpuUsage;
    private double memoryUsage;
    private double diskUsage;
    private Date timestamp;

    // Constructeur
    public DonneesAgent(String idAgent, double cpuUsage, double memoryUsage, double diskUsage) {
        this.idAgent = idAgent;
        this.cpuUsage = cpuUsage;
        this.memoryUsage = memoryUsage;
        this.diskUsage = diskUsage;
        this.timestamp = new Date();
    }

    // Getters
    public String getIdAgent() {
        return idAgent;
    }

    public double getCpuUsage() {
        return cpuUsage;
    }

    public double getMemoryUsage() {
        return memoryUsage;
    }

    public double getDiskUsage() {
        return diskUsage;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    // Pour afficher les données facilement
    @Override
    public String toString() {
        return String.format("Agent[%s] CPU:%.2f%% RAM:%.2f%% Disk:%.2f%% Time:%s",
                idAgent, cpuUsage, memoryUsage, diskUsage, timestamp);
    }
}
