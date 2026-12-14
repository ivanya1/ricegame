package ricegame;

/**
 * Параметры экономической модели игры.
 */
public final class Config {

    // Карта:

    /** Количество строк карты. */
    public static final int MAP_ROWS = 6;

    /** Количество столбцов карты. */
    public static final int MAP_COLS = 6;

    /** Максимальная цена клетки (в крестьянах); цены генерируются от 1 до этого значения. */
    public static final int MAX_CELL_COST = 4;

    /** Максимальная длительность партии в днях. */
    public static final int MAX_DAYS = 200;

    // Стартовые ресурсы:

    /** Количество крестьян у каждой стороны в начале игры. */
    public static final int START_PEASANTS = 2;

    /** Количество домов у каждой стороны в начале игры. */
    public static final int START_HOUSES = 1;

    /** Начальный запас риса. */
    public static final int START_RICE = 10;

    /** Начальный запас воды. */
    public static final int START_WATER = 10;

    /** Количество риса, растущего на поле в начале игры. */
    public static final int START_FIELD_RICE = 6;

    // Вода и полив:

    /** Сколько воды добавляет действие «набрать воды». */
    public static final int WATER_PER_GATHER = 8;

    /** Сколько воды тратит действие «полить рис». */
    public static final int IRRIGATE_WATER_COST = 4;

    // Рис:

    /** Прирост риса на поле за день с одной клетки территории (без полива). */
    public static final int RICE_GROWTH_BASE = 1;

    /** Прирост риса на поле за день с одной клетки территории (при поливе). */
    public static final int RICE_GROWTH_WATERED = 3;

    /** Максимум риса на поле, приходящийся на одну клетку территории. */
    public static final int FIELD_CAP_PER_CELL = 6;

    // Крестьяне:

    /** Сколько риса может собрать один крестьянин за день. */
    public static final int HARVEST_PER_PEASANT = 2;

    /** Сколько риса стоит появление нового крестьянина в доме. */
    public static final int NEW_PEASANT_RICE_COST = 2;

    // Дома:

    /** Стоимость постройки дома в рисе. */
    public static final int HOUSE_COST_RICE = 5;

    /** Стоимость постройки дома в воде. */
    public static final int HOUSE_COST_WATER = 5;

    /** Сколько крестьян умирает во время постройки дома. */
    public static final int HOUSE_COST_PEASANTS = 1;

    // Победа:

    /** Доля карты (от 0 до 1), которую нужно занять для победы. */
    public static final double WIN_SHARE = 0.5;

    // ИИ:

    /** Максимальное число домов, которое ИИ строит, прежде чем перейти к захвату клеток.
     * */
    public static final int AI_MAX_HOUSES = 4;

}
