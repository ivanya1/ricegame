package ricegame;

import javax.swing.*;
import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


/**
 * Сохранение и загрузка игры в текстовый файл.
 *
 * <p>Файл — обычный текст в кодировке UTF-8, в котором каждая строка имеет вид
 * {@code ключ=значение}. Первая строка — заголовок с версией формата.
 * Пример:
 * <pre>
 * RICEGAME_SAVE 1
 * day=5
 * over=false
 * winner=NONE
 * rows=6
 * cols=6
 * cell=0,0,0,AI
 * cell=0,1,3,NONE
 * ...
 * PLAYER.rice=12
 * PLAYER.water=4
 * PLAYER.riceField=9
 * PLAYER.watered=false
 * PLAYER.pendingWater=true
 * PLAYER.nextPeasantId=6
 * PLAYER.peasants=1,2,5
 * PLAYER.houses=2
 * PLAYER.stat=0,10,10,6,2,1,1
 * ...
 * </pre>
 *
 * <p>Описание ключей:
 * <ul>
 *   <li>{@code day}, {@code over}, {@code winner} — номер дня, признак конца игры
 *       и победитель ({@code PLAYER}, {@code AI} или {@code NONE});</li>
 *   <li>{@code rows}, {@code cols} — размеры карты; {@code cell} (по одной строке
 *       на клетку) — {@code строка,столбец,цена,владелец};</li>
 *   <li>{@code PLAYER.*} и {@code AI.*} — состояние сторон: ресурсы, флаги полива,
 *       номера крестьян, число домов и история ({@code stat} — по одной строке на день:
 *       {@code день,рис,вода,рис на поле,крестьяне,дома,клетки}).</li>
 * </ul>
 *
 * <p>Сохранять игру имеет смысл в начале хода игрока: тогда состояние целостное
 * (день ещё не завершён). Класс не предназначен для создания объектов.
 */
public final class SaveManager {

    /** Логирование сохранения и загрузки*/
    private static final Logger logger = LogManager.getLogger(Game.class);

    /** Метка в первой строке файла. */
    private static final String HEADER = "RICEGAME_SAVE";

    /** Версия формата файла сохранения. */
    public static final int FORMAT_VERSION = 1;

    /** Запрещает создание экземпляров, класс содержит только статические методы. */
    private SaveManager() {}

    // Работа с файлами

    /**
     * Сохраняет игру в файл.
     *
     * <p>Данные сначала записываются во временный файл рядом с целевым, а затем
     * им подменяется целевой файл. Благодаря этому при сбое записи старое
     * сохранение не портится.
     *
     * @param game игра, которую нужно сохранить
     * @param file путь к файлу сохранения (существующий файл будет перезаписан)
     * @throws IOException если не удалось записать файл
     */
    public static void save(Game game, Path file) throws IOException {
        logger.info("Сохранение игры в {}", file);
        List<String> lines = serialize(game);
        Path dir = file.toAbsolutePath().getParent();
        if (dir != null && !Files.isDirectory(dir))
            throw new IOException("папка не существует: " + dir);
        Path tmp = Files.createTempFile(dir, "ricegame", ".tmp");
        try {
            Files.write(tmp, lines, StandardCharsets.UTF_8);
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(tmp);
        }
        logger.info("Игра сохранена, строк: {}", lines.size());
    }

    /**
     * Загружает игру из файла.
     *
     * @param file путь к файлу сохранения
     * @return восстановленная игра
     * @throws java.nio.file.NoSuchFileException если файла не существует
     * @throws IOException если файл не удалось прочитать, он не является
     *                     сохранением игры или повреждён
     */
    public static Game load(Path file) throws IOException {
        logger.info("Загрузка игры из {}", file);
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (MalformedInputException e) {
            logger.error("Файл повреждён (кодировка): {}", file, e);
            throw new IOException("файл не является текстом в кодировке UTF-8", e);
        }
        return deserialize(lines);
    }

    /**
     * Формирует понятное пользователю описание ошибки ввода-вывода.
     * Стандартные сообщения файловой системы часто содержат только путь,
     * поэтому для типичных случаев добавляется пояснение.
     *
     * @param e исключение, возникшее при сохранении или загрузке
     * @return текст для показа пользователю
     */
    public static String describeError(IOException e) {
        if (e instanceof NoSuchFileException) return "файл или папка не найдены: " + e.getMessage();
        if (e instanceof AccessDeniedException) return "нет доступа: " + e.getMessage();
        return e.getMessage() != null ? e.getMessage() : e.toString();
    }

    // Преобразование Game <-> строки

