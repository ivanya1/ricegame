package ricegame;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


/**
 * Ядро игры: правила ходов, обработка конца дня и проверка победы.
 *
 * <p>Класс не выполняет ввод-вывод, поэтому им можно управлять
 * из любого интерфейса (консоль, JavaFX и т. д.).
 *
 * <p>Порядок одного дня: действие игрока → действие ИИ → {@link #endDay()}.
 *
 * @see Player
 * @see GameMap
 */
public class Game {

    /** Логирование состояния игры*/
    private static final Logger logger = LogManager.getLogger(Game.class);

    /** Имя стороны, управляемой человеком. */
    public static final String HUMAN_NAME = "Игрок";

    /** Имя стороны, управляемой ИИ. */
    public static final String AI_NAME = "ИИ";

    /** Игровая карта. */
    private final GameMap map;

    /** Сторона, управляемая человеком. */
    private final Player human;

    /** Сторона, управляемая ИИ. */
    private final Player ai;

    /** Номер текущего дня (с 1). */
    private int day = 1;

    /** Признак окончания партии. */
    private boolean over;

    /** Победитель; {@code null} при ничьей или пока партия не закончена. */
    private Player winner;

    /**
     * Создаёт новую партию.
     *
     * @param seed начальное значение генератора случайных чисел
     *             (одинаковый seed даёт одинаковую карту)
     */
    public Game(long seed) {
        Random rnd = new Random(seed);
        this.map = new GameMap(Config.MAP_ROWS, Config.MAP_COLS, rnd);
        this.human = new Player(HUMAN_NAME, Side.PLAYER);
        this.ai = new Player(AI_NAME, Side.AI);
        human.recordStats(0, map.count(Side.PLAYER));
        ai.recordStats(0, map.count(Side.AI));
    }

    /**
     * Создаёт игру из готовых частей (используется при загрузке сохранения).
     *
     * @param map    карта
     * @param human  сторона человека
     * @param ai     сторона ИИ
     * @param day    номер текущего дня
     * @param over   закончена ли партия
     * @param winner победитель; {@code null} при ничьей или если партия не закончена
     * @throws IllegalArgumentException если {@code winner} не совпадает ни с {@code human},
     *                                  ни с {@code ai}
     */
    public Game(GameMap map, Player human, Player ai,
                int day, boolean over, Player winner) {
        if (winner != null && winner != human && winner != ai) {
            throw new IllegalArgumentException(
                    "победитель должен быть одной из сторон игры");
        }
        this.map = map;
        this.human = human;
        this.ai = ai;
        this.day = day;
        this.over = over;
        this.winner = winner;
    }

    /**
     * Возвращает карту.
     *
     * @return игровая карта
     */
    public GameMap getMap() { return map; }

    /**
     * Возвращает сторону человека.
     *
     * @return игрок
     */
    public Player getHuman() { return human; }

    /**
     * Возвращает сторону ИИ.
     *
     * @return противник
     */
    public Player getAi() { return ai; }

    /**
     * Возвращает номер текущего дня.
     *
     * @return номер дня (с 1)
     */
    public int getDay() { return day; }

    /**
     * Сообщает, закончена ли партия.
     *
     * @return {@code true}, если победитель определён или объявлена ничья
     */
    public boolean isOver() { return over; }

    /**
     * Возвращает победителя.
     *
     * @return победитель, либо {@code null} при ничьей или если партия не закончена
     */
    public Player getWinner() { return winner; }


    // ХОД: ОДНО ДЕЙСТВИЕ СТОРОНЫ

