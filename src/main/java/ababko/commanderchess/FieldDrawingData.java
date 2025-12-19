package ababko.commanderchess;

import ababko.commanderchess.model.FieldData;
import javafx.scene.canvas.Canvas;

/**
 * Хранит размеры и параметры отрисовки поля.
 */

public class FieldDrawingData {
    private static final double PADDING = 40;

    public static final double PADDING_X = PADDING;
    public static final double PADDING_Y = PADDING;

    private double _cellSize;

    private final double _canvasWidth;
    private final double _canvasHeight;

    public FieldDrawingData(Canvas canvas) {
        _canvasWidth = canvas.getWidth();
        _canvasHeight = canvas.getHeight();
        defineCellSize(canvas);
    }

    private void defineCellSize(Canvas canvas) {
        double minCanvasSize;
        double minSideCells;
        double minPadding;

        if (canvas.getWidth() < canvas.getHeight()) {
            minCanvasSize = canvas.getWidth();
            minSideCells = FieldData.FIELD_CELLS_X;
            minPadding = FieldDrawingData.PADDING_X;
        } else {
            minCanvasSize = canvas.getHeight();
            minSideCells = FieldData.FIELD_CELLS_Y;
            minPadding = FieldDrawingData.PADDING_Y;
        }
        _cellSize = (minCanvasSize - minPadding * 2) / minSideCells;
    }

    public double getCellSize() {
        return _cellSize;
    }

    public double getCanvasWidth() {
        return _canvasWidth;
    }

    public double getCanvasHeight() {
        return _canvasHeight;
    }
}
