package com.example.lekcja27;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Zadanie 5: Refaktoryzacja do klasy pomocniczej
public class SessionPreferencesHelper {
    private static final String PREFS_NAME = "StudySessionPrefs";
    private static final String KEY_REMINDERS = "RemindersEnabled";
    private static final String KEY_SESSION_MINUTES = "SessionMinutes";
    private static final String KEY_ADAPTIVE_BREAK = "AdaptiveBreak";
    private static final String KEY_HISTORY = "SessionHistory";

    private final SharedPreferences sharedPreferences;

    public SessionPreferencesHelper(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void saveRemindersEnabled(boolean enabled) {
        sharedPreferences.edit().putBoolean(KEY_REMINDERS, enabled).apply();
    }

    public boolean loadRemindersEnabled() {
        return sharedPreferences.getBoolean(KEY_REMINDERS, true);
    }

    public void saveSessionMinutes(int minutes) {
        sharedPreferences.edit().putInt(KEY_SESSION_MINUTES, minutes).apply();
        saveToHistory(minutes);
    }

    public int loadSessionMinutes(int defaultValue) {
        return sharedPreferences.getInt(KEY_SESSION_MINUTES, defaultValue);
    }

    public void saveAdaptiveBreakEnabled(boolean enabled) {
        sharedPreferences.edit().putBoolean(KEY_ADAPTIVE_BREAK, enabled).apply();
    }

    public boolean loadAdaptiveBreakEnabled() {
        return sharedPreferences.getBoolean(KEY_ADAPTIVE_BREAK, false);
    }

    // Zadanie 2: Zarządzanie historią 5 ostatnich wartości
    private void saveToHistory(int minutes) {
        String currentHistory = sharedPreferences.getString(KEY_HISTORY, "");
        List<String> list = new ArrayList<>();
        if (!currentHistory.isEmpty()) {
            list.addAll(Arrays.asList(currentHistory.split(",")));
        }

        list.add(String.valueOf(minutes));
        if (list.size() > 5) {
            list.remove(0);
        }

        sharedPreferences.edit().putString(KEY_HISTORY, TextUtils.join(",", list)).apply();
    }

    public double getAverageFromHistory() {
        String currentHistory = sharedPreferences.getString(KEY_HISTORY, "");
        if (currentHistory.isEmpty()) return 0;

        String[] items = currentHistory.split(",");
        double sum = 0;
        for (String item : items) {
            sum += Integer.parseInt(item);
        }
        return sum / items.length;
    }
}