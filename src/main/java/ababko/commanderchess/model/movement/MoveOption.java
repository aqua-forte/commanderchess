package ababko.commanderchess.model.movement;

import ababko.commanderchess.model.NodePos;

/**
 * Представляет вариант хода фигуры с типом действия
 */

public class MoveOption {
    private final NodePos _targetPos;
    private final MoveType _moveType;

    public MoveOption(NodePos targetPos, MoveType moveType) {
        _targetPos = targetPos;
        _moveType = moveType;
    }

    public NodePos getTargetPos() {
        return _targetPos;
    }

    public MoveType getMoveType() {
        return _moveType;
    }
}