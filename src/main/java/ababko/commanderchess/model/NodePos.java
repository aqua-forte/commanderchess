package ababko.commanderchess.model;

/**
 * Позиция узла на игровом поле
 */

public class NodePos {
    private final int _x;
    private final int _y;

    public NodePos(int x, int y) {
        _x = x;
        _y = y;
    }

    public int getX() {
        return _x;
    }

    public int getY() {
        return _y;
    }

    @Override
    public String toString() {
        return String.format("(%s, %s)", getX(), getY());
    }
}
