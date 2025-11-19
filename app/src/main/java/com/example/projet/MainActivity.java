package com.example.projet;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.ObjectInputStream;

public class MainActivity extends AppCompatActivity {

    RadioGroup radioGroup;
    RadioButton radioX, radioO;
    Spinner spinnerNumGames;
    Button buttonPlay, buttonRules, buttonLoadSaved, buttonChangeLanguage;

    @Override
    protected void attachBaseContext(Context newBase) {
        String lang = LocaleHelper.getSavedLanguage(newBase);
        LocaleHelper.setLocale(newBase, lang);
        super.attachBaseContext(newBase);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        radioGroup = findViewById(R.id.radioGroupSymbol);
        radioX = findViewById(R.id.radioX);
        radioO = findViewById(R.id.radioO);
        spinnerNumGames = findViewById(R.id.spinnerNumGames);
        buttonPlay = findViewById(R.id.buttonPlay);
        buttonRules = findViewById(R.id.buttonRules);
        buttonLoadSaved = findViewById(R.id.buttonLoadSaved);
        buttonChangeLanguage = findViewById(R.id.buttonChangeLanguage);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"5", "10", "15"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerNumGames.setAdapter(adapter);

        buttonPlay.setOnClickListener(v -> {
            String chosenSymbol = radioX.isChecked() ? "X" : "O";
            int totalGames = Integer.parseInt((String) spinnerNumGames.getSelectedItem());

            Intent i = new Intent(MainActivity.this, GameActivity.class);
            i.putExtra("chosenSymbol", chosenSymbol);
            i.putExtra("totalGames", totalGames);
            startActivity(i);
        });

        buttonRules.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.alert_rules_title))
                    .setMessage(getString(R.string.alert_rules_message))
                    .setPositiveButton(getString(R.string.alert_ok), null)
                    .show();
        });

        buttonLoadSaved.setOnClickListener(v -> loadSavedTournament());

        buttonChangeLanguage.setOnClickListener(v -> showLanguageDialog());
    }

    private void loadSavedTournament() {
        File file = new File(getFilesDir(), "last_tournament.ser");
        if (!file.exists()) {
            Toast.makeText(this, getString(R.string.alert_no_tournament), Toast.LENGTH_SHORT).show();
            return;
        }

        try (FileInputStream fis = openFileInput("last_tournament.ser");
             ObjectInputStream ois = new ObjectInputStream(fis)) {

            TournamentResult tr = (TournamentResult) ois.readObject();
            String msg = getString(R.string.score_x_label) + " " + tr.scoreX + "\n"
                    + getString(R.string.score_o_label) + " " + tr.scoreO + "\n"
                    + getString(R.string.score_draws_label) + " " + tr.draws + "\n"
                    + getString(R.string.num_games) + ": " + tr.totalGames + "\n"
                    + "Vainqueur: " + tr.winner;
            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.alert_last_tournament_title))
                    .setMessage(msg)
                    .setPositiveButton(getString(R.string.alert_ok), null)
                    .show();

        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.alert_save_error) + ": " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void showLanguageDialog() {
        String[] languages = {"Français", "English", "العربية"};
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.title_game))
                .setItems(languages, (dialog, which) -> {
                    String langCode = "fr";
                    switch (which) {
                        case 0: langCode = "fr"; break;
                        case 1: langCode = "en"; break;
                        case 2: langCode = "ar"; break;
                    }
                    LocaleHelper.saveLanguage(this, langCode);
                    LocaleHelper.setLocale(this, langCode);

                    Intent intent = new Intent(this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finishAffinity();
                })
                .show();
    }
}
