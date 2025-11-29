package com.example.projet;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.view.LayoutInflater;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.widget.TextView;
import android.widget.ListView;
import android.view.ViewGroup;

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

        // Spinner values
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                R.layout.spinner_item_custom, // ton nouveau layout
                new String[]{"5", "10", "15"});
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_custom);
        spinnerNumGames.setAdapter(adapter);
        // Start game
        buttonPlay.setOnClickListener(v -> {
            String chosenSymbol = radioX.isChecked() ? "X" : "O";
            int totalGames = Integer.parseInt((String) spinnerNumGames.getSelectedItem());

            Intent i = new Intent(MainActivity.this, GameActivity.class);
            i.putExtra("chosenSymbol", chosenSymbol);
            i.putExtra("totalGames", totalGames);
            startActivity(i);
        });

        // Rules dialog (modern)
        buttonRules.setOnClickListener(v -> {
            showModernDialog(
                    getString(R.string.alert_rules_title),
                    getString(R.string.alert_rules_message),
                    getString(R.string.alert_ok),
                    null
            );
        });

        // Load saved tournament
        buttonLoadSaved.setOnClickListener(v -> loadSavedTournament());

        // Language dialog (modern)
        buttonChangeLanguage.setOnClickListener(v -> showLanguageDialog());
    }

    // -------------------- MODERN CUSTOM DIALOG --------------------
    private void showModernDialog(String title, String message, String buttonText, Runnable action) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        android.view.View view = getLayoutInflater().inflate(R.layout.custom_alert, null);
        builder.setView(view);
        AlertDialog dialog = builder.create();

        android.widget.TextView tvTitle = view.findViewById(R.id.title);
        android.widget.TextView tvMessage = view.findViewById(R.id.msg);
        android.widget.Button btnOk = view.findViewById(R.id.btn_ok);

        tvTitle.setText(title);
        tvMessage.setText(message);
        btnOk.setText(buttonText);

        btnOk.setOnClickListener(v -> {
            dialog.dismiss();
            if (action != null) action.run();
        });
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.show();

        // ➤ Redimensionnement 80% largeur écran
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.8),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }
    }

    // -------------------- LOAD SAVED TOURNAMENT --------------------
    private void loadSavedTournament() {
        File file = new File(getFilesDir(), "last_tournament.ser");
        if (!file.exists()) {
            showModernDialog(
                    getString(R.string.alert_last_tournament_title),
                    getString(R.string.alert_no_tournament),
                    getString(R.string.alert_ok),
                    null
            );
            return;
        }

        try (FileInputStream fis = openFileInput("last_tournament.ser");
             ObjectInputStream ois = new ObjectInputStream(fis)) {

            TournamentResult tr = (TournamentResult) ois.readObject();

            String msg = getString(R.string.score_x_label) + " " + tr.scoreX + "\n"
                    + getString(R.string.score_o_label) + " " + tr.scoreO + "\n"
                    + getString(R.string.score_draws_label) + " " + tr.draws + "\n"
                    + getString(R.string.num_games) + ": " + tr.totalGames + "\n"
                    + getString(R.string.winner)+ tr.winner;

            showModernDialog(
                    getString(R.string.alert_last_tournament_title),
                    msg,
                    getString(R.string.alert_ok),
                    null
            );

        } catch (Exception e) {
            showModernDialog(
                    getString(R.string.alert_save_error),
                    e.getMessage(),
                    getString(R.string.alert_ok),
                    null
            );
        }
    }

    // -------------------- CHANGE LANGUAGE --------------------
    private void showLanguageDialog() {
        String[] languages = {"Français", "English", "العربية"};

        // Inflate du layout custom
        android.view.View view = getLayoutInflater().inflate(R.layout.dialog_language, null);
        TextView tvTitle = view.findViewById(R.id.dialog_title);
        ListView listView = view.findViewById(R.id.dialog_list);

        // Adapter avec texte blanc (version qui compile parfaitement)
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_list_item_1, android.R.id.text1, languages) {

            @Override
            public android.view.View getView(int position, android.view.View convertView, ViewGroup parent) {
                android.view.View v = super.getView(position, convertView, parent);
                TextView textView = (TextView) v.findViewById(android.R.id.text1);
                textView.setTextColor(Color.WHITE);           // Texte blanc
                return v;
            }
        };

        listView.setAdapter(adapter);

        AlertDialog dialog = new AlertDialog.Builder(this, R.style.MyDialogTheme)
                .setView(view)
                .create();

        dialog.show();

        // Redimensionnement 80% de l’écran
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.8),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        // Gestion du clic (exactement comme avant)
        listView.setOnItemClickListener((parent, v, which, id) -> {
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

            dialog.dismiss();
        });
    }

}
