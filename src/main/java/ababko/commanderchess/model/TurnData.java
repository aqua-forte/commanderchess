package ababko.commanderchess.model;

/**
 * Содержит информацию о текущем ходе
 */

public class TurnData {
    private final Player _player;
    private final int _turnNumber;

    public TurnData(Player player, int turnNumber) {
        _player = player;
        _turnNumber = turnNumber;
    }

    public Player getPlayer() {
        return _player;
    }

    public int getTurnNumber() {
        return _turnNumber;
    }

    @Override
    public String toString() {
        return "TurnData{" +
                "_player=" + _player +
                ", _turnNumber=" + _turnNumber +
                '}';
    }
}
