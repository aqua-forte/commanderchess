package ababko.commanderchess.model.movement;

import ababko.commanderchess.model.FieldFigure;

/**
 * Результат выполнения хода
 */

public class MoveResult {
    private boolean success;
    private FieldFigure capturedFigure;
    private boolean movingFigureDestroyed;
    private boolean headquartersDestroyed;

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public FieldFigure getCapturedFigure() {
        return capturedFigure;
    }

    public void setCapturedFigure(FieldFigure capturedFigure) {
        this.capturedFigure = capturedFigure;
    }

    public boolean isMovingFigureDestroyed() {
        return movingFigureDestroyed;
    }

    public void setMovingFigureDestroyed(boolean destroyed) {
        this.movingFigureDestroyed = destroyed;
    }

    public boolean isHeadquartersDestroyed() {
        return headquartersDestroyed;
    }

    public void setHeadquartersDestroyed(boolean destroyed) {
        this.headquartersDestroyed = destroyed;
    }
}