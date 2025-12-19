package ababko.commanderchess.model;

/**
 * Аргументы события выбора узла на поле мышью.
 * Содержит координаты x, y выбранного узла.
 * Используется для передачи данных от MouseHandler к Controller.
 */

public class FieldNodeSelectedEventArgs {
    private int _posX;
    private int _posY;

    public FieldNodeSelectedEventArgs(int posX, int posY) {
        _posX = posX;
        _posY = posY;
    }

    public int getPosX() {
        return _posX;
    }

    public int getPosY() {
        return _posY;
    }
}
