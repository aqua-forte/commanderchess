package ababko.commanderchess.model.movement;

import ababko.commanderchess.model.*;

import java.util.List;

/**
 * Выполняет ходы и управляет изменением состояния игры
 */

public class MoveExecutor {
    public static MoveResult executeMove(FieldFigure movingFigure, NodePos targetPos,
                                         MoveType moveType, FieldData fieldData) {
        MoveResult result = new MoveResult();
        result.setSuccess(false);

        FieldFigure targetFigure = fieldData.getFigureAtPos(targetPos);
        NodePos originalPos = new NodePos(movingFigure.getPosX(), movingFigure.getPosY());

        switch (moveType) {
            case MOVE -> {
                if (targetFigure == null) {
                    moveFigure(movingFigure, targetPos, fieldData);
                    result.setSuccess(true);
                }
            }

            case CAPTURE, CAPTURE_OVER_RIVER -> {
                if (targetFigure != null) {
                    if (targetFigure.getFigure().getFigureType() == FigureType.Headquarters) {
                        result.setHeadquartersDestroyed(true);
                    }

                    removeFigure(targetFigure, fieldData);
                    moveFigure(movingFigure, targetPos, fieldData);
                    result.setCapturedFigure(targetFigure);
                    result.setSuccess(true);
                }
            }

            case RANGED_CAPTURE, CAPTURE_AND_RETURN -> {
                if (targetFigure != null) {
                    if (targetFigure.getFigure().getFigureType() == FigureType.Headquarters) {
                        result.setHeadquartersDestroyed(true);
                    }

                    removeFigure(targetFigure, fieldData);
                    result.setCapturedFigure(targetFigure);
                    result.setSuccess(true);
                }
            }

            case SUICIDE_CAPTURE -> {
                if (targetFigure != null) {
                    if (targetFigure.getFigure().getFigureType() == FigureType.Headquarters) {
                        result.setHeadquartersDestroyed(true);
                    }

                    removeFigure(targetFigure, fieldData);
                    removeFigure(movingFigure, fieldData);
                    result.setCapturedFigure(targetFigure);
                    result.setMovingFigureDestroyed(true);
                    result.setSuccess(true);
                }
            }
        }

        return result;
    }

    private static void moveFigure(FieldFigure figure, NodePos newPos, FieldData fieldData) {
        FieldFigure newFigure = new FieldFigure(figure.getFigure(), newPos.getX(), newPos.getY());

        fieldData.getFiguresData().remove(figure);
        fieldData.getFiguresData().add(newFigure);
    }

    private static void removeFigure(FieldFigure figure, FieldData fieldData) {
        fieldData.getFiguresData().remove(figure);
    }

    public static boolean isValidMove(FieldFigure figure, NodePos targetPos,
                                      MoveType moveType, FieldData fieldData, Player currentPlayer) {
        List<MoveOption> availableMoves = FigureMovementRules.getAvailableMoves(figure, fieldData, currentPlayer);

        for (MoveOption move : availableMoves) {
            if (move.getTargetPos().getX() == targetPos.getX() &&
                    move.getTargetPos().getY() == targetPos.getY() &&
                    move.getMoveType() == moveType) {
                return true;
            }
        }

        return false;
    }
}