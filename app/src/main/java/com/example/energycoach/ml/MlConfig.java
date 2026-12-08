package com.example.energycoach.ml;

/** Paramètres du client d'estimation. */
public final class MlConfig {

    private MlConfig() {
    }

    /**
     * Adresse du serveur FastAPI. 10.0.2.2 = le PC, vu depuis l'émulateur.
     * Pour un vrai téléphone ou une publication, utiliser une adresse HTTPS.
     */
    public static final String BASE_URL = "http://10.0.2.2:8000";

    /** Doit correspondre au minimum du serveur (ENERGYCOACH_MIN_LOGS, 15 par défaut). */
    public static final int MIN_LOGS = 15;

    public static final int MAX_LOGS_SENT = 500;
    public static final int CONNECT_TIMEOUT_MS = 4000;
    public static final int READ_TIMEOUT_MS = 20000;
}