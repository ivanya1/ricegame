package ricegame;

/**
 * Результат выполнения действия.
 *
 * @param ok      {@code true}, если действие выполнено; при {@code false}
 *                действие отклонено и день не тратится
 * @param message текстовое описание результата или причины отказа
 * @see Game#perform(Player, Action)
 */
public record ActionResult(boolean ok, String message) {}
