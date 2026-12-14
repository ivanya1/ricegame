package ricegame;

import java.util.List;

/**
 * Простейший искусственный интеллект: жадный выбор действия по приоритетам.
 *
 * <p>Приоритеты (сверху вниз):
 * <ol>
 *   <li>построить дом, пока домов меньше {@link Config#AI_MAX_HOUSES};</li>
 *   <li>освоить самую дешёвую доступную клетку;</li>
 *   <li>полить рис;</li>
 *   <li>набрать воды.</li>
 * </ol>
 */
public class AiPlayer {

    /** Создаёт ИИ. Собственного состояния у ИИ нет: решение зависит только от игры. */
    public AiPlayer() {}

    /**
     * Выбирает действие для стороны на текущий день.
     *
     * @param game текущая игра (нужна карта)
     * @param me   сторона, для которой выбирается действие
     * @return выбранное действие; оно может быть отклонено игрой,
     *         если условия изменились
     */
    public Action decide(Game game, Player me) {
        List<Cell> frontier = game.getMap().frontier(me.getSide());

        Cell cheapest = null;
        for (Cell c : frontier) {
            if (c.getCost() <= me.peasantCount()
                    && (cheapest == null || c.getCost() < cheapest.getCost())) {
                cheapest = c;
            }
        }

        if (me.houseCount() < Config.AI_MAX_HOUSES && me.canBuildHouse()) return Action.buildHouse();
        if (cheapest != null) return Action.expand(cheapest);
        if (me.canIrrigate()) return Action.irrigate();
        return Action.gatherWater();
    }
}
