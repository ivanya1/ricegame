/**
 * Графический интерфейс игры «Игра про рисовые поля» на JavaFX.
 *
 * <p>Экраны:
 * <ul>
 *   <li>{@link ricegame.gui.MainMenuView} — главное меню («Играть», «Настройки», «Выход»);</li>
 *   <li>{@link ricegame.gui.GameView} — игровое поле, ресурсы игрока, счётчик ходов, журнал;</li>
 *   <li>{@link ricegame.gui.ResultPane} — экран победы или поражения.</li>
 * </ul>
 *
 * <p>Логика партии не зависит от JavaFX и вынесена в {@link ricegame.gui.GameSession},
 * а все правила игры по-прежнему находятся в {@link ricegame.Game}.
 * Запускать приложение нужно через {@link ricegame.gui.GuiLauncher}.
 */
package ricegame.gui;
