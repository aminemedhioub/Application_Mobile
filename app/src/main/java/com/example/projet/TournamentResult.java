package com.example.projet;

import java.io.Serializable;

public class TournamentResult implements Serializable {
    private static final long serialVersionUID = 1L;

    public int scoreX;
    public int scoreO;
    public int draws;
    public int totalGames;
    public String winner; // "X", "O", or "Egalité"

    public TournamentResult(int scoreX, int scoreO, int draws, int totalGames, String winner) {
        this.scoreX = scoreX;
        this.scoreO = scoreO;
        this.draws = draws;
        this.totalGames = totalGames;
        this.winner = winner;
    }
}