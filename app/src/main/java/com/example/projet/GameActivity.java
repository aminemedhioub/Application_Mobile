package com.example.projet;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaPlayer;           // ← AJOUTÉ
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;
import android.widget.LinearLayout;

import java.io.FileOutputStream;
import java.io.ObjectOutputStream;

public class GameActivity extends AppCompatActivity {

    private String chosenSymbol;
    private int totalGames;
    private int currentGame = 1;
    private int scoreX = 0, scoreO = 0, draws = 0;

    private TextView textPartie, tvScoreX, tvScoreO, tvDraws;
    private Button[] buttons = new Button[9];
    private Button buttonResetCurrent, buttonAbort;

    private char[] board = new char[9];
    private char currentTurn;

    private VictoryLineView victoryLine;
    private int lastWinningLine = -1;

    // ← AJOUTÉ : Son de victoire uniquement
    private MediaPlayer victorySound;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        chosenSymbol = getIntent().getStringExtra("chosenSymbol");
        totalGames = getIntent().getIntExtra("totalGames", 5);

        textPartie = findViewById(R.id.textPartie);
        tvScoreX = findViewById(R.id.scoreX);
        tvScoreO = findViewById(R.id.scoreO);
        tvDraws = findViewById(R.id.scoreDraws);

        buttons[0] = findViewById(R.id.button0);
        buttons[1] = findViewById(R.id.button1);
        buttons[2] = findViewById(R.id.button2);
        buttons[3] = findViewById(R.id.button3);
        buttons[4] = findViewById(R.id.button4);
        buttons[5] = findViewById(R.id.button5);
        buttons[6] = findViewById(R.id.button6);
        buttons[7] = findViewById(R.id.button7);
        buttons[8] = findViewById(R.id.button8);

        buttonResetCurrent = findViewById(R.id.buttonResetCurrent);
        buttonAbort = findViewById(R.id.buttonAbort);

        victoryLine = findViewById(R.id.victoryLine);

        // ← AJOUTÉ : Initialisation du son de victoire
        victorySound = MediaPlayer.create(this, R.raw.victory);

        for (int i = 0; i < 9; i++) {
            final int idx = i;
            buttons[i].setOnClickListener(v -> onCellClicked(idx));
        }

        buttonResetCurrent.setOnClickListener(v -> resetBoard());

