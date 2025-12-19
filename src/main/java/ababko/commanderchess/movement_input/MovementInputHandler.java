package ababko.commanderchess.movement_input;

import ababko.commanderchess.model.*;
import ababko.commanderchess.model.availability.*;
import ababko.commanderchess.model.movement.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Управляет логикой выбора фигуры и выполнения хода.
 * События: выбор фигуры → показ доступных ходов → выбор цели → выполнение хода.
 * Использует паттерн Observer для уведомления Controller.
 */

public class MovementInputHandler {
    private Supplier<PartyGame> gameSupplier;
    private FieldFigure selectedFigure;
    private ArrayList<Consumer<FigureToMoveSelectedEventArgs>> figureToMoveSelectedEvent;
    private ArrayList<Runnable> selectionResetEvent;
    private ArrayList<Consumer<MoveCompletedEventArgs>> moveCompletedEvent;

    public MovementInputHandler(Supplier<PartyGame> gameSupplier) {
        this.gameSupplier = gameSupplier;
        figureToMoveSelectedEvent = new ArrayList<>();
        selectionResetEvent = new ArrayList<>();
        moveCompletedEvent = new ArrayList<>();
    }

    public void addFigureToMoveSelectedEventListener(Consumer<FigureToMoveSelectedEventArgs> c) {
        figureToMoveSelectedEvent.add(c);
    }

    private void fireFigureToMoveSelectedEvent(FigureToMoveSelectedEventArgs args) {
        for (Consumer<FigureToMoveSelectedEventArgs> c : figureToMoveSelectedEvent) {
            c.accept(args);
        }
    }

    public void addSelectionResetEventEventListener(Runnable r) {
        selectionResetEvent.add(r);
    }

    private void fireSelectionResetEvent() {
        for (Runnable r : selectionResetEvent) {
            r.run();
        }
    }

    public void addMoveCompletedEventListener(Consumer<MoveCompletedEventArgs> c) {
        moveCompletedEvent.add(c);
    }

    private void fireMoveCompletedEvent(MoveCompletedEventArgs args) {
        for (Consumer<MoveCompletedEventArgs> c : moveCompletedEvent) {
            c.accept(args);
        }
    }

    public void handleSelection(NodePos toSelect, Consumer<Boolean> c) {
        boolean canSelect = canSelect(toSelect);
        c.accept(canSelect);
        if (canSelect) {
            handleSelected(toSelect);
        } else {
            // Сбрасываем выделение если клик по недоступной клетке
            selectedFigure = null;
            fireFigureToMoveSelectedEvent(new FigureToMoveSelectedEventArgs(null, null));
            fireSelectionResetEvent();
        }
    }

    private boolean canSelect(NodePos toSelect) {
        if (getGame() == null)
            return false;

        Player playerAtPos = getGame().getFieldData().playerAtPos(toSelect);

        if (selectedFigure != null) {
            return true; // Любая позиция может быть целью хода (проверка будет в handleTargetNode)
        }

        // Выбирать можно только свои элементы во время своего хода
        return playerAtPos != null &&
                playerAtPos.getId().equals(getGame().getCurrentTurn().getPlayer().getId());
    }

    private void handleSelected(NodePos selectedPos) {
        if (getGame() == null)
            return;

        // Если до этого уже была выбрана фигура, значит, сейчас выбирается целевая точка
        if (selectedFigure != null) {
            handleTargetNode(selectedPos);
            return;
        }

        selectedFigure = getGame().getFieldData().getFigureAtPos(selectedPos);
        if (selectedFigure == null)
            return;

        handleFigureToMove();
    }

    private void handleFigureToMove() {
        System.out.println(selectedFigure.getFigure().getFigureType() + " was selected. current turn: "
                + getGame().getCurrentTurn().toString());

        NodePos[] availableToMove = createAvailable(selectedFigure);
        FigureToMoveSelectedEventArgs args = new FigureToMoveSelectedEventArgs(selectedFigure, availableToMove);
        fireFigureToMoveSelectedEvent(args);
    }

    private void handleTargetNode(NodePos targetPos) {
        System.out.println("target node: " + targetPos.toString());

        // Если клик на ту же фигуру - снимаем выделение
        if (targetPos.getX() == selectedFigure.getPosX() &&
                targetPos.getY() == selectedFigure.getPosY()) {
            selectedFigure = null;
            fireSelectionResetEvent();
            return;
        }

        List<MoveOption> availableMoves = FigureMovementRules.getAvailableMoves(
                selectedFigure, getGame().getFieldData(), getGame().getCurrentTurn().getPlayer());

        MoveOption selectedMove = null;
        for (MoveOption move : availableMoves) {
            if (move.getTargetPos().getX() == targetPos.getX() &&
                    move.getTargetPos().getY() == targetPos.getY()) {
                selectedMove = move;
                break;
            }
        }

        if (selectedMove != null) {
            MoveResult result = MoveExecutor.executeMove(
                    selectedFigure, targetPos, selectedMove.getMoveType(), getGame().getFieldData());

            if (result.isSuccess()) {
                MoveCompletedEventArgs args = new MoveCompletedEventArgs(result);
                fireMoveCompletedEvent(args);

                System.out.println("Move completed successfully");
            } else {
                System.out.println("Move failed");
            }
        } else {
            System.out.println("Invalid move target");
        }

        selectedFigure = null;
        fireSelectionResetEvent();
    }

    private NodePos[] createAvailable(FieldFigure figure) {
        AvailabilityDataBuilder adb = new AvailabilityDataBuilder();
        AvailabilityData data = adb.getAvailabilities(figure, getGame().getFieldData(),
                getGame().getCurrentTurn().getPlayer());

        ArrayList<NodePos> free = new ArrayList<>();
        data.forEach(pair -> {
            AvailabilityState state = pair.getValue();
            if (state == AvailabilityState.FREE || state == AvailabilityState.DESTROY) {
                free.add(pair.getKey());
            }
        });
        return free.toArray(NodePos[]::new);
    }

    private PartyGame getGame() {
        return gameSupplier.get();
    }
}