package ababko.commanderchess.model.availability;

import ababko.commanderchess.model.*;
import ababko.commanderchess.model.movement.*;

import java.util.List;

/**
 * Преобразует список MoveOption в AvailabilityData для UI.
 * Связывает модель (FigureMovementRules) с представлением (Drawer).
 * Преобразует MoveType в AvailabilityState для визуализации.
 */

public class AvailabilityDataBuilder {
    public AvailabilityData getAvailabilities(FieldFigure fieldFigure, FieldData fieldData, Player currentPlayer) {
        AvailabilityData res = new AvailabilityData();

        List<MoveOption> moves = FigureMovementRules.getAvailableMoves(fieldFigure, fieldData, currentPlayer);

        for (MoveOption move : moves) {
            NodePos pos = move.getTargetPos();
            AvailabilityState state;

            switch (move.getMoveType()) {
                case MOVE -> state = AvailabilityState.FREE;
                case CAPTURE, RANGED_CAPTURE, CAPTURE_AND_RETURN, CAPTURE_OVER_RIVER, SUICIDE_CAPTURE ->
                        state = AvailabilityState.DESTROY;
                default -> state = AvailabilityState.UNKNOWN;
            }

            res.set(pos.getX(), pos.getY(), state);
        }

        res.set(fieldFigure.getPosX(), fieldFigure.getPosY(), AvailabilityState.SELF);

        return res;
    }
}