package ababko.commanderchess.model.movement;

/**
 * Типы ходов в Commander Chess
 */

public enum MoveType {
    MOVE,
    CAPTURE,
    RANGED_CAPTURE,
    CAPTURE_AND_RETURN,
    CAPTURE_OVER_RIVER,
    SUICIDE_CAPTURE
}