    /**
     * Преобразует игру в список строк формата сохранения.
     *
     * @param game игра
     * @return строки файла сохранения (первая — заголовок)
     */
    public static List<String> serialize(Game game) {
        List<String> out = new ArrayList<>();
        out.add(HEADER + " " + FORMAT_VERSION);
        out.add("day=" + game.getDay());
        out.add("over=" + game.isOver());
        Player w = game.getWinner();
        out.add("winner=" + (w == null ? Side.NONE : w.getSide()));

        GameMap map = game.getMap();
        out.add("rows=" + map.getRows());
        out.add("cols=" + map.getCols());
        for (int r = 0; r < map.getRows(); r++) {
            for (int c = 0; c < map.getCols(); c++) {
                Cell cell = map.get(r, c);
                out.add("cell=" + r + "," + c + "," + cell.getCost() + "," + cell.getOwner());
            }
        }
        writePlayer(out, "PLAYER", game.getHuman());
        writePlayer(out, "AI", game.getAi());
        return out;
    }

    /**
     * Записывает состояние стороны в список строк.
     *
     * @param out    список, в который добавляются строки
     * @param prefix префикс ключей ({@code PLAYER} или {@code AI})
     * @param p      сторона
     */
    private static void writePlayer(List<String> out, String prefix, Player p) {
        out.add(prefix + ".rice=" + p.getRice());
        out.add(prefix + ".water=" + p.getWater());
        out.add(prefix + ".riceField=" + p.getRiceField());
        out.add(prefix + ".watered=" + p.isWatered());
        out.add(prefix + ".pendingWater=" + p.isPendingWater());
        out.add(prefix + ".nextPeasantId=" + p.getNextPeasantId());

        StringBuilder ids = new StringBuilder();
        for (Peasant peasant : p.getPeasants()) {
            if (ids.length() > 0) ids.append(',');
            ids.append(peasant.getId());
        }
        out.add(prefix + ".peasants=" + ids);
        out.add(prefix + ".houses=" + p.houseCount());

        for (DayStats s : p.getHistory()) {
            out.add(prefix + ".stat=" + s.day() + "," + s.rice() + "," + s.water() + ","
                    + s.riceField() + "," + s.peasants() + "," + s.houses() + "," + s.cells());
        }
    }

