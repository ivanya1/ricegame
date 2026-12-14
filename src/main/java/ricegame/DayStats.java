package ricegame;

/**
 * Снимок атрибутов стороны на конец дня.
 * ({@link Player#getHistory()}) нужно для построения графиков.
 *
 * @param day       номер дня
 * @param rice      запас риса
 * @param water     запас воды
 * @param riceField количество риса, растущего на поле
 * @param peasants  число крестьян
 * @param houses    число домов
 * @param cells     число занятых клеток
 */
public record DayStats(int day, int rice, int water, int riceField,
                       int peasants, int houses, int cells) {}
