package ricegame;

import java.util.function.ToIntFunction;

/**
 * Игровой атрибут, изменение которого по дням показывается на графике.
 *
 * <p>Каждое значение знает свой заголовок, имя файла графика и способ
 * получить число из снимка {@link DayStats}. Перечисление не зависит от способа
 * отрисовки, поэтому его можно использовать и в графическом интерфейсе.
 */
public enum ChartAttribute {

    /** Запас риса. */
    RICE("Запас риса", "rice", DayStats::rice),

    /** Запас воды. */
    WATER("Запас воды", "water", DayStats::water),

    /** Рис, растущий на поле. */
    RICE_FIELD("Рис на поле", "rice_field", DayStats::riceField),

    /** Количество крестьян. */
    PEASANTS("Количество крестьян", "peasants", DayStats::peasants),

    /** Количество домов. */
    HOUSES("Количество домов", "houses", DayStats::houses),

    /** Количество занятых клеток. */
    CELLS("Занято клеток", "cells", DayStats::cells);

    /** Заголовок графика. */
    private final String title;

    /** Имя файла графика без расширения. */
    private final String fileName;

    /** Способ извлечь значение атрибута из снимка дня. */
    private final ToIntFunction<DayStats> getter;

    /**
     * Создаёт описание атрибута.
     *
     * @param title    заголовок графика
     * @param fileName имя файла без расширения
     * @param getter   функция, возвращающая значение атрибута из {@link DayStats}
     */
    ChartAttribute(String title, String fileName, ToIntFunction<DayStats> getter) {
        this.title = title;
        this.fileName = fileName;
        this.getter = getter;
    }

    /**
     * Возвращает заголовок графика.
     *
     * @return заголовок
     */
    public String getTitle() { return title; }

    /**
     * Возвращает имя файла графика без расширения.
     *
     * @return имя файла, например {@code rice_field}
     */
    public String getFileName() { return fileName; }

    /**
     * Извлекает значение этого атрибута из снимка дня.
     *
     * @param stats снимок атрибутов на конец дня
     * @return значение атрибута
     */
    public int value(DayStats stats) { return getter.applyAsInt(stats); }
}