    /**
     * Восстанавливает игру из строк формата сохранения.
     *
     * @param lines строки файла сохранения
     * @return восстановленная игра
     * @throws IOException если формат или данные некорректны
     */
    public static Game deserialize(List<String> lines) throws IOException {
        if (lines.isEmpty() || !lines.get(0).trim().equals(HEADER + " " + FORMAT_VERSION)) {
            throw new IOException("это не файл сохранения игры или неподдерживаемая версия формата");
        }
        Map<String, List<String>> props = new LinkedHashMap<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            int eq = line.indexOf('=');
            if (eq <= 0) throw new IOException("строка " + (i + 1) + ": ожидалось «ключ=значение»");
            props.computeIfAbsent(line.substring(0, eq).trim(), k -> new ArrayList<>())
                    .add(line.substring(eq + 1).trim());
        }
        try {
            return build(props);
        } catch (IllegalArgumentException e) {
            throw new IOException("файл сохранения повреждён: " + e.getMessage(), e);
        }
    }

    /**
     * Собирает игру из разобранных пар «ключ — значения».
     *
     * @param p разобранные параметры
     * @return игра
     * @throws IllegalArgumentException если параметров не хватает или значения неверны
     */
    private static Game build(Map<String, List<String>> p) {
        int day = intValue(p, "day", 1);
        boolean over = boolValue(p, "over");
        Side winnerSide = toSide(single(p, "winner"));
        if (winnerSide != Side.NONE && !over)
            throw new IllegalArgumentException("победитель указан, но игра не окончена");

        int rows = intValue(p, "rows", 1);
        int cols = intValue(p, "cols", 1);
        List<String> cellLines = p.getOrDefault("cell", List.of());
        if (cellLines.size() != rows * cols)
            throw new IllegalArgumentException("ожидалось клеток: " + rows * cols
                    + ", найдено: " + cellLines.size());

        Cell[][] grid = new Cell[rows][cols];
        for (String line : cellLines) {
            String[] f = line.split(",", -1);
            if (f.length != 4) throw new IllegalArgumentException("неверная запись клетки: " + line);
            int r = toInt(f[0], "клетка " + line);
            int c = toInt(f[1], "клетка " + line);
            int cost = toInt(f[2], "клетка " + line);
            Side owner = toSide(f[3]);
            if (r < 0 || r >= rows || c < 0 || c >= cols)
                throw new IllegalArgumentException("клетка вне карты: " + line);
            if (cost < 0) throw new IllegalArgumentException("отрицательная цена клетки: " + line);
            if (grid[r][c] != null) throw new IllegalArgumentException("клетка повторяется: " + line);
            grid[r][c] = new Cell(r, c, cost);
            grid[r][c].setOwner(owner);
        }

        Player human = readPlayer(p, "PLAYER", Game.HUMAN_NAME, Side.PLAYER);
        Player ai = readPlayer(p, "AI", Game.AI_NAME, Side.AI);
        Player winner = switch (winnerSide) {
            case PLAYER -> human;
            case AI -> ai;
            case NONE -> null;
        };
        return new Game(new GameMap(grid), human, ai, day, over, winner);
    }

    /**
     * Читает состояние одной стороны.
     *
     * @param p      разобранные параметры
     * @param prefix префикс ключей ({@code PLAYER} или {@code AI})
     * @param name   имя стороны
     * @param side   идентификатор стороны на карте
     * @return восстановленная сторона
     * @throws IllegalArgumentException если параметры стороны неверны
     */
    private static Player readPlayer(Map<String, List<String>> p, String prefix, String name, Side side) {
        int rice = intValue(p, prefix + ".rice", 0);
        int water = intValue(p, prefix + ".water", 0);
        int riceField = intValue(p, prefix + ".riceField", 0);
        boolean watered = boolValue(p, prefix + ".watered");
        boolean pending = boolValue(p, prefix + ".pendingWater");
        int nextId = intValue(p, prefix + ".nextPeasantId", 1);
        int houses = intValue(p, prefix + ".houses", 0);

        List<Integer> ids = new ArrayList<>();
        String idsLine = single(p, prefix + ".peasants");
        if (!idsLine.isEmpty()) {
            for (String t : idsLine.split(",")) {
                int id = toInt(t, prefix + ".peasants");
                if (id < 1 || id >= nextId || ids.contains(id))
                    throw new IllegalArgumentException(prefix + ": неверный номер крестьянина " + id);
                ids.add(id);
            }
        }

        List<DayStats> history = new ArrayList<>();
        for (String line : p.getOrDefault(prefix + ".stat", List.of())) {
            String[] f = line.split(",", -1);
            if (f.length != 7) throw new IllegalArgumentException("неверная запись статистики: " + line);
            int[] v = new int[7];
            for (int i = 0; i < 7; i++) v[i] = toInt(f[i], "статистика " + line);
            history.add(new DayStats(v[0], v[1], v[2], v[3], v[4], v[5], v[6]));
        }

        Player player = new Player(name, side);
        player.restore(rice, water, riceField, watered, pending, ids, nextId, houses, history);
        return player;
    }

    // Вспомогательные методы разбора

    /**
     * Преобразует строку в целое число с понятным сообщением об ошибке.
     *
     * @param s     строка
     * @param where описание места, где встретилось значение (для сообщения)
     * @return число
     * @throws IllegalArgumentException если строка не является целым числом
     */
    private static int toInt(String s, String where) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("«" + s.trim() + "» не является целым числом (" + where + ")");
        }
    }

    /**
     * Преобразует строку в значение {@link Side} с понятным сообщением об ошибке.
     *
     * @param s строка ({@code NONE}, {@code PLAYER} или {@code AI})
     * @return значение перечисления
     * @throws IllegalArgumentException если строка не является значением {@link Side}
     */
    private static Side toSide(String s) {
        try {
            return Side.valueOf(s.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("неизвестный владелец «" + s.trim()
                    + "» (допустимо: NONE, PLAYER, AI)");
        }
    }

    /**
     * Возвращает единственное значение ключа.
     *
     * @param p   разобранные параметры
     * @param key ключ
     * @return значение
     * @throws IllegalArgumentException если ключа нет или он встречается несколько раз
     */
    private static String single(Map<String, List<String>> p, String key) {
        List<String> v = p.get(key);
        if (v == null || v.size() != 1)
            throw new IllegalArgumentException("нет параметра «" + key + "» (или он повторяется)");
        return v.get(0);
    }

    /**
     * Читает целое значение с проверкой нижней границы.
     *
     * @param p   разобранные параметры
     * @param key ключ
     * @param min минимально допустимое значение
     * @return значение
     * @throws IllegalArgumentException если значение не число или меньше {@code min}
     */
    private static int intValue(Map<String, List<String>> p, String key, int min) {
        int v = toInt(single(p, key), key);
        if (v < min) throw new IllegalArgumentException("«" + key + "» не может быть меньше " + min);
        return v;
    }

    /**
     * Читает логическое значение ({@code true} или {@code false}).
     *
     * @param p   разобранные параметры
     * @param key ключ
     * @return значение
     * @throws IllegalArgumentException если значение не {@code true} и не {@code false}
     */
    private static boolean boolValue(Map<String, List<String>> p, String key) {
        String s = single(p, key);
        if (!s.equals("true") && !s.equals("false"))
            throw new IllegalArgumentException("«" + key + "» должно быть true или false");
        return Boolean.parseBoolean(s);
    }
}
