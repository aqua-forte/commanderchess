package ababko.commanderchess.model;

import javafx.scene.paint.Color;

import java.util.UUID;

/**
 * Представляет игрока в партии
 */

public class Player {
    private final UUID _id;
    private final String _name;
    private final Color _color;

    public Player(String name, Color color) {
        _id = UUID.randomUUID();
        _name = name;
        _color = color;
    }

    public UUID getId() {
        return _id;
    }

    public String getName() {
        return _name;
    }

    public Color getColor() {
        return _color;
    }
}
