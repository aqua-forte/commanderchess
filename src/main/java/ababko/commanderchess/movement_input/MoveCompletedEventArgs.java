package ababko.commanderchess.movement_input;

import ababko.commanderchess.model.movement.MoveResult;

/**
 * Аргументы события завершения хода
 */

public class MoveCompletedEventArgs {
    private final MoveResult _moveResult;

    public MoveCompletedEventArgs(MoveResult moveResult) {
        _moveResult = moveResult;
    }

    public MoveResult getMoveResult() {
        return _moveResult;
    }
}