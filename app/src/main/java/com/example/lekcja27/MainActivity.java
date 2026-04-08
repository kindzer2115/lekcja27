package com.example.lekcja27;

import androidx.appcompat.app.AppCompatActivity;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.CompoundButton;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int DEFAULT_SESSION_MINUTES = 45;

    private Switch switchReminders, switchAdaptiveBreak;
    private SeekBar seekBarSession;
    private TextView tvSessionValue, tvSummary;
    private SessionPreferencesHelper prefsHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefsHelper = new SessionPreferencesHelper(this);

        switchReminders = findViewById(R.id.switchReminders);
        switchAdaptiveBreak = findViewById(R.id.switchAdaptiveBreak);
        seekBarSession = findViewById(R.id.seekBarSession);
        tvSessionValue = findViewById(R.id.tvSessionValue);
        tvSummary = findViewById(R.id.tvSummary);

        loadSettings();
        setupListeners();
    }

    private void setupListeners() {
        switchReminders.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                prefsHelper.saveRemindersEnabled(isChecked);
                updateSummary();
            }
        });

        // Zadanie 4: Listener dla przełącznika przerwy
        switchAdaptiveBreak.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                prefsHelper.saveAdaptiveBreakEnabled(isChecked);
                updateSummary();
            }
        });

        seekBarSession.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateSessionLabel(progressToMinutes(progress));
                updateSummary();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                int minutes = progressToMinutes(seekBar.getProgress());

                // Zadanie 1: Reguła spójności
                if (minutes > 70 && !switchReminders.isChecked()) {
                    Toast.makeText(MainActivity.this, "Długa sesja! Włączono przypomnienia automatycznie.", Toast.LENGTH_SHORT).show();
                    switchReminders.setChecked(true);
                    prefsHelper.saveRemindersEnabled(true);
                }

                prefsHelper.saveSessionMinutes(minutes);
                updateSummary();
            }
        });
    }

    private void loadSettings() {
        switchReminders.setChecked(prefsHelper.loadRemindersEnabled());
        switchAdaptiveBreak.setChecked(prefsHelper.loadAdaptiveBreakEnabled());
        int sessionMinutes = prefsHelper.loadSessionMinutes(DEFAULT_SESSION_MINUTES);
        seekBarSession.setProgress(minutesToProgress(sessionMinutes));

        updateSessionLabel(sessionMinutes);
        updateSummary();
    }

    private int progressToMinutes(int progress) {
        return 15 + (progress * 5);
    }

    private int minutesToProgress(int minutes) {
        return (Math.max(15, Math.min(90, minutes)) - 15) / 5;
    }

    // Zadanie 3: Kolorowe poziomy obciążenia (bez długich if-else)
    private void updateSummaryColor(int minutes) {
        if (minutes <= 35) {
            tvSummary.setTextColor(Color.parseColor("#2E7D32")); // Zielony
            return;
        }
        if (minutes <= 60) {
            tvSummary.setTextColor(Color.parseColor("#EF6C00")); // Pomarańczowy
            return;
        }
        tvSummary.setTextColor(Color.RED);
    }

    private void updateSummary() {
        boolean reminders = switchReminders.isChecked();
        int minutes = progressToMinutes(seekBarSession.getProgress());

        int basePoints = minutes / 5;
        int points = reminders ? basePoints + 2 : basePoints;

        // Zadanie 4: Obliczanie przerwy
        String breakInfo = "";
        if (switchAdaptiveBreak.isChecked()) {
            int breakMin = (int) Math.ceil(minutes * 0.2);
            breakInfo = "\n• Rekomendowana przerwa: " + breakMin + " min";
        }

        // Zadanie 2: Średnia z historii
        double avg = prefsHelper.getAverageFromHistory();

        updateSummaryColor(minutes);

        String summary = String.format(Locale.getDefault(),
                "Plan sesji:\n• Czas: %d min\n• Przypomnienia: %s\n• Punkty skupienia: %d%s\n• Średni czas (ostatnie 5): %.1f min",
                minutes, (reminders ? "włączone" : "wyłączone"), points, breakInfo, avg);

        tvSummary.setText(summary);
    }

    private void updateSessionLabel(int minutes) {
        tvSessionValue.setText(String.format(Locale.getDefault(), "%d min", minutes));
    }
}