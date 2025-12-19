package ababko.commanderchess.model;

import java.util.UUID;

/**
 * Проверяет условия победы в игре
 */

public class VictoryChecker {
    public static Player checkVictory(FieldData fieldData, Player player1, Player player2) {
        // 1. Проверка уничтожения командира
        Player commanderVictory = checkCommanderVictory(fieldData, player1, player2);
        if (commanderVictory != null) {
            return commanderVictory;
        }

        // 2. Проверка захвата всех штабов противника
        Player headquartersVictory = checkHeadquartersVictory(fieldData, player1, player2);
        if (headquartersVictory != null) {
            return headquartersVictory;
        }

        // 3. Проверка достижения командиром противоположного края
        Player edgeVictory = checkEdgeVictory(fieldData, player1, player2);
        if (edgeVictory != null) {
            return edgeVictory;
        }

        // 4. Проверка уничтожения всех воздушных сил
        Player airForceVictory = checkAirForceVictory(fieldData, player1, player2);
        if (airForceVictory != null) {
            return airForceVictory;
        }

        // 5. Проверка уничтожения всех морских сил
        Player navyVictory = checkNavyVictory(fieldData, player1, player2);
        if (navyVictory != null) {
            return navyVictory;
        }

        // 6. Проверка уничтожения всех наземных войск
        Player groundVictory = checkGroundForcesVictory(fieldData, player1, player2);
        if (groundVictory != null) {
            return groundVictory;
        }

        return null; // Игра продолжается
    }

    /**
     * Проверка победы через уничтожение вражеского командира
     */
    private static Player checkCommanderVictory(FieldData fieldData, Player player1, Player player2) {
        boolean player1HasCommander = false;
        boolean player2HasCommander = false;

        for (FieldFigure figure : fieldData.getFiguresData()) {
            if (figure.getFigure().getFigureType() == FigureType.Commander) {
                UUID playerId = figure.getFigure().getPlayer().getId();
                if (playerId.equals(player1.getId())) {
                    player1HasCommander = true;
                } else if (playerId.equals(player2.getId())) {
                    player2HasCommander = true;
                }
            }
        }

        if (!player1HasCommander && player2HasCommander) {
            return player2;
        }
        if (!player2HasCommander && player1HasCommander) {
            return player1;
        }

        return null;
    }

    /**
     * Проверка победы через захват всех штабов противника
     */
    private static Player checkHeadquartersVictory(FieldData fieldData, Player player1, Player player2) {
        boolean player1HasHeadquarters = false;
        boolean player2HasHeadquarters = false;

        for (FieldFigure figure : fieldData.getFiguresData()) {
            if (figure.getFigure().getFigureType() == FigureType.Headquarters) {
                UUID playerId = figure.getFigure().getPlayer().getId();
                if (playerId.equals(player1.getId())) {
                    player1HasHeadquarters = true;
                } else if (playerId.equals(player2.getId())) {
                    player2HasHeadquarters = true;
                }
            }
        }

        if (!player1HasHeadquarters && player2HasHeadquarters) {
            return player2;
        }
        if (!player2HasHeadquarters && player1HasHeadquarters) {
            return player1;
        }

        return null;
    }

    /**
     * Проверка победы через достижение командиром противоположного края поля
     */
    private static Player checkEdgeVictory(FieldData fieldData, Player player1, Player player2) {
        for (FieldFigure figure : fieldData.getFiguresData()) {
            if (figure.getFigure().getFigureType() == FigureType.Commander) {
                UUID playerId = figure.getFigure().getPlayer().getId();
                int y = figure.getPosY();

                if (playerId.equals(player1.getId()) && y == FieldData.FIELD_NODES_Y - 1) {
                    return player1;
                } else if (playerId.equals(player2.getId()) && y == 0) {
                    return player2;
                }
            }
        }

        return null;
    }

    /**
     * Проверяет, находится ли командир в штабе
     */
    public static boolean isCommanderInHeadquarters(FieldFigure commander, FieldData fieldData) {
        if (commander.getFigure().getFigureType() != FigureType.Commander) {
            return false;
        }

        for (FieldFigure figure : fieldData.getFiguresData()) {
            if (figure.getFigure().getFigureType() == FigureType.Headquarters &&
                    figure.getPosX() == commander.getPosX() &&
                    figure.getPosY() == commander.getPosY() &&
                    figure.getFigure().getPlayer().getId().equals(commander.getFigure().getPlayer().getId())) {
                return true;
            }
        }

        return false;
    }

    /**
     * Проверяет, может ли фигура атаковать командира в штабе
     * Только Artillery, AirForce и Navy могут атаковать командира в штабе
     */
    public static boolean canAttackCommanderInHeadquarters(FigureType attackerType) {
        return attackerType == FigureType.Artillery ||
                attackerType == FigureType.AirForce ||
                attackerType == FigureType.Navy;
    }

    /**
     * Проверка победы через уничтожение всех воздушных сил (2 самолёта)
     */
    private static Player checkAirForceVictory(FieldData fieldData, Player player1, Player player2) {
        int player1AirForce = 0;
        int player2AirForce = 0;

        for (FieldFigure figure : fieldData.getFiguresData()) {
            if (figure.getFigure().getFigureType() == FigureType.AirForce) {
                if (figure.getFigure().getPlayer().getId().equals(player1.getId())) {
                    player1AirForce++;
                } else if (figure.getFigure().getPlayer().getId().equals(player2.getId())) {
                    player2AirForce++;
                }
            }
        }

        if (player1AirForce == 0 && player2AirForce > 0) {
            return player2;
        }
        if (player2AirForce == 0 && player1AirForce > 0) {
            return player1;
        }

        return null;
    }

    /**
     * Проверка победы через уничтожение всех морских сил (2 корабля)
     */
    private static Player checkNavyVictory(FieldData fieldData, Player player1, Player player2) {
        int player1Navy = 0;
        int player2Navy = 0;

        for (FieldFigure figure : fieldData.getFiguresData()) {
            if (figure.getFigure().getFigureType() == FigureType.Navy) {
                if (figure.getFigure().getPlayer().getId().equals(player1.getId())) {
                    player1Navy++;
                } else if (figure.getFigure().getPlayer().getId().equals(player2.getId())) {
                    player2Navy++;
                }
            }
        }

        if (player1Navy == 0 && player2Navy > 0) {
            return player2;
        }
        if (player2Navy == 0 && player1Navy > 0) {
            return player1;
        }

        return null;
    }

    /**
     * Проверка победы через уничтожение всех наземных войск
     * (2 пехотинца, 2 танка, 2 артиллерийских орудия)
     */
    private static Player checkGroundForcesVictory(FieldData fieldData, Player player1, Player player2) {
        int player1Ground = 0;
        int player2Ground = 0;

        for (FieldFigure figure : fieldData.getFiguresData()) {
            FigureType type = figure.getFigure().getFigureType();
            if (type == FigureType.Infantry || type == FigureType.Tank || type == FigureType.Artillery) {
                if (figure.getFigure().getPlayer().getId().equals(player1.getId())) {
                    player1Ground++;
                } else if (figure.getFigure().getPlayer().getId().equals(player2.getId())) {
                    player2Ground++;
                }
            }
        }

        if (player1Ground == 0 && player2Ground > 0) {
            return player2;
        }
        if (player2Ground == 0 && player1Ground > 0) {
            return player1;
        }

        return null;
    }
}