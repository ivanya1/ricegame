package ricegame;

/**
 * Действие, которое сторона может выполнить за свой ход (1 день = 1 действие).
 *
 * @param type   тип действия
 * @param target целевая клетка; используется только для {@link Type#EXPAND},
 *               для остальных действий равна {@code null}
 */
public record Action(Type type, Cell target) {

    /** Тип действия. */
    public enum Type {
        /** Набрать воды. */
        GATHER_WATER,
        /** Полить рис (рис вырастет больше на следующий день). */
        IRRIGATE,
        /** Освоить соседнюю свободную клетку. */
        EXPAND,
        /** Построить дом крестьянина. */
        BUILD_HOUSE
    }

    /**
     * Создаёт действие «набрать воды».
     *
     * @return действие {@link Type#GATHER_WATER}
     */
    public static Action gatherWater() { return new Action(Type.GATHER_WATER, null); }

    /**
     * Создаёт действие «полить рис».
     *
     * @return действие {@link Type#IRRIGATE}
     */
    public static Action irrigate() { return new Action(Type.IRRIGATE, null); }

    /**
     * Создаёт действие «построить дом».
     *
     * @return действие {@link Type#BUILD_HOUSE}
     */
    public static Action buildHouse() { return new Action(Type.BUILD_HOUSE, null); }

    /**
     * Создаёт действие «освоить клетку».
     *
     * @param c клетка, которую нужно освоить
     * @return действие {@link Type#EXPAND} с указанной целью
     */
    public static Action expand(Cell c) { return new Action(Type.EXPAND, c); }
}

