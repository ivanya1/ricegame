package ricegame;

import java.util.ArrayList;
import java.util.List;

/**
 * Состояние одной стороны (игрока или ИИ): ресурсы, юниты, здания и история.
 *
 * @see Peasant
 * @see House
 * @see DayStats
 */
public class Player {

    /** Отображаемое имя стороны. */
    private final String name;

    /** Идентификатор стороны на карте. */
    private final Side side;

    /** Запас риса. */
    private int rice = Config.START_RICE;

    /** Запас воды. */
    private int water = Config.START_WATER;

    /** Рис, растущий на поле (его собирают крестьяне). */
    private int riceField = Config.START_FIELD_RICE;

    /** Признак того, что рис полит и сегодня растёт быстрее. */
    private boolean watered;

    /** Признак того, что полив заказан сегодня и подействует завтра. */
    private boolean pendingWater;

    /** Все крестьяне стороны. */
    private final List<Peasant> peasants = new ArrayList<>();

    /** Все дома стороны. */
    private final List<House> houses = new ArrayList<>();

    /** История атрибутов по дням. */
    private final List<DayStats> history = new ArrayList<>();

    /** Номер, который получит следующий созданный крестьянин. */
    private int nextPeasantId = 1;

    /**
     * Создаёт сторону со стартовыми ресурсами, крестьянами и домами из {@link Config}.
     *
     * @param name имя стороны
     * @param side идентификатор стороны на карте
     */
    public Player(String name, Side side) {
        this.name = name;
        this.side = side;
        for (int i = 0; i < Config.START_PEASANTS; i++) newPeasant();
        for (int i = 0; i < Config.START_HOUSES; i++) houses.add(new House());
    }

    // Геттеры:

    /**
     * Возвращает имя стороны.
     *
     * @return имя
     */
    public String getName() { return name; }

    /**
     * Возвращает идентификатор стороны на карте.
     *
     * @return {@link Side#PLAYER} или {@link Side#AI}
     */
    public Side getSide() { return side; }

    /**
     * Возвращает запас риса.
     *
     * @return количество риса
     */
    public int getRice() { return rice; }

    /**
     * Возвращает запас воды.
     *
     * @return количество воды
     */
    public int getWater() { return water; }

    /**
     * Возвращает количество риса, растущего на поле.
     *
     * @return рис на поле
     */
    public int getRiceField() { return riceField; }

    /**
     * Сообщает, полит ли рис (то есть растёт ли он сегодня быстрее).
     *
     * @return {@code true}, если полив действует
     */
    public boolean isWatered() { return watered; }

    /**
     * Сообщает, заказан ли полив, который подействует в следующий день.
     *
     * @return {@code true}, если полив ожидает
     */
    public boolean isPendingWater() { return pendingWater; }

    /**
     * Возвращает список крестьян стороны.
     *
     * @return изменяемый список крестьян
     */
    public List<Peasant> getPeasants() { return peasants; }

    /**
     * Возвращает список домов стороны.
     *
     * @return изменяемый список домов
     */
    public List<House> getHouses() { return houses; }

    /**
     * Возвращает историю атрибутов по дням.
     *
     * @return список снимков {@link DayStats} в порядке дней
     */
    public List<DayStats> getHistory() { return history; }

    /**
     * Возвращает число крестьян.
     *
     * @return количество крестьян
     */
    public int peasantCount() { return peasants.size(); }

    /**
     * Возвращает число домов.
     *
     * @return количество домов
     */
    public int houseCount() { return houses.size(); }

    /**
     * Возвращает номер, который получит следующий созданный крестьянин.
     * Нужен для сохранения игры.
     *
     * @return следующий свободный номер крестьянина
     */
    public int getNextPeasantId() { return nextPeasantId; }

    // Ресурсы:

    /**
     * Изменяет запас риса.
     *
     * @param d изменение (может быть отрицательным)
     */
    public void addRice(int d) { rice += d; }

    /**
     * Изменяет запас воды.
     *
     * @param d изменение (может быть отрицательным)
     */
    public void addWater(int d) { water += d; }

