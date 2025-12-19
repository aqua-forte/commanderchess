package ababko.commanderchess.model;

/**
 * Информация о фигуре
 */

public class Figure {
    private final Player _player;
    private final FigureType _figureType;

    public Figure(Player player, FigureType type) {
        _player = player;
        _figureType = type;
    }

    public Player getPlayer() {
        return _player;
    }

    public FigureType getFigureType() {
        return _figureType;
    }


}
