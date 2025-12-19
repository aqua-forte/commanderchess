package ababko.commanderchess.model;

/**
 * Представляет игровую партию
 */

public class PartyGame {
    private final Player _player1;
    private final Player _player2;

    private FieldData _fieldData;

    private TurnsManager _turnsManager;
    private TurnData currentTurn;

    private Player winner;

    public PartyGame(Player p1, Player p2) {
        _player1 = p1;
        _player2 = p2;
    }

    public Player getPlayer1() {
        return _player1;
    }

    public Player getPlayer2() {
        return _player2;
    }

    public FieldData getFieldData() {
        return _fieldData;
    }

    public TurnData getCurrentTurn() {
        return currentTurn;
    }

    public Player getWinner() {
        return winner;
    }

    public boolean isGameOver() {
        return winner != null;
    }

    public void startGame() {
        _fieldData = new InitialFieldBuilder().getInitialFieldData(_player1, _player2);
        _turnsManager = new TurnsManager(_player1, _player2);
        winner = null;
    }

    public TurnData nextTurn() {
        currentTurn = _turnsManager.nextTurn();

        checkVictoryConditions();

        return currentTurn;
    }

    private void checkVictoryConditions() {
        winner = VictoryChecker.checkVictory(_fieldData, _player1, _player2);
    }

    public void endGame(String reason) {
        // Метод для досрочного завершения игры
        System.out.println("Game ended: " + reason);
    }
}