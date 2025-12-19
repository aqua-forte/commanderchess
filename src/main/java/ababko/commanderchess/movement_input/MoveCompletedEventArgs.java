package ababko.commanderchess.movement_input;

import ababko.commanderchess.model.movement.MoveResult;

/**
 * Аргументы события завершения хода
 */

public class MoveCompletedEventArgs {
    private final MoveResult moveResult;

    public MoveCompletedEventArgs(MoveResult moveResult) {
        this.moveResult = moveResult;
    }

    public MoveResult getMoveResult() {
        return moveResult;
    }
}