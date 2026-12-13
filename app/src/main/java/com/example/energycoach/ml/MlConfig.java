package com.example.energycoach.ml;
public final class MlConfig {

    private MlConfig() {
    }

    public static final String BASE_URL = "http://10.0.2.2:8000";

    public static final int MIN_LOGS = 15;

    public static final int MAX_LOGS_SENT = 500;
    public static final int CONNECT_TIMEOUT_MS = 4000;
    public static final int READ_TIMEOUT_MS = 20000;
}