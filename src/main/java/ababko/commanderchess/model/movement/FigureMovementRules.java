package ababko.commanderchess.model.movement;

import ababko.commanderchess.model.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Правила движения для каждого типа фигур
 */

public class FigureMovementRules {

    public static List<MoveOption> getAvailableMoves(FieldFigure figure, FieldData fieldData, Player currentPlayer) {
        List<MoveOption> moves = new ArrayList<>();
        FigureType type = figure.getFigure().getFigureType();

        switch (type) {
            case Commander -> addCommanderMoves(figure, fieldData, currentPlayer, moves);
            case Infantry -> addInfantryMoves(figure, fieldData, currentPlayer, moves);
            case Tank -> addTankMoves(figure, fieldData, currentPlayer, moves);
            case Militia -> addMilitiaMoves(figure, fieldData, currentPlayer, moves);
            case Engineer -> addEngineerMoves(figure, fieldData, currentPlayer, moves);
            case Artillery -> addArtilleryMoves(figure, fieldData, currentPlayer, moves);
            case AntiAircraftGun -> addAntiAircraftMoves(figure, fieldData, currentPlayer, moves);
            case Missile -> addMissileMoves(figure, fieldData, currentPlayer, moves);
            case AirForce -> addAirForceMoves(figure, fieldData, currentPlayer, moves);
            case Navy -> addNavyMoves(figure, fieldData, currentPlayer, moves);
            case Headquarters -> {}
        }

        return moves;
    }

    // Командир - ходит как ладья, ест только 4 ближайшие клетки
    private static void addCommanderMoves(FieldFigure figure, FieldData fieldData, Player currentPlayer, List<MoveOption> moves) {
        int x = figure.getPosX();
        int y = figure.getPosY();

        int[][] attackDirs = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        for (int[] dir : attackDirs) {
            int nx = x + dir[0];
            int ny = y + dir[1];
            if (isValidPos(nx, ny)) {
                FieldFigure target = fieldData.getFigureAtPos(new NodePos(nx, ny));
                if (target != null && !target.getFigure().getPlayer().getId().equals(currentPlayer.getId())) {
                    if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                        moves.add(new MoveOption(new NodePos(nx, ny), MoveType.CAPTURE));
                    }
                }
            }
        }

        int[][] moveDirs = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        for (int[] dir : moveDirs) {
            for (int dist = 1; dist < Math.max(FieldData.FIELD_NODES_X, FieldData.FIELD_NODES_Y); dist++) {
                int nx = x + dir[0] * dist;
                int ny = y + dir[1] * dist;

                if (!isValidPos(nx, ny)) break;

                FieldFigure target = fieldData.getFigureAtPos(new NodePos(nx, ny));
                if (target != null) break;

                if (isBlockedByEnemyCommander(figure, nx, ny, fieldData, currentPlayer)) break;

                FieldCellType cellType = FieldData.getCellType(nx, ny);
                if (cellType == FieldCellType.Water && ny != 5) break; // Море нельзя

                moves.add(new MoveOption(new NodePos(nx, ny), MoveType.MOVE));
            }
        }
    }

    // Пехотинец - ходит на 1 клетку по горизонтали/вертикали
    private static void addInfantryMoves(FieldFigure figure, FieldData fieldData, Player currentPlayer, List<MoveOption> moves) {
        int x = figure.getPosX();
        int y = figure.getPosY();

        int[][] dirs = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        for (int[] dir : dirs) {
            int nx = x + dir[0];
            int ny = y + dir[1];

            if (!isValidPos(nx, ny)) continue;

            FieldFigure target = fieldData.getFigureAtPos(new NodePos(nx, ny));

            boolean targetIsWater = FieldData.isNodeOnWater(nx, ny);

            // Если целевой узел в воде
            if (targetIsWater) {
                if (target != null && !target.getFigure().getPlayer().getId().equals(currentPlayer.getId())) {
                    if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                        moves.add(new MoveOption(new NodePos(nx, ny), MoveType.RANGED_CAPTURE));
                    }
                }
                continue;
            }

            // Если узел на суше или на берегу
            if (target == null) {
                moves.add(new MoveOption(new NodePos(nx, ny), MoveType.MOVE));
            } else if (!target.getFigure().getPlayer().getId().equals(currentPlayer.getId())) {
                if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                    moves.add(new MoveOption(new NodePos(nx, ny), MoveType.CAPTURE));
                }
            }
        }
    }

    // Танк - ходит на 2 клетки по горизонтали/вертикали
    private static void addTankMoves(FieldFigure figure, FieldData fieldData, Player currentPlayer, List<MoveOption> moves) {
        int x = figure.getPosX();
        int y = figure.getPosY();

        int[][] dirs = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        for (int[] dir : dirs) {
            for (int dist = 1; dist <= 2; dist++) {
                int nx = x + dir[0] * dist;
                int ny = y + dir[1] * dist;

                if (!isValidPos(nx, ny)) break;

                FieldFigure target = fieldData.getFigureAtPos(new NodePos(nx, ny));
                FieldCellType cellType = FieldData.getCellType(nx, ny);

                // Может стрелять по морю (1-2 клетки)
                if (cellType == FieldCellType.Water && ny != 5) {
                    if (target != null && !target.getFigure().getPlayer().getId().equals(currentPlayer.getId())) {
                        if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                            moves.add(new MoveOption(new NodePos(nx, ny), MoveType.RANGED_CAPTURE));
                        }
                    }
                    break;
                }

                if (target != null) {
                    if (!target.getFigure().getPlayer().getId().equals(currentPlayer.getId())) {
                        if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                            moves.add(new MoveOption(new NodePos(nx, ny), MoveType.CAPTURE));
                        }
                    }
                    break;
                }

                moves.add(new MoveOption(new NodePos(nx, ny), MoveType.MOVE));
            }
        }
    }

    // Ополченец - ходит на любую соседнюю клетку (как король)
    private static void addMilitiaMoves(FieldFigure figure, FieldData fieldData, Player currentPlayer, List<MoveOption> moves) {
        int x = figure.getPosX();
        int y = figure.getPosY();

        int[][] dirs = {{-1, -1}, {0, -1}, {1, -1}, {-1, 0}, {1, 0}, {-1, 1}, {0, 1}, {1, 1}};
        for (int[] dir : dirs) {
            int nx = x + dir[0];
            int ny = y + dir[1];

            if (!isValidPos(nx, ny)) continue;

            FieldFigure target = fieldData.getFigureAtPos(new NodePos(nx, ny));

            if (target == null) {
                moves.add(new MoveOption(new NodePos(nx, ny), MoveType.MOVE));
            } else if (!target.getFigure().getPlayer().getId().equals(currentPlayer.getId())) {
                if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                    moves.add(new MoveOption(new NodePos(nx, ny), MoveType.CAPTURE));
                }
            }
        }
    }

    // Инженер - ходит на 1 клетку по горизонтали/вертикали
    private static void addEngineerMoves(FieldFigure figure, FieldData fieldData, Player currentPlayer, List<MoveOption> moves) {
        int x = figure.getPosX();
        int y = figure.getPosY();

        int[][] dirs = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        for (int[] dir : dirs) {
            int nx = x + dir[0];
            int ny = y + dir[1];

            if (!isValidPos(nx, ny)) continue;

            FieldFigure target = fieldData.getFigureAtPos(new NodePos(nx, ny));

            if (target == null) {
                moves.add(new MoveOption(new NodePos(nx, ny), MoveType.MOVE));
            } else if (!target.getFigure().getPlayer().getId().equals(currentPlayer.getId())) {
                if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                    moves.add(new MoveOption(new NodePos(nx, ny), MoveType.CAPTURE));
                }
            }
        }
    }

    // Артиллерия - ходит на 3 клетки, может стрелять через фигуры
    private static void addArtilleryMoves(FieldFigure figure, FieldData fieldData, Player currentPlayer, List<MoveOption> moves) {
        int x = figure.getPosX();
        int y = figure.getPosY();

        int[][] dirs = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}, {-1, -1}, {1, -1}, {-1, 1}, {1, 1}};
        for (int[] dir : dirs) {
            boolean hasShot = false;
            for (int dist = 1; dist <= 3; dist++) {
                int nx = x + dir[0] * dist;
                int ny = y + dir[1] * dist;

                if (!isValidPos(nx, ny)) break;

                FieldFigure target = fieldData.getFigureAtPos(new NodePos(nx, ny));
                FieldCellType cellType = FieldData.getCellType(nx, ny);

                // Может стрелять по морю
                if (cellType == FieldCellType.Water && ny != 5) {
                    if (target != null && !target.getFigure().getPlayer().getId().equals(currentPlayer.getId())) {
                        if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                            moves.add(new MoveOption(new NodePos(nx, ny), MoveType.RANGED_CAPTURE));
                            hasShot = true;
                        }
                    }
                    continue;
                }

                // Может стрелять через фигуры
                if (target != null && !target.getFigure().getPlayer().getId().equals(currentPlayer.getId()) && !hasShot) {
                    if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                        moves.add(new MoveOption(new NodePos(nx, ny), MoveType.RANGED_CAPTURE));
                        hasShot = true;
                    }
                }

                // НЕ может пройти через фигуры
                if (target != null) {
                    if (!target.getFigure().getPlayer().getId().equals(currentPlayer.getId()) && !hasShot) {
                        if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                            moves.add(new MoveOption(new NodePos(nx, ny), MoveType.CAPTURE));
                        }
                    }
                    break;
                }

                if (cellType == FieldCellType.Water && !isShallowWater(nx, ny) && !hasEngineerNearby(nx, ny, fieldData, currentPlayer)) {
                    break;
                }

                moves.add(new MoveOption(new NodePos(nx, ny), MoveType.MOVE));
            }
        }
    }

    // ПВО - ходит на 4 клетки по горизонтали/вертикали
    private static void addAntiAircraftMoves(FieldFigure figure, FieldData fieldData, Player currentPlayer, List<MoveOption> moves) {
        int x = figure.getPosX();
        int y = figure.getPosY();

        int[][] dirs = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        for (int[] dir : dirs) {
            for (int dist = 1; dist <= 4; dist++) {
                int nx = x + dir[0] * dist;
                int ny = y + dir[1] * dist;

                if (!isValidPos(nx, ny)) break;

                FieldFigure target = fieldData.getFigureAtPos(new NodePos(nx, ny));
                FieldCellType cellType = FieldData.getCellType(nx, ny);

                // Не может пересекать реку без мелководья
                if (cellType == FieldCellType.Water && !isShallowWater(nx, ny)) {
                    if (target != null && !target.getFigure().getPlayer().getId().equals(currentPlayer.getId())) {
                        if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                            moves.add(new MoveOption(new NodePos(nx, ny), MoveType.CAPTURE_OVER_RIVER));
                        }
                    }
                    break;
                }

                if (target != null) {
                    if (!target.getFigure().getPlayer().getId().equals(currentPlayer.getId())) {
                        if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                            moves.add(new MoveOption(new NodePos(nx, ny), MoveType.CAPTURE));
                        }
                    }
                    break;
                }

                moves.add(new MoveOption(new NodePos(nx, ny), MoveType.MOVE));
            }
        }
    }

    // Ракетная установка - ходит на 2 клетки + 1 вокруг
    private static void addMissileMoves(FieldFigure figure, FieldData fieldData, Player currentPlayer, List<MoveOption> moves) {
        int x = figure.getPosX();
        int y = figure.getPosY();

        int[][] nearDirs = {{-1, -1}, {0, -1}, {1, -1}, {-1, 0}, {1, 0}, {-1, 1}, {0, 1}, {1, 1}};
        for (int[] dir : nearDirs) {
            int nx = x + dir[0];
            int ny = y + dir[1];

            if (!isValidPos(nx, ny)) continue;

            FieldFigure target = fieldData.getFigureAtPos(new NodePos(nx, ny));
            FieldCellType cellType = FieldData.getCellType(nx, ny);

            if (cellType == FieldCellType.Water && !isShallowWater(nx, ny)) {
                if (target != null && !target.getFigure().getPlayer().getId().equals(currentPlayer.getId())) {
                    if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                        moves.add(new MoveOption(new NodePos(nx, ny), MoveType.CAPTURE_OVER_RIVER));
                    }
                }
                continue;
            }

            if (target == null) {
                moves.add(new MoveOption(new NodePos(nx, ny), MoveType.MOVE));
            } else if (!target.getFigure().getPlayer().getId().equals(currentPlayer.getId())) {
                if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                    moves.add(new MoveOption(new NodePos(nx, ny), MoveType.CAPTURE));
                }
            }
        }

        int[][] farDirs = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        for (int[] dir : farDirs) {
            boolean hasShot = false;
            for (int dist = 1; dist <= 2; dist++) {
                int nx = x + dir[0] * dist;
                int ny = y + dir[1] * dist;

                if (!isValidPos(nx, ny)) break;

                FieldFigure target = fieldData.getFigureAtPos(new NodePos(nx, ny));
                FieldCellType cellType = FieldData.getCellType(nx, ny);

                // Может стрелять через фигуры
                if (target != null && !target.getFigure().getPlayer().getId().equals(currentPlayer.getId()) && !hasShot) {
                    if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                        moves.add(new MoveOption(new NodePos(nx, ny), MoveType.RANGED_CAPTURE));
                        hasShot = true;
                    }
                }

                if (cellType == FieldCellType.Water && !isShallowWater(nx, ny)) {
                    if (target != null && !target.getFigure().getPlayer().getId().equals(currentPlayer.getId())) {
                        if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                            moves.add(new MoveOption(new NodePos(nx, ny), MoveType.CAPTURE_OVER_RIVER));
                        }
                    }
                    break;
                }

                if (target != null) {
                    if (!target.getFigure().getPlayer().getId().equals(currentPlayer.getId()) && !hasShot) {
                        if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                            moves.add(new MoveOption(new NodePos(nx, ny), MoveType.CAPTURE));
                        }
                    }
                    break;
                }

                moves.add(new MoveOption(new NodePos(nx, ny), MoveType.MOVE));
            }
        }
    }

    // Авиация - ходит на 4 клетки в любую сторону, может возвращаться
    private static void addAirForceMoves(FieldFigure figure, FieldData fieldData, Player currentPlayer, List<MoveOption> moves) {
        int x = figure.getPosX();
        int y = figure.getPosY();

        int[][] dirs = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}, {-1, -1}, {1, -1}, {-1, 1}, {1, 1}};
        for (int[] dir : dirs) {
            for (int dist = 1; dist <= 4; dist++) {
                int nx = x + dir[0] * dist;
                int ny = y + dir[1] * dist;

                if (!isValidPos(nx, ny)) break;

                FieldFigure target = fieldData.getFigureAtPos(new NodePos(nx, ny));
                FieldCellType cellType = FieldData.getCellType(nx, ny);

                // Не может находиться в воде
                if (cellType == FieldCellType.Water) continue;

                // Проверка зоны ПВО
                if (isInAntiAirZone(nx, ny, fieldData, currentPlayer)) {
                    if (target != null && !target.getFigure().getPlayer().getId().equals(currentPlayer.getId())) {
                        if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                            // Может атаковать, но погибнет
                            moves.add(new MoveOption(new NodePos(nx, ny), MoveType.SUICIDE_CAPTURE));
                        }
                    }
                    continue;
                }

                if (target != null) {
                    if (!target.getFigure().getPlayer().getId().equals(currentPlayer.getId())) {
                        if (!canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                            continue;
                        }
                        if (target.getFigure().getFigureType() == FigureType.AirForce) {
                            moves.add(new MoveOption(new NodePos(nx, ny), MoveType.CAPTURE));
                        } else {
                            moves.add(new MoveOption(new NodePos(nx, ny), MoveType.CAPTURE_AND_RETURN));
                        }
                    }
                    continue; // Может пересекать фигуры
                }

                moves.add(new MoveOption(new NodePos(nx, ny), MoveType.MOVE));
            }
        }
    }

    // Корабль - ходит на 4 клетки, только по воде
    private static void addNavyMoves(FieldFigure figure, FieldData fieldData, Player currentPlayer, List<MoveOption> moves) {
        int x = figure.getPosX();
        int y = figure.getPosY();

        int[][] dirs = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}, {-1, -1}, {1, -1}, {-1, 1}, {1, 1}};
        for (int[] dir : dirs) {
            for (int dist = 1; dist <= 4; dist++) {
                int nx = x + dir[0] * dist;
                int ny = y + dir[1] * dist;

                if (!isValidPos(nx, ny)) break;

                FieldCellType cellType = FieldData.getCellType(nx, ny);

                if (cellType != FieldCellType.Water || isShallowWater(nx, ny)) break;

                FieldFigure target = fieldData.getFigureAtPos(new NodePos(nx, ny));

                if (target != null) {
                    if (!target.getFigure().getPlayer().getId().equals(currentPlayer.getId())) {
                        if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                            moves.add(new MoveOption(new NodePos(nx, ny), MoveType.CAPTURE));
                        }
                    }
                    break;
                }

                moves.add(new MoveOption(new NodePos(nx, ny), MoveType.MOVE));
            }
        }

        // Стрельба на 3 клетки по суше
        for (int[] dir : dirs) {
            boolean hasShot = false;
            for (int dist = 1; dist <= 3; dist++) {
                int nx = x + dir[0] * dist;
                int ny = y + dir[1] * dist;

                if (!isValidPos(nx, ny)) break;

                FieldCellType cellType = FieldData.getCellType(nx, ny);
                if (cellType == FieldCellType.Water) continue;

                FieldFigure target = fieldData.getFigureAtPos(new NodePos(nx, ny));
                if (target != null && !target.getFigure().getPlayer().getId().equals(currentPlayer.getId()) && !hasShot) {
                    if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                        moves.add(new MoveOption(new NodePos(nx, ny), MoveType.RANGED_CAPTURE));
                        hasShot = true;
                    }
                }
            }
        }

        // Стрельба на 4 клетки по воде
        for (int[] dir : dirs) {
            boolean hasShot = false;
            for (int dist = 1; dist <= 4; dist++) {
                int nx = x + dir[0] * dist;
                int ny = y + dir[1] * dist;

                if (!isValidPos(nx, ny)) break;

                FieldCellType cellType = FieldData.getCellType(nx, ny);
                if (cellType != FieldCellType.Water) continue;

                FieldFigure target = fieldData.getFigureAtPos(new NodePos(nx, ny));
                if (target != null && !target.getFigure().getPlayer().getId().equals(currentPlayer.getId()) && !hasShot) {
                    if (canAttackTarget(figure.getFigure().getFigureType(), target, fieldData)) {
                        moves.add(new MoveOption(new NodePos(nx, ny), MoveType.RANGED_CAPTURE));
                        hasShot = true;
                    }
                }
            }
        }
    }

    private static boolean isValidPos(int x, int y) {
        return x >= 0 && x < FieldData.FIELD_NODES_X && y >= 0 && y < FieldData.FIELD_NODES_Y;
    }

    private static boolean isShallowWater(int x, int y) {
        FieldCellType type = FieldData.getCellType(x, y);
        return type == FieldCellType.ShallowWaterLeft || type == FieldCellType.ShallowWaterRight;
    }

    private static boolean hasEngineerNearby(int x, int y, FieldData fieldData, Player currentPlayer) {
        int[][] dirs = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        for (int[] dir : dirs) {
            int nx = x + dir[0];
            int ny = y + dir[1];
            if (isValidPos(nx, ny)) {
                FieldFigure fig = fieldData.getFigureAtPos(new NodePos(nx, ny));
                if (fig != null && fig.getFigure().getFigureType() == FigureType.Engineer &&
                        fig.getFigure().getPlayer().getId().equals(currentPlayer.getId())) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isBlockedByEnemyCommander(FieldFigure figure, int targetX, int targetY,
                                                     FieldData fieldData, Player currentPlayer) {
        for (FieldFigure other : fieldData.getFiguresData()) {
            if (other.getFigure().getFigureType() == FigureType.Commander &&
                    !other.getFigure().getPlayer().getId().equals(currentPlayer.getId())) {
                if (isOnSameLine(figure.getPosX(), figure.getPosY(), targetX, targetY,
                        other.getPosX(), other.getPosY())) {
                    if (!hasFigureBetween(figure.getPosX(), figure.getPosY(),
                            other.getPosX(), other.getPosY(), fieldData)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean isOnSameLine(int x1, int y1, int x2, int y2, int cx, int cy) {
        if (x1 == x2 && x2 == cx) return true;
        return y1 == y2 && y2 == cy;
    }

    private static boolean hasFigureBetween(int x1, int y1, int x2, int y2, FieldData fieldData) {
        int dx = Integer.compare(x2 - x1, 0);
        int dy = Integer.compare(y2 - y1, 0);

        int x = x1 + dx;
        int y = y1 + dy;

        while (x != x2 || y != y2) {
            if (fieldData.getFigureAtPos(new NodePos(x, y)) != null) {
                return true;
            }
            x += dx;
            y += dy;
        }
        return false;
    }

    private static boolean isInAntiAirZone(int x, int y, FieldData fieldData, Player currentPlayer) {
        for (FieldFigure fig : fieldData.getFiguresData()) {
            if (!fig.getFigure().getPlayer().getId().equals(currentPlayer.getId())) {
                FigureType type = fig.getFigure().getFigureType();

                // ПВО - 4 ближайшие клетки по горизонтали/вертикали
                if (type == FigureType.AntiAircraftGun) {
                    int dx = Math.abs(fig.getPosX() - x);
                    int dy = Math.abs(fig.getPosY() - y);
                    if ((dx == 0 && dy <= 4) || (dy == 0 && dx <= 4)) {
                        return true;
                    }
                }

                // Ракеты - 2 клетки по горизонтали/вертикали + 1 вокруг
                if (type == FigureType.Missile) {
                    int dx = Math.abs(fig.getPosX() - x);
                    int dy = Math.abs(fig.getPosY() - y);
                    if ((dx <= 1 && dy <= 1) || (dx <= 2 && dy == 0) || (dx == 0 && dy <= 2)) {
                        return true;
                    }
                }

                // Корабли - ближайшие клетки по вертикали и диагонали
                if (type == FigureType.Navy) {
                    int dx = Math.abs(fig.getPosX() - x);
                    int dy = Math.abs(fig.getPosY() - y);
                    if (dx <= 1 && dy <= 1) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean canAttackTarget(FigureType attackerType, FieldFigure target, FieldData fieldData) {
        if (target.getFigure().getFigureType() == FigureType.Commander) {
            if (VictoryChecker.isCommanderInHeadquarters(target, fieldData)) {
                // Только Artillery, AirForce и Navy могут атаковать командира в штабе
                return VictoryChecker.canAttackCommanderInHeadquarters(attackerType);
            }
        }
        return true;
    }

}