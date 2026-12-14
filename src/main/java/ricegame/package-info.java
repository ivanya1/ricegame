/**
 * Простая пошаговая игра «Игра про рисовые поля».
 *
 * <p>Две стороны (игрок и ИИ) делят карту — двумерный массив клеток. Каждый день
 * сторона выполняет одно действие: набирает воду, поливает рис, осваивает новую
 * территорию или строит дом крестьянина. В конце дня дома создают крестьян,
 * крестьяне собирают рис, а рис растёт. Побеждает тот, кто первым займёт 50% поля.
 *
 * <h2>Структура пакета</h2>
 * <ul>
 *   <li>Данные: {@link ricegame.Side}, {@link ricegame.Cell}, {@link ricegame.GameMap},
 *       {@link ricegame.Peasant}, {@link ricegame.House}, {@link ricegame.Player},
 *       {@link ricegame.DayStats};</li>
 *   <li>Правила: {@link ricegame.Game}, {@link ricegame.Action},
 *       {@link ricegame.ActionResult}, {@link ricegame.Config};</li>
 *   <li>Искусственный интеллект: {@link ricegame.AiPlayer};</li>
 *   <li>Сохранение и загрузка: {@link ricegame.SaveManager};</li>
 *   <li>Графики: {@link ricegame.ChartAttribute}, {@link ricegame.ChartRenderer},
 *       {@link ricegame.ChartExporter};</li>
 * </ul>
 */
package ricegame;
