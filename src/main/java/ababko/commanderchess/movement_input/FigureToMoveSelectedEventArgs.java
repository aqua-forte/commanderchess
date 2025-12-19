package ababko.commanderchess.movement_input;

import ababko.commanderchess.model.FieldFigure;
import ababko.commanderchess.model.NodePos;

/**
 * Содержит выбранную фигуру и список доступных для хода позиций.
 * Используется для передачи данных от MovementInputHandler к Controller.
 */

public class FigureToMoveSelectedEventArgs {
    private FieldFigure fieldFigure;
    private NodePos[] availableToMove;

    public FigureToMoveSelectedEventArgs(FieldFigure fieldFigure, NodePos[] availableToMove) {
        this.fieldFigure = fieldFigure;
        this.availableToMove = availableToMove;
    }

    public FieldFigure getFieldFigure() {
        return fieldFigure;
    }

    public NodePos[] getAvailableToMove() {
        return availableToMove;
    }
}