    /**
     * Выполняет одно действие стороны.
     *
     * <p>Если действие невозможно (не хватает ресурсов, клетка недоступна и т. п.),
     * состояние игры не меняется, а в результате {@code ok == false}.
     *
     * @param p сторона, выполняющая действие
     * @param a выполняемое действие
     * @return результат действия с описанием
     */
    public ActionResult perform(Player p, Action a) {
        logger.info("{} выполняет действие: {}", p.getName(), a.type());
        switch (a.type()) {
            case GATHER_WATER -> {
                p.addWater(Config.WATER_PER_GATHER);
                return ok(p, "набирает воды (+" + Config.WATER_PER_GATHER + ")");
            }
            case IRRIGATE -> {
                if (p.isPendingWater()) return fail("рис уже полит, эффект проявится в следующий день");
                if (p.getWater() < Config.IRRIGATE_WATER_COST)
                    return fail("не хватает воды (нужно " + Config.IRRIGATE_WATER_COST + ")");
                p.orderIrrigation();
                return ok(p, "поливает рис (завтра рис вырастет больше)");
            }
            case BUILD_HOUSE -> {
                if (!p.canBuildHouse())
                    return fail("для дома нужно: рис " + Config.HOUSE_COST_RICE + ", вода "
                            + Config.HOUSE_COST_WATER + ", крестьян " + Config.HOUSE_COST_PEASANTS);
                p.addRice(-Config.HOUSE_COST_RICE);
                p.addWater(-Config.HOUSE_COST_WATER);
                p.removePeasants(Config.HOUSE_COST_PEASANTS);
                p.getHouses().add(new House());
                return ok(p, "строит дом крестьянина (всего домов: " + p.houseCount() + ")");
            }
            case EXPAND -> {
                Cell c = a.target();
                if (c == null || c.getOwner() != Side.NONE)
                    return fail("эту клетку освоить нельзя");
                if (!map.frontier(p.getSide()).contains(c))
                    return fail("клетка не граничит с вашей территорией");
                if (p.peasantCount() < c.getCost())
                    return fail("не хватает крестьян: нужно " + c.getCost() + ", есть " + p.peasantCount());
                p.removePeasants(c.getCost());
                c.setOwner(p.getSide());
                return ok(p, "осваивает клетку " + c + " (потрачено крестьян: " + c.getCost() + ")");
            }
        }
        return fail("неизвестное действие");
    }

    /**
     * Формирует успешный результат.
     *
     * @param p   сторона, выполнившая действие
     * @param msg описание действия
     * @return результат с {@code ok == true}
     */
    private ActionResult ok(Player p, String msg) { return new ActionResult(true, p.getName() + " " + msg); }

    /**
     * Формирует неудачный результат.
     *
     * @param msg причина отказа
     * @return результат с {@code ok == false}
     */
    private ActionResult fail(String msg) { return new ActionResult(false, msg); }

    // КОНЕЦ ДНЯ

    /**
     * Завершает день.
     *
     * <p>Для каждой стороны по порядку: дома создают крестьян, крестьяне собирают рис,
     * рис растёт. Затем записывается статистика, проверяется победа и
     * увеличивается номер дня.
     *
     * @return строки журнала событий дня
     */
    public List<String> endDay() {
        logger.info("=== Завершение дня {} ===", day);
        List<String> log = new ArrayList<>();
        processEconomy(human, log);
        processEconomy(ai, log);
        human.recordStats(day, map.count(Side.PLAYER));
        ai.recordStats(day, map.count(Side.AI));
        checkVictory();
        day++;
        logger.info("После дня {}: территория игрока {} кл., ИИ {} кл.",
                day, map.count(Side.PLAYER), map.count(Side.AI));
        return log;
    }

    /**
     * Выполняет экономику одной стороны за день:
     * создание крестьян → сбор риса → рост риса.
     *
     * @param p   сторона
     * @param log журнал, в который добавляется итоговая строка
     */
    private void processEconomy(Player p, List<String> log) {
        int born = 0;
        for (House h : new ArrayList<>(p.getHouses())) {
            if (h.produce(p) != null) born++;
        }
        int harvested = 0;
        for (Peasant peasant : p.getPeasants()) harvested += peasant.harvest(p);
        p.growRice(map.count(p.getSide()));
        log.add(p.getName() + ": новых крестьян +" + born + ", собрано риса +" + harvested);
    }

    /**
     * Проверяет условия окончания партии.
     *
     * <p>Партия заканчивается, если сторона заняла {@link Config#WIN_SHARE} карты.
     * Если это сделали обе, побеждает та, у кого клеток больше (при равенстве — ничья).
     * По достижении {@link Config#MAX_DAYS} побеждает сторона с большей территорией.
     */
    private void checkVictory() {
        int total = map.total();
        int h = map.count(Side.PLAYER);
        int a = map.count(Side.AI);
        boolean hWin = h >= total * Config.WIN_SHARE;
        boolean aWin = a >= total * Config.WIN_SHARE;

        if (hWin || aWin) {
            over = true;
            if (hWin && aWin) {
                winner = null;
            } else if (hWin) {
                winner = human;
            } else {
                winner = ai;
            }
        } else if (day >= Config.MAX_DAYS) {
            over = true;
            if (h > a) {
                winner = human;
            } else if (a > h) {
                winner = ai;
            } else {
                winner = null;
            }
        }
    }


}