    /**
     * Убирает рис с поля (при сборе урожая).
     *
     * @param d сколько риса убрать
     */
    public void takeFromField(int d) { riceField -= d; }

    // Юниты:

    /**
     * Создаёт нового крестьянина и добавляет его в список.
     *
     * @return созданный крестьянин
     */
    public Peasant newPeasant() {
        Peasant p = new Peasant(nextPeasantId++);
        peasants.add(p);
        return p;
    }

    /**
     * Убивает крестьян (они «тратятся» на освоение клетки или постройку дома).
     * Если крестьян меньше, чем {@code n}, умирают все.
     *
     * @param n сколько крестьян удалить
     */
    public void removePeasants(int n) {
        for (int i = 0; i < n && !peasants.isEmpty(); i++) {
            peasants.remove(peasants.size() - 1);
        }
    }

    // Условия действий:

    /**
     * Проверяет, можно ли полить рис: хватает воды и полив ещё не заказан.
     *
     * @return {@code true}, если полив возможен
     */
    public boolean canIrrigate() {
        return water >= Config.IRRIGATE_WATER_COST && !pendingWater;
    }

    /**
     * Проверяет, хватает ли ресурсов на постройку дома.
     *
     * @return {@code true}, если хватает риса, воды и крестьян
     * @see Config#HOUSE_COST_RICE
     * @see Config#HOUSE_COST_WATER
     * @see Config#HOUSE_COST_PEASANTS
     */
    public boolean canBuildHouse() {
        return rice >= Config.HOUSE_COST_RICE
                && water >= Config.HOUSE_COST_WATER
                && peasants.size() >= Config.HOUSE_COST_PEASANTS;
    }

    /**
     * Заказывает полив: списывает воду и отмечает, что эффект проявится завтра.
     * Предварительная проверка выполняется через {@link #canIrrigate()}.
     */
    public void orderIrrigation() {
        water -= Config.IRRIGATE_WATER_COST;
        pendingWater = true;
    }

    // Рост риса:

    /**
     * Выполняет рост риса в конце дня.
     *
     * <p>Прирост зависит от числа клеток территории и от того, полит ли рис.
     * Объём поля ограничен значением {@link Config#FIELD_CAP_PER_CELL} на клетку.
     * После роста полив, заказанный сегодня, становится активным на следующий день.
     *
     * @param cells число клеток, которыми владеет сторона
     */
    public void growRice(int cells) {
        int perCell = watered ? Config.RICE_GROWTH_WATERED : Config.RICE_GROWTH_BASE;
        riceField = Math.min(riceField + cells * perCell, cells * Config.FIELD_CAP_PER_CELL);
        watered = pendingWater;
        pendingWater = false;
    }

    /**
     * Сохраняет снимок текущих атрибутов в историю.
     *
     * @param day   номер дня
     * @param cells число клеток, которыми владеет сторона
     */
    public void recordStats(int day, int cells) {
        history.add(new DayStats(day, rice, water, riceField, peasants.size(), houses.size(), cells));
    }

    // Загрузка игры:

    /**
     * Полностью заменяет состояние стороны данными из сохранения.
     * Прежние крестьяне, дома и история отбрасываются.
     *
     * @param rice          запас риса
     * @param water         запас воды
     * @param riceField     рис на поле
     * @param watered       действует ли полив сегодня
     * @param pendingWater  заказан ли полив, который подействует завтра
     * @param peasantIds    номера всех крестьян
     * @param nextPeasantId номер, который получит следующий крестьянин
     * @param houseCount    количество домов
     * @param history       история атрибутов по дням
     */
    public void restore(int rice, int water, int riceField, boolean watered,
                        boolean pendingWater, List<Integer> peasantIds,
                        int nextPeasantId, int houseCount, List<DayStats> history) {
        this.rice = rice;
        this.water = water;
        this.riceField = riceField;
        this.watered = watered;
        this.pendingWater = pendingWater;
        this.nextPeasantId = nextPeasantId;
        peasants.clear();
        for (int id : peasantIds) peasants.add(new Peasant(id));
        houses.clear();
        for (int i = 0; i < houseCount; i++) houses.add(new House());
        this.history.clear();
        this.history.addAll(history);
    }
}
