package ricegame.gui;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import ricegame.Action;
import ricegame.ActionResult;
import ricegame.AiPlayer;
import ricegame.Cell;
import ricegame.ChartExporter;
import ricegame.Config;
import ricegame.Game;
import ricegame.Player;
import ricegame.Side;

/**
 * Партия, которой управляет графический интерфейс.
 *
 * <p>Класс связывает {@link Game} с {@link AiPlayer} и готовит данные для показа,
 * но сам не зависит от JavaFX, поэтому его можно проверять обычными тестами.
 *
 * <p>Один ход (день) состоит из двух шагов, которые интерфейс вызывает по очереди,
 * чтобы между ними можно было сделать паузу:
 * <ol>
 *   <li>{@link #humanAct(Action)} — действие игрока;</li>
 *   <li>{@link #finishDay()} — ответ ИИ и конец дня.</li>
 * </ol>
 *
 * <p>Информация о ресурсах ИИ намеренно не выдаётся: в журнал попадает только то,
 * что видно на карте (освоение клетки), а остальные действия ИИ описываются обобщённо.
 */
public class GameSession {

    /** Состояние партии с точки зрения игрока. */
    public enum Outcome {
        /** Партия продолжается. */
        IN_PROGRESS,
        /** Игрок победил. */
        VICTORY,
        /** Игрок проиграл. */
        DEFEAT,
        /** Ничья. */
        DRAW
    }

    /** Игра, которой управляет сессия. */
    public static Game game;

    /** ИИ, играющий за противника. */
    private final AiPlayer aiBrain = new AiPlayer();

    /**
     * Создаёт сессию для готовой игры.
     *
     * @param game игра
     */
    public GameSession(Game game) { this.game = game; }

    /**
     * Возвращает игру.
     *
     * @return игра
     */
    public Game getGame() { return game; }

    /**
     * Выполняет действие игрока.
     *
     * @param action действие
     * @return результат; при {@code ok == false} состояние игры не изменилось
     */
    public ActionResult humanAct(Action action) {
        if (game.isOver()) return new ActionResult(false, "игра уже окончена");
        return game.perform(game.getHuman(), action);
    }

    /**
     * Делает ход ИИ и завершает день.
     *
     * @return строки для журнала: что сделал ИИ (без раскрытия его ресурсов)
     *         и итоги дня игрока; пустой список, если игра уже окончена
     */
    public List<String> finishDay() {
        List<String> lines = new ArrayList<>();
        if (game.isOver()) return lines;

        Action aiAction = aiBrain.decide(game, game.getAi());
        ActionResult result = game.perform(game.getAi(), aiAction);
        if (!result.ok()) {
            lines.add("ИИ пропустил ход");
        } else if (aiAction.type() == Action.Type.EXPAND) {
            lines.add("ИИ осваивает клетку " + aiAction.target());
        } else {
            lines.add("ИИ занимается хозяйством");
        }

        String prefix = Game.HUMAN_NAME + ": ";
        for (String line : game.endDay()) {
            if (line.startsWith(prefix)) {
                lines.add("Итоги дня: " + line.substring(prefix.length()));
            }
        }
        return lines;
    }

    /**
     * Возвращает клетки, которые игрок может сейчас осваивать
     * (свободные и граничащие с его территорией).
     *
     * @return список клеток
     */
    public List<Cell> expandableCells() {
        return game.getMap().frontier(Side.PLAYER);
    }

    /**
     * Возвращает число клеток, которое нужно занять для победы.
     *
     * @return число клеток
     */
    public int winTarget() {
        return (int) Math.ceil(game.getMap().total() * Config.WIN_SHARE);
    }

    /**
     * Возвращает номер хода для счётчика на экране: номер текущего дня,
     * а после окончания партии — число сыгранных ходов.
     *
     * @return номер хода
     */
    public int displayTurn() {
        return game.isOver() ? game.getDay() - 1 : game.getDay();
    }

    /**
     * Возвращает число сыгранных ходов.
     *
     * @return число ходов
     */
    public int turnsPlayed() { return game.getDay() - 1; }

    /**
     * Возвращает исход партии для игрока.
     *
     * @return исход
     */
    public Outcome outcome() {
        if (!game.isOver()) {
            return Outcome.IN_PROGRESS;
        }
        Player winner = game.getWinner();
        if (winner == null) {
            return Outcome.DRAW;
        }
        if (winner == game.getHuman()) {
            return Outcome.VICTORY;
        }
        return Outcome.DEFEAT;
    }

    /**
     * Выгружает графики и таблицу партии в папку.
     *
     * @param dir папка для файлов (создаётся при необходимости)
     * @return список созданных файлов
     * @throws IOException если файлы не удалось записать
     * @see ChartExporter#exportAll(Game, Path)
     */
    public List<Path> exportCharts(Path dir) throws IOException {
        return ChartExporter.exportAll(game, dir);
    }
}
