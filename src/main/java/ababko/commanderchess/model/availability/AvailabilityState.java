package ababko.commanderchess.model.availability;

/**
 * Состояния доступности позиции для хода фигуры
 */

public enum AvailabilityState {
    UNKNOWN,
    FREE,
    BLOCKED,
    SELF,  // Сам элемент, для которого определяется доступность
    DESTROY  // Вражеская фигура доступна для уничтожения
}
