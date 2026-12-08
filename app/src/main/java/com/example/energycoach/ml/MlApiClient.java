package com.example.energycoach.ml;

import android.util.Log;

import com.example.energycoach.entities.EnergyLog;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.List;

/**
 * Client HTTP de l'API d'estimation. Appel BLOQUANT : à utiliser hors du thread principal.
 * Ne lève jamais d'exception : toute panne devient un MlResult.
 */
public final class MlApiClient {

    private static final String TAG = "MlApiClient";

    private MlApiClient() {
    }

    /** @param logs saisies de l'utilisateur, de la plus ancienne à la plus récente */
    public static MlResult estimate(List<EnergyLog> logs, long targetTime) {
        int total = logs == null ? 0 : logs.size();
        // Historique trop court : on ne contacte même pas le serveur, rien ne quitte l'appareil
        if (total < MlConfig.MIN_LOGS) {
            return MlResult.insufficient(MlConfig.MIN_LOGS, total);
        }

        HttpURLConnection connection = null;
        try {
            byte[] body = buildPayload(logs, targetTime).getBytes(StandardCharsets.UTF_8);

            URL url = new URL(MlConfig.BASE_URL + "/estimate");
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(MlConfig.CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(MlConfig.READ_TIMEOUT_MS);
            connection.setDoOutput(true);
            connection.setFixedLengthStreamingMode(body.length);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setRequestProperty("Accept", "application/json");

            try (OutputStream out = connection.getOutputStream()) {
                out.write(body);
            }

            int code = connection.getResponseCode();
            if (code != HttpURLConnection.HTTP_OK) {
                Log.w(TAG, "Réponse HTTP " + code);
                return MlResult.error();
            }
            return parse(readAll(connection.getInputStream()));
        } catch (IOException e) {
            // Serveur éteint, hors délai, pas de réseau...
            Log.w(TAG, "Serveur injoignable : " + e.getClass().getSimpleName());
            return MlResult.unreachable();
        } catch (JSONException e) {
            Log.w(TAG, "Réponse illisible");
            return MlResult.error();
        } catch (RuntimeException e) {
            Log.w(TAG, "Erreur inattendue : " + e.getClass().getSimpleName());
            return MlResult.error();
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static String buildPayload(List<EnergyLog> logs, long targetTime)
            throws JSONException {
        int from = Math.max(0, logs.size() - MlConfig.MAX_LOGS_SENT);
        JSONArray array = new JSONArray();
        for (EnergyLog log : logs.subList(from, logs.size())) {
            JSONObject item = new JSONObject();
            item.put("timestamp", log.getDateTime());
            item.put("hour", hourOf(log.getDateTime()));
            item.put("day_of_week", dayOfWeekOf(log.getDateTime()));
            item.put("energy", log.getEnergyLevel());
            item.put("fatigue", log.getFatigueLevel());
            item.put("sleep_hours", log.getSleepDuration());
            item.put("sleep_quality", log.getSleepQuality());
            array.put(item);
        }
        JSONObject root = new JSONObject();
        root.put("logs", array);
        root.put("target_hour", hourOf(targetTime));
        root.put("target_day_of_week", dayOfWeekOf(targetTime));
        return root.toString();
    }

    private static MlResult parse(String text) throws JSONException {
        JSONObject json = new JSONObject(text);
        if (!json.optBoolean("available", false)) {
            if ("insufficient_data".equals(json.optString("reason"))) {
                return MlResult.insufficient(
                        json.optInt("required", MlConfig.MIN_LOGS), json.optInt("current", 0));
            }
            return MlResult.error();
        }
        return MlResult.available(
                json.getDouble("estimate"),
                json.isNull("mae") ? Double.NaN : json.optDouble("mae", Double.NaN),
                json.optInt("samples", 0),
                json.optBoolean("better_than_average", false));
    }

    private static String readAll(InputStream stream) throws IOException {
        StringBuilder text = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                text.append(line);
            }
        }
        return text.toString();
    }

    private static int hourOf(long time) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(time);
        return calendar.get(Calendar.HOUR_OF_DAY);
    }

    /** 0 = lundi ... 6 = dimanche (convention du serveur). */
    private static int dayOfWeekOf(long time) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(time);
        // Calendar : dimanche = 1, lundi = 2 ...
        return (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7;
    }
}