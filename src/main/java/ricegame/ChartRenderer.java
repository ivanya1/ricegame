package ricegame;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Рисует графики изменения игровых атрибутов по дням средствами Java2D.
 *
 * <p>На каждом графике две линии: игрока (синяя, круглые маркеры) и ИИ
 * (красная, квадратные маркеры). Разные формы маркеров нужны, чтобы линии
 * можно было различить при чёрно-белой печати. Класс не зависит от GUI-библиотек
 * и работает без окна (в режиме headless). Класс не предназначен для создания объектов.
 *
 * @see ChartAttribute
 * @see ChartExporter
 */
public final class ChartRenderer {

    /** Цвет линии игрока. */
    public static final Color PLAYER_COLOR = new Color(0x1F77B4);

    /** Цвет линии ИИ. */
    public static final Color AI_COLOR = new Color(0xC91E1F);

    /** Цвет сетки. */
    private static final Color GRID_COLOR = new Color(0xDDDDDD);

    /** Цвет осей и подписей. */
    private static final Color AXIS_COLOR = new Color(0x333333);

    /** Если точек не больше этого числа, на линиях рисуются маркеры. */
    private static final int MAX_POINTS_WITH_MARKERS = 40;

    /** Запрещает создание экземпляров, класс содержит только статические методы. */
    private ChartRenderer() {}

