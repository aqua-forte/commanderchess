package ababko.commanderchess.model;

/**
 * Позиция узла на игровом поле
 */

public class NodePos {
    private final int x;
    private final int y;

    public NodePos(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    @Override
    public String toString() {
        return String.format("(%s, %s)", getX(), getY());
    }
}
