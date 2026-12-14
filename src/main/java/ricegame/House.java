package ricegame;

/**
 * Здание «дом крестьянина».
 *
 * <p>В конце каждого дня дом пытается создать нового крестьянина,
 * расходуя рис владельца.
 *
 * @see Peasant
 */
public class House {

    /** Создаёт дом. Дом не хранит состояния, вся информация лежит у владельца. */
    public House() {}

    /**
     * Пытается создать нового крестьянина для владельца.
     *
     * <p>Стоимость — {@link Config#NEW_PEASANT_RICE_COST} риса. Если у владельца
     * не осталось ни одного крестьянина, дом создаёт одного бесплатно
     * (защита от тупика, когда некому собирать рис).
     *
     * @param owner владелец дома
     * @return новый крестьянин, или {@code null}, если не хватило риса
     */
    public Peasant produce(Player owner) {
        if (owner.peasantCount() == 0) return owner.newPeasant();
        if (owner.getRice() < Config.NEW_PEASANT_RICE_COST) return null;
        owner.addRice(-Config.NEW_PEASANT_RICE_COST);
        return owner.newPeasant();
    }
}