    /**
     * Строит изображение одного графика.
     *
     * @param attr   атрибут, который показывается на графике
     * @param player история игрока по дням
     * @param ai     история ИИ по дням
     * @param width  ширина изображения в пикселях
     * @param height высота изображения в пикселях
     * @return изображение графика
     */
    public static BufferedImage renderChart(ChartAttribute attr, List<DayStats> player,
                                            List<DayStats> ai, int width, int height) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        try {
            draw(g, new Rectangle(0, 0, width, height), attr, player, ai);
        } finally {
            g.dispose();
        }
        return img;
    }

    /**
     * Строит сводное изображение со всеми графиками (сетка 3 × 2).
     *
     * @param player история игрока по дням
     * @param ai     история ИИ по дням
     * @return изображение со всеми графиками
     */
    public static BufferedImage renderSummary(List<DayStats> player, List<DayStats> ai) {
        final int columns = 3;
        final int cellW = 640;
        final int cellH = 400;
        ChartAttribute[] attrs = ChartAttribute.values();
        int rows = (attrs.length + columns - 1) / columns;

        BufferedImage img = new BufferedImage(columns * cellW, rows * cellH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        try {
            for (int i = 0; i < attrs.length; i++) {
                Rectangle area = new Rectangle((i % columns) * cellW, (i / columns) * cellH, cellW, cellH);
                draw(g, area, attrs[i], player, ai);
            }
        } finally {
            g.dispose();
        }
        return img;
    }

    /**
     * Рисует один график в заданной области.
     *
     * <p>Метод можно вызывать для любого {@link Graphics2D}: для изображения,
     * для компонента окна и т. д.
     *
     * @param g      контекст рисования
     * @param area   область, в которой рисуется график
     * @param attr   атрибут, который показывается на графике
     * @param player история игрока по дням
     * @param ai     история ИИ по дням
     */
    public static void draw(Graphics2D g, Rectangle area, ChartAttribute attr,
                            List<DayStats> player, List<DayStats> ai) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(area.x, area.y, area.width, area.height);
        g.setColor(GRID_COLOR);
        g.drawRect(area.x, area.y, area.width - 1, area.height - 1);

        // диапазоны осей:
        int maxDay = 1;
        int maxVal = 1;
        for (List<DayStats> list : List.of(player, ai)) {
            for (DayStats s : list) {
                maxDay = Math.max(maxDay, s.day());
                maxVal = Math.max(maxVal, attr.value(s));
            }
        }
        int yStep = niceStep(maxVal);
        int yMax = ((maxVal + yStep - 1) / yStep) * yStep;
        int xStep = niceStep(maxDay);

        // шрифты и поля:
        int fs = Math.max(11, area.height / 30);
        Font plain = new Font(Font.SANS_SERIF, Font.PLAIN, fs);
        Font bold = plain.deriveFont(Font.BOLD, fs * 1.25f);
        g.setFont(plain);
        FontMetrics fm = g.getFontMetrics();
        int left = fm.stringWidth(String.valueOf(yMax)) + fs + 10;
        int right = fs * 2;
        int top = fs * 4;
        int bottom = fs * 3 + fs / 2;
        Rectangle plot = new Rectangle(area.x + left, area.y + top,
                area.width - left - right, area.height - top - bottom);
        Scale sc = new Scale(plot, maxDay, yMax);

        // сетка и подписи делений:
        g.setStroke(new BasicStroke(1f));
        for (int v = 0; v <= yMax; v += yStep) {
            int y = sc.y(v);
            g.setColor(GRID_COLOR);
            g.drawLine(plot.x, y, plot.x + plot.width, y);
            g.setColor(AXIS_COLOR);
            String label = String.valueOf(v);
            g.drawString(label, plot.x - 6 - fm.stringWidth(label), y + fm.getAscent() / 2 - 1);
        }
        for (int d = 0; d <= maxDay; d += xStep) {
            int x = sc.x(d);
            g.setColor(GRID_COLOR);
            g.drawLine(x, plot.y, x, plot.y + plot.height);
            g.setColor(AXIS_COLOR);
            drawCentered(g, String.valueOf(d), x, plot.y + plot.height + fs + 2);
        }
        g.setColor(AXIS_COLOR);
        g.setStroke(new BasicStroke(1.5f));
        g.drawLine(plot.x, plot.y, plot.x, plot.y + plot.height);
        g.drawLine(plot.x, plot.y + plot.height, plot.x + plot.width, plot.y + plot.height);

        // линии данных:
        drawSeries(g, sc, attr, player, PLAYER_COLOR, true, fs);
        drawSeries(g, sc, attr, ai, AI_COLOR, false, fs);

        // заголовок, подпись оси, легенда:
        g.setColor(AXIS_COLOR);
        g.setFont(bold);
        drawCentered(g, attr.getTitle(), area.x + area.width / 2, area.y + Math.round(fs * 1.6f));
        g.setFont(plain);
        drawCentered(g, "День", plot.x + plot.width / 2, area.y + area.height - fs / 2);
        drawLegend(g, area.x + area.width / 2, area.y + Math.round(fs * 3.2f), fs);
    }


    /**
     * Рисует одну линию данных вместе с маркерами.
     *
     * @param g      контекст рисования
     * @param sc     преобразование «значение → пиксели»
     * @param attr   атрибут
     * @param list   история стороны
     * @param color  цвет линии
     * @param circle {@code true} — круглые маркеры, {@code false} — квадратные
     * @param fs     базовый размер шрифта (от него зависит размер маркеров)
     */
    private static void drawSeries(Graphics2D g, Scale sc, ChartAttribute attr,
                                   List<DayStats> list, Color color, boolean circle, int fs) {
        g.setColor(color);
        g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 1; i < list.size(); i++) {
            DayStats a = list.get(i - 1);
            DayStats b = list.get(i);
            g.drawLine(sc.x(a.day()), sc.y(attr.value(a)), sc.x(b.day()), sc.y(attr.value(b)));
        }
        if (list.size() <= MAX_POINTS_WITH_MARKERS) {
            int m = Math.max(6, fs / 2);
            for (DayStats s : list) {
                int x = sc.x(s.day());
                int y = sc.y(attr.value(s));
                if (circle) g.fillOval(x - m / 2, y - m / 2, m, m);
                else g.fillRect(x - m / 2, y - m / 2, m, m);
            }
        }
    }

    /**
     * Рисует легенду (образцы линий и имена сторон) по центру.
     *
     * @param g        контекст рисования
     * @param centerX  центр легенды по горизонтали
     * @param baseline базовая линия текста
     * @param fs       базовый размер шрифта
     */
    private static void drawLegend(Graphics2D g, int centerX, int baseline, int fs) {
        FontMetrics fm = g.getFontMetrics();
        int sample = fs * 2;
        int gap = 6;
        int spacing = fs * 2;
        int w1 = sample + gap + fm.stringWidth(Game.HUMAN_NAME);
        int w2 = sample + gap + fm.stringWidth(Game.AI_NAME);
        int x = centerX - (w1 + spacing + w2) / 2;
        int lineY = baseline - fm.getAscent() / 2 + 1;
        int m = Math.max(6, fs / 2);

        g.setStroke(new BasicStroke(2.4f));
        g.setColor(PLAYER_COLOR);
        g.drawLine(x, lineY, x + sample, lineY);
        g.fillOval(x + sample / 2 - m / 2, lineY - m / 2, m, m);
        g.setColor(AXIS_COLOR);
        g.drawString(Game.HUMAN_NAME, x + sample + gap, baseline);

        x += w1 + spacing;
        g.setColor(AI_COLOR);
        g.drawLine(x, lineY, x + sample, lineY);
        g.fillRect(x + sample / 2 - m / 2, lineY - m / 2, m, m);
        g.setColor(AXIS_COLOR);
        g.drawString(Game.AI_NAME, x + sample + gap, baseline);
    }

    /**
     * Рисует строку, выровненную по центру относительно заданной точки.
     *
     * @param g        контекст рисования
     * @param text     текст
     * @param centerX  координата центра по горизонтали
     * @param baseline базовая линия текста
     */
    private static void drawCentered(Graphics2D g, String text, int centerX, int baseline) {
        g.drawString(text, centerX - g.getFontMetrics().stringWidth(text) / 2, baseline);
    }

    /**
     * Подбирает «круглый» шаг делений оси (1, 2, 5, 10, 20, 50, ...),
     * чтобы на оси получилось около пяти делений.
     *
     * @param max наибольшее значение на оси
     * @return шаг делений, не меньше 1
     */
    static int niceStep(int max) {
        double raw = Math.max(1, max) / 5.0;
        if (raw <= 1) return 1;
        double pow = Math.pow(10, Math.floor(Math.log10(raw)));
        for (int mult : new int[]{1, 2, 5, 10}) {
            if (mult * pow >= raw) return (int) Math.round(mult * pow);
        }
        return (int) Math.round(10 * pow);
    }

    /**
     * Преобразование значений графика в координаты пикселей.
     *
     * @param plot   прямоугольник области построения
     * @param maxDay значение оси X, соответствующее правому краю
     * @param yMax   значение оси Y, соответствующее верхнему краю
     */
    private record Scale(Rectangle plot, int maxDay, int yMax) {

        /**
         * Переводит номер дня в координату X.
         *
         * @param day номер дня
         * @return координата X в пикселях
         */
        int x(int day) {
            return plot.x + (int) Math.round(plot.width * day / (double) maxDay);
        }

        /**
         * Переводит значение атрибута в координату Y.
         *
         * @param value значение атрибута
         * @return координата Y в пикселях
         */
        int y(int value) {
            return plot.y + plot.height - (int) Math.round(plot.height * value / (double) yMax);
        }
    }
}
