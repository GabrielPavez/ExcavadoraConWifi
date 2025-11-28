package com.devst.app;

import android.content.Context;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Clase Helper para manejar el guardado de misiones (SharedPreferences).
public class MissionManager {

    private static final String PREFS_NAME = "MissionPrefs";
    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;

    // Claves (Keys) para guardar los valores
    public static final String KEY_LOGIN_COUNT = "login_count";
    public static final String KEY_CAMERA_COUNT = "camera_count";
    public static final String KEY_EXCAVATOR_COUNT = "excavator_count";
    public static final String KEY_LED_COUNT = "led_count";
    public static final String KEY_CONSECUTIVE_DAYS = "consecutive_days";
    public static final String KEY_LAST_LOGIN_DATE = "last_login_date";
    public static final String KEY_PROFILE_COMPLETE = "profile_complete";

    public MissionManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    // Método genérico para sumar 1 a un contador, con un límite.
    private void incrementCount(String key, int max) {
        int currentCount = prefs.getInt(key, 0);
        if (currentCount < max) {
            editor.putInt(key, currentCount + 1);
            editor.apply();
        }
    }

    // --- Métodos de incremento (llamados desde HomeActivity) ---

    public void incrementCameraView() {
        incrementCount(KEY_CAMERA_COUNT, 5);
    }

    public void incrementExcavatorUse() {
        incrementCount(KEY_EXCAVATOR_COUNT, 10);
    }

    public void incrementLedControlUse() {
        incrementCount(KEY_LED_COUNT, 20);
    }

    // Marca la misión de perfil como completada (1).
    public void completeProfileMission() {
        if (prefs.getInt(KEY_PROFILE_COMPLETE, 0) == 0) {
            editor.putInt(KEY_PROFILE_COMPLETE, 1);
            editor.apply();
        }
    }

    // Actualiza la misión de login y la de días consecutivos.
    public void handleLogin() {
        if (prefs.getInt(KEY_LOGIN_COUNT, 0) == 0) {
            editor.putInt(KEY_LOGIN_COUNT, 1);
        }
        checkConsecutiveDays();
        editor.apply();
    }

    // Lógica para contar los días seguidos de login.
    private void checkConsecutiveDays() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String todayStr = sdf.format(new Date());
        String lastLoginStr = prefs.getString(KEY_LAST_LOGIN_DATE, "");

        if (todayStr.equals(lastLoginStr)) {
            return; // Ya inició sesión hoy
        }

        int consecutiveDays = prefs.getInt(KEY_CONSECUTIVE_DAYS, 0);
        String yesterdayStr = sdf.format(new Date(System.currentTimeMillis() - 86400000L)); // 1 día en ms

        if (lastLoginStr.equals(yesterdayStr)) {
            consecutiveDays++; // Suma racha
        } else {
            consecutiveDays = 1; // Reinicia racha
        }

        if (consecutiveDays > 7) {
            consecutiveDays = 7;
        }

        editor.putInt(KEY_CONSECUTIVE_DAYS, consecutiveDays);
        editor.putString(KEY_LAST_LOGIN_DATE, todayStr);
    }

    // --- Métodos para leer el progreso (llamados desde MisionesActivity) ---

    public int getLoginCount() {
        return prefs.getInt(KEY_LOGIN_COUNT, 0);
    }

    public int getCameraCount() {
        return prefs.getInt(KEY_CAMERA_COUNT, 0);
    }

    public int getExcavatorCount() {
        return prefs.getInt(KEY_EXCAVATOR_COUNT, 0);
    }

    public int getConsecutiveDays() {
        return prefs.getInt(KEY_CONSECUTIVE_DAYS, 0);
    }

    public int getLedCount() {
        return prefs.getInt(KEY_LED_COUNT, 0);
    }

    public int getProfileCount() {
        return prefs.getInt(KEY_PROFILE_COMPLETE, 0);
    }
}