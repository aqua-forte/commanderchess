package ababko.commanderchess.model;

/**
 * Связывает фигуру с её позицией на игровом поле
 */

public class FieldFigure {
    private final Figure _figure;
    private final int _posX;
    private final int _posY;

    public FieldFigure(Figure figure, int posX, int posY) {
        _figure = figure;
        _posX = posX;
        _posY = posY;
    }

    public Figure getFigure() {
        return _figure;
    }

    public int getPosX() {
        return _posX;
    }

    public int getPosY() {
        return _posY;
    }
}
