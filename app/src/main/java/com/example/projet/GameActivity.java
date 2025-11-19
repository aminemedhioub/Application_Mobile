package com.example.projet;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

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

        for (int i = 0; i < 9; i++) {
            final int idx = i;
            buttons[i].setOnClickListener(v -> onCellClicked(idx));
        }

        buttonResetCurrent.setOnClickListener(v -> resetBoard());
        buttonAbort.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.alert_abort_title))
                    .setMessage(getString(R.string.alert_abort_message))
                    .setPositiveButton(getString(R.string.alert_yes), (dialog, which) -> finish())
                    .setNegativeButton(getString(R.string.alert_no), null)
                    .show();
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
    }

    private void onCellClicked(int idx) {
        if (board[idx] != '\0') return;

        board[idx] = currentTurn;
        buttons[idx].setText(String.valueOf(currentTurn));
        buttons[idx].setEnabled(false);

        char winner = checkWinner();
        if (winner != '\0') {
            if (winner == 'X') scoreX++;
            else scoreO++;
            showEndOfPartieDialog(winner + " " + getString(R.string.alert_gagne));
        } else if (isBoardFull()) {
            draws++;
            showEndOfPartieDialog(getString(R.string.score_draws_label));
        } else {
            currentTurn = (currentTurn == 'X') ? 'O' : 'X';
        }
        updateScoresUI();
    }

    private void showEndOfPartieDialog(String message) {
        for (Button b : buttons) b.setEnabled(false);

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.title_game))
                .setMessage(message)
                .setPositiveButton(getString(R.string.alert_ok), (dialog, which) -> {
                    currentGame++;
                    if (currentGame > totalGames) showTournamentResult();
                    else startNewGame();
                })
                .setCancelable(false)
                .show();
    }

    private void showTournamentResult() {
        String winner;
        if (scoreX > scoreO) winner = "X";
        else if (scoreO > scoreX) winner = "O";
        else winner = getString(R.string.score_draws_label);

        String msg = getString(R.string.score_x_label) + " " + scoreX + "\n"
                + getString(R.string.score_o_label) + " " + scoreO + "\n"
                + getString(R.string.score_draws_label) + " " + draws + "\n\n"
                + winner +getString(R.string.alert_gagne);

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.title_game))
                .setMessage(msg)
                .setPositiveButton(getString(R.string.alert_tournament_saved), (d, w) -> saveTournamentAndReturn())
                .setNegativeButton(getString(R.string.alert_no), (d, w) -> finish())
                .setCancelable(false)
                .show();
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
        for (int[] l : lines) {
            char a = board[l[0]];
            char b = board[l[1]];
            char c = board[l[2]];
            if (a != '\0' && a == b && b == c) return a;
        }
        return '\0';
    }

    private boolean isBoardFull() {
        for (char c : board) if (c == '\0') return false;
        return true;
    }
}
