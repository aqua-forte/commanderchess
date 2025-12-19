package ababko.commanderchess.model;

/**
 * Управляет чередованием ходов между двумя игроками.
 */

public class TurnsManager {
    private Player _player1;
    private Player _player2;
    private Player currentTurnPlayer;
    private int turnNumber = 0;

    public TurnsManager(Player player1, Player player2) {
        _player1 = player1;
        _player2 = player2;
    }

    public TurnData nextTurn() {
        turnNumber++;
        if (currentTurnPlayer != null && currentTurnPlayer.getId() == _player1.getId()) {
            currentTurnPlayer = _player2;
        } else {
            currentTurnPlayer = _player1;
        }
        return new TurnData(currentTurnPlayer, turnNumber);
    }
}
