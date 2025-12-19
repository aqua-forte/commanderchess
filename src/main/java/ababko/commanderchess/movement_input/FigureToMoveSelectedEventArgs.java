package ababko.commanderchess.movement_input;

import ababko.commanderchess.model.FieldFigure;
import ababko.commanderchess.model.NodePos;

/**
 * Содержит выбранную фигуру и список доступных для хода позиций.
 * Используется для передачи данных от MovementInputHandler к Controller.
 */

public class FigureToMoveSelectedEventArgs {
    private FieldFigure _fieldFigure;
    private NodePos[] _availableToMove;

    public FigureToMoveSelectedEventArgs(FieldFigure fieldFigure, NodePos[] availableToMove) {
        _fieldFigure = fieldFigure;
        _availableToMove = availableToMove;
    }

    public FieldFigure getFieldFigure() {
        return _fieldFigure;
    }

    public NodePos[] getAvailableToMove() {
        return _availableToMove;
    }
}
