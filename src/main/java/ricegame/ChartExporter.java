package ricegame;

import java.io.IOException;
import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Выгружает историю партии в файлы: графики в формате PNG и таблицу в формате CSV.
 *
 * <p>В указанную папку записываются:
 * <ul>
 *   <li>по одному графику на каждый атрибут из {@link ChartAttribute}
 *       ({@code rice.png}, {@code water.png}, ...);</li>
 *   <li>{@code summary.png} — все графики на одном изображении;</li>
 *   <li>{@code history.csv} — таблица значений по дням (разделитель {@code ;},
 *       кодировка UTF-8 с BOM, чтобы файл корректно открывался в Excel).</li>
 * </ul>
 *
 * <p>Класс не предназначен для создания объектов.
 *
 * @see ChartRenderer
 */
public final class ChartExporter {

    /** Ширина отдельного графика в пикселях. */
    private static final int WIDTH = 900;

    /** Высота отдельного графика в пикселях. */
    private static final int HEIGHT = 560;

    /** Запрещает создание экземпляров, класс содержит только статические методы. */
    private ChartExporter() {}

    /**
     * Строит и сохраняет все графики и таблицу для текущей партии.
     * Папка создаётся, если её нет; существующие файлы перезаписываются.
     *
     * @param game игра, историю которой нужно выгрузить
     * @param dir  папка для результатов
     * @return список созданных файлов (графики, сводный график, таблица)
     * @throws IOException если папку или файлы не удалось создать или записать
     */
    public static List<Path> exportAll(Game game, Path dir) throws IOException {
        System.setProperty("java.awt.headless", "true");
        List<DayStats> player = game.getHuman().getHistory();
        List<DayStats> ai = game.getAi().getHistory();
        Files.createDirectories(dir);

        List<Path> files = new ArrayList<>();
        for (ChartAttribute attr : ChartAttribute.values()) {
            Path file = dir.resolve(attr.getFileName() + ".png");
            writePng(ChartRenderer.renderChart(attr, player, ai, WIDTH, HEIGHT), file);
            files.add(file);
        }
        Path summary = dir.resolve("summary.png");
        writePng(ChartRenderer.renderSummary(player, ai), summary);
        files.add(summary);

        Path csv = dir.resolve("history.csv");
        writeCsv(player, ai, csv);
        files.add(csv);
        return files;
    }

    /**
     * Записывает изображение в PNG-файл.
     *
     * @param img  изображение
     * @param file путь к файлу
     * @throws IOException если запись не удалась
     */
    private static void writePng(BufferedImage img, Path file) throws IOException {
        if (!ImageIO.write(img, "png", file.toFile())) {
            throw new IOException("в этой Java нет кодировщика PNG");
        }
    }

    /**
     * Записывает историю обеих сторон в CSV-файл: одна строка на день,
     * сначала столбцы игрока, затем столбцы ИИ.
     *
     * @param player история игрока
     * @param ai     история ИИ
     * @param file   путь к файлу
     * @throws IOException если запись не удалась
     */
    private static void writeCsv(List<DayStats> player, List<DayStats> ai, Path file) throws IOException {
        StringBuilder sb = new StringBuilder("\uFEFF");     // BOM для Excel
        sb.append("День");
        for (String who : new String[]{Game.HUMAN_NAME, Game.AI_NAME}) {
            for (ChartAttribute attr : ChartAttribute.values()) {
                sb.append(';').append(who).append(": ").append(attr.getTitle());
            }
        }
        sb.append("\r\n");

        int n = Math.max(player.size(), ai.size());
        for (int i = 0; i < n; i++) {
            int day = i < player.size() ? player.get(i).day() : ai.get(i).day();
            sb.append(day);
            appendRow(sb, player, i);
            appendRow(sb, ai, i);
            sb.append("\r\n");
        }
        Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
    }

    /**
     * Добавляет в строку CSV значения всех атрибутов за один день
     * (или пустые ячейки, если для этого дня данных нет).
     *
     * @param sb   строка CSV
     * @param list история стороны
     * @param i    индекс дня в истории
     */
    private static void appendRow(StringBuilder sb, List<DayStats> list, int i) {
        for (ChartAttribute attr : ChartAttribute.values()) {
            sb.append(';');
            if (i < list.size()) sb.append(attr.value(list.get(i)));
        }
    }
}