        buttonAbort.setOnClickListener(v -> {
            View view = getLayoutInflater().inflate(R.layout.custom_alert_abort, null);

            TextView tvTitle = view.findViewById(R.id.title);
            TextView tvMsg   = view.findViewById(R.id.msg);
            Button btnYes    = view.findViewById(R.id.btn_positive);
            Button btnNo     = view.findViewById(R.id.btn_negative);

            // Tu peux laisser le texte du XML ou le changer ici
            tvTitle.setText(getString(R.string.alert_abort_title));
            tvMsg.setText(getString(R.string.alert_abort_message));

            AlertDialog dialog = new AlertDialog.Builder(this, R.style.MyDialogTheme)
                    .setView(view)
                    .setCancelable(false)
                    .create();

            btnYes.setOnClickListener(click -> {
                dialog.dismiss();
                finish();
            });

            btnNo.setOnClickListener(click -> dialog.dismiss());

            dialog.show();

            // Taille parfaite et fond transparent
            if (dialog.getWindow() != null) {
                int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.80);
                dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }
        });
        startNewGame();
        updateScoresUI();
    }

    private void startNewGame() {
        currentTurn = chosenSymbol.charAt(0);
        resetBoard();
        updatePartieLabel();
    }

    private void resetBoard() {
        for (int i = 0; i < 9; i++) {
            board[i] = '\0';
            buttons[i].setText("");
            buttons[i].setEnabled(true);
        }
        if (victoryLine != null) victoryLine.hideLine();
        lastWinningLine = -1;
    }

    private void onCellClicked(int idx) {
        if (board[idx] != '\0') return;

        board[idx] = currentTurn;
        buttons[idx].setText(String.valueOf(currentTurn));
        buttons[idx].setEnabled(false);

        char winner = checkWinner();

        if (winner != '\0' || isBoardFull()) {
            for (Button b : buttons) b.setEnabled(false);

            if (winner != '\0') {
                if (winner == 'X') scoreX++;
                else scoreO++;

                victoryLine.showVictory(lastWinningLine);

                // ← AJOUTÉ : Joue le son de victoire
                if (victorySound != null) {
                    victorySound.seekTo(0);
                    victorySound.start();
                }

                buttons[0].postDelayed(() ->
                                showEndOfPartieDialog(winner + " " + getString(R.string.alert_gagne))
                        , 1600);
            } else {
                draws++;
                buttons[0].postDelayed(() ->
                                showEndOfPartieDialog(getString(R.string.score_draws_label))
                        , 800);
            }

            updateScoresUI();
        } else {
            currentTurn = (currentTurn == 'X') ? 'O' : 'X';
        }
    }

    // --------------------------
    // DIALOG MODERNE AVEC BTN_OK
    // --------------------------
    private void showStyledDialog(String title, String msg, Runnable onOk) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.MyDialogTheme);

        View view = getLayoutInflater().inflate(R.layout.custom_alert, null);

        TextView tvTitle = view.findViewById(R.id.title);
        TextView tvMsg = view.findViewById(R.id.msg);
        Button btnOk = view.findViewById(R.id.btn_ok);

        tvTitle.setText(title);
        tvMsg.setText(msg);

        AlertDialog dialog = builder.create();
        dialog.setView(view);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.setCancelable(false);

        dialog.show();
        int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.80);
        dialog.getWindow().setLayout(width, LinearLayout.LayoutParams.WRAP_CONTENT);

        btnOk.setOnClickListener(v -> {
            dialog.dismiss();
            if (onOk != null) onOk.run();
        });
    }

    // -------- FIN DE PARTIE --------
    private void showEndOfPartieDialog(String message) {
        showStyledDialog(
                getString(R.string.title_game),
                message,
                () -> {
                    currentGame++;
                    if (currentGame > totalGames) showTournamentResult();
                    else startNewGame();
                }
        );
    }

    // -------- FIN DE TOURNOI --------
    private void showTournamentResult() {
        String winnerText;
        if (scoreX > scoreO) {
            winnerText = "X " + getString(R.string.alert_gagne);
        } else if (scoreO > scoreX) {
            winnerText = "O " + getString(R.string.alert_gagne);
        } else {
            winnerText = getString(R.string.score_draws_label);
        }

        String fullMessage = getString(R.string.score_x_label) + " " + scoreX + "\n" +
                getString(R.string.score_o_label) + " " + scoreO + "\n" +
                getString(R.string.score_draws_label) + " " + draws + "\n\n" +
                winnerText;

        // Utilise EXACTEMENT le même layout que tes autres dialogs
        View view = getLayoutInflater().inflate(R.layout.custom_alert1, null);

        TextView tvTitle = view.findViewById(R.id.title);
        TextView tvMsg   = view.findViewById(R.id.msg);
        Button btnPositive = view.findViewById(R.id.btn_positive);
        Button btnNegative = view.findViewById(R.id.btn_negative);

        tvTitle.setText(getString(R.string.title_game));
        tvMsg.setText(fullMessage);

        AlertDialog dialog = new AlertDialog.Builder(this, R.style.MyDialogTheme)
                .setView(view)
                .setCancelable(false)
                .create();

        btnPositive.setOnClickListener(v -> {
            saveTournamentAndReturn();
            dialog.dismiss();
        });

        btnNegative.setOnClickListener(v -> {
            finish();
            dialog.dismiss();
        });

        dialog.show();

        // Même taille que tous tes autres dialogs
        if (dialog.getWindow() != null) {
            int width = (int) (getResources().getDisplayMetrics().widthPixels * 0.80);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
    }
    private void saveTournamentAndReturn() {
        String winner;
        if (scoreX > scoreO) winner = "X";
        else if (scoreO > scoreX) winner = "O";
        else winner = getString(R.string.score_draws_label);

        TournamentResult tr = new TournamentResult(scoreX, scoreO, draws, totalGames, winner);

        try (FileOutputStream fos = openFileOutput("last_tournament.ser", MODE_PRIVATE);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {

            oos.writeObject(tr);
            Toast.makeText(this, getString(R.string.alert_tournament_saved), Toast.LENGTH_SHORT).show();
            finish();

        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.alert_save_error) + ": " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void updateScoresUI() {
        tvScoreX.setText(String.valueOf(scoreX));
        tvScoreO.setText(String.valueOf(scoreO));
        tvDraws.setText(String.valueOf(draws));
        updatePartieLabel();
    }

    private void updatePartieLabel() {
        int displayGame = Math.min(currentGame, totalGames);
        textPartie.setText(getString(R.string.text_partie).replace("1 / 5", displayGame + " / " + totalGames));
    }

    private char checkWinner() {
        int[][] lines = {
                {0,1,2}, {3,4,5}, {6,7,8},
                {0,3,6}, {1,4,7}, {2,5,8},
                {0,4,8}, {2,4,6}
        };

        for (int i = 0; i < lines.length; i++) {
            int[] l = lines[i];
            char a = board[l[0]];
            char b = board[l[1]];
            char c = board[l[2]];

            if (a != '\0' && a == b && b == c) {
                lastWinningLine = i;
                return a;
            }
        }
        return '\0';
    }

    private boolean isBoardFull() {
        for (char c : board) if (c == '\0') return false;
        return true;
    }

    // ← AJOUTÉ : Libère le son quand l'activité est détruite
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (victorySound != null) {
            victorySound.release();
            victorySound = null;
        }
    }
}