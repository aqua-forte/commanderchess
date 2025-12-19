package ababko.commanderchess.model;

/**
 * Управляет чередованием ходов между двумя игроками.
 */

public class TurnsManager {
    private Player player1;
    private Player player2;
    private Player currentTurnPlayer;
    private int turnNumber = 0;

    public TurnsManager(Player player1, Player player2) {
        this.player1 = player1;
        this.player2 = player2;
    }

    public TurnData nextTurn() {
        turnNumber++;
        if (currentTurnPlayer != null && currentTurnPlayer.getId() == player1.getId()) {
            currentTurnPlayer = player2;
        } else {
            currentTurnPlayer = player1;
        }
        return new TurnData(currentTurnPlayer, turnNumber);
    }
}
