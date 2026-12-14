package ricegame;

/**
 * Юнит «крестьянин».
 *
 * <p>Крестьянин собирает рис с поля своего игрока, а также умирает
 * при освоении территории и постройке дома.
 * Чувствую себя работорговцем ^~^
 *
 * @see House
 * @see Player
 */
public class Peasant {

    /** Уникальный (в пределах игрока) номер крестьянина. */
    private final int id;

    /**
     * Создаёт крестьянина.
     *
     * @param id порядковый номер крестьянина у владельца (как же иронично)
     */
    public Peasant(int id) { this.id = id; }

    /**
     * Возвращает номер крестьянина.
     *
     * @return порядковый номер
     */
    public int getId() { return id; }

    /**
     * Собирает рис с поля владельца.
     *
     * <p>Собирается не больше {@link Config#HARVEST_PER_PEASANT} единиц и не больше,
     * чем есть на поле. Собранный рис переходит в запасы владельца.
     *
     * @param owner владелец, с чьего поля собирается рис
     * @return сколько риса собрано
     */
    public int harvest(Player owner) {
        int taken = Math.min(Config.HARVEST_PER_PEASANT, owner.getRiceField());
        owner.takeFromField(taken);
        owner.addRice(taken);
        return taken;
    }
}
