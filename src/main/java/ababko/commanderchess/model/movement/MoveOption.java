package ababko.commanderchess.model.movement;

import ababko.commanderchess.model.NodePos;

/**
 * Представляет вариант хода фигуры с типом действия
 */

public class MoveOption {
    private final NodePos targetPos;
    private final MoveType moveType;

    public MoveOption(NodePos targetPos, MoveType moveType) {
        this.targetPos = targetPos;
        this.moveType = moveType;
    }

    public NodePos getTargetPos() {
        return targetPos;
    }

    public MoveType getMoveType() {
        return moveType;
    }
}