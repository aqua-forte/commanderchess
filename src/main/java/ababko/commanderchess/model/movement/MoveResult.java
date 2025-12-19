package ababko.commanderchess.model.movement;

import ababko.commanderchess.model.FieldFigure;

/**
 * Результат выполнения хода
 */

public class MoveResult {
    private boolean _success;
    private FieldFigure _capturedFigure;
    private boolean _movingFigureDestroyed;
    private boolean _headquartersDestroyed;

    public boolean isSuccess() {
        return _success;
    }

    public void setSuccess(boolean success) {
        _success = success;
    }

    public FieldFigure getCapturedFigure() {
        return _capturedFigure;
    }

    public void setCapturedFigure(FieldFigure capturedFigure) {
        _capturedFigure = capturedFigure;
    }

    public boolean isMovingFigureDestroyed() {
        return _movingFigureDestroyed;
    }

    public void setMovingFigureDestroyed(boolean destroyed) {
        _movingFigureDestroyed = destroyed;
    }

    public boolean isHeadquartersDestroyed() {
        return _headquartersDestroyed;
    }

    public void setHeadquartersDestroyed(boolean destroyed) {
        _headquartersDestroyed = destroyed;
    }
}