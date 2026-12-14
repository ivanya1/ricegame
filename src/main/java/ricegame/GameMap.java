package ricegame;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Игровая карта — двумерный массив клеток.
 *
 * <p>Игрок начинает в правом нижнем углу, ИИ — в левом верхнем.
 * Цены остальных клеток генерируются случайно.
 *
 * @see Cell
 */
public class GameMap {

    /** Смещения для обхода соседей: вверх, вниз, влево, вправо. */
    private static final int[][] DIRS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    /** Количество строк. */
    private final int rows;

    /** Количество столбцов. */
    private final int cols;

    /** Клетки карты, индексируются как {@code grid[строка][столбец]}. */
    private final Cell[][] grid;

    /**
     * Создаёт карту со случайными ценами клеток и стартовыми позициями сторон.
     *
     * <p>Стартовые клетки бесплатны (цена 0) и сразу заняты: правый нижний угол —
     * игроком, левый верхний — ИИ.
     *
     * @param rows число строк
     * @param cols число столбцов
     * @param rnd  генератор случайных чисел (от его seed зависит вид карты)
     */
    public GameMap(int rows, int cols, Random rnd) {
        this.rows = rows;
        this.cols = cols;
        this.grid = new Cell[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = new Cell(r, c, 1 + rnd.nextInt(Config.MAX_CELL_COST));
            }
        }
        grid[rows - 1][cols - 1] = new Cell(rows - 1, cols - 1, 0);
        grid[rows - 1][cols - 1].setOwner(Side.PLAYER);
        grid[0][0] = new Cell(0, 0, 0);
        grid[0][0].setOwner(Side.AI);
    }

    /**
     * Создаёт карту из готовой сетки клеток (используется при загрузке игры из сохранения).
     *
     * @param grid клетки карты, {@code grid[строка][столбец]}; сетка должна быть
     *             непустой и прямоугольной, а клетки — не {@code null}
     * @throws IllegalArgumentException если сетка пуста, не прямоугольна
     *                                  или содержит {@code null}
     */
    public GameMap(Cell[][] grid) {
        if (grid.length == 0 || grid[0].length == 0)
            throw new IllegalArgumentException("карта не может быть пустой");
        for (Cell[] row : grid) {
            if (row.length != grid[0].length)
                throw new IllegalArgumentException("карта должна быть прямоугольной");
            for (Cell cell : row)
                if (cell == null) throw new IllegalArgumentException("в карте есть пустая клетка");
        }
        this.rows = grid.length;
        this.cols = grid[0].length;
        this.grid = grid;
    }

    /**
     * Возвращает число строк карты.
     *
     * @return число строк
     */
    public int getRows() { return rows; }

    /**
     * Возвращает число столбцов карты.
     *
     * @return число столбцов
     */
    public int getCols() { return cols; }

    /**
     * Возвращает клетку по координатам.
     *
     * @param r номер строки (с нуля)
     * @param c номер столбца (с нуля)
     * @return клетка карты
     * @throws ArrayIndexOutOfBoundsException если координаты выходят за границы карты
     */
    public Cell get(int r, int c) { return grid[r][c]; }

    /**
     * Возвращает общее число клеток карты.
     *
     * @return {@code rows * cols}
     */
    public int total() { return rows * cols; }

    /**
     * Подсчитывает клетки, принадлежащие стороне.
     *
     * @param side сторона (или {@link Side#NONE} для свободных клеток)
     * @return количество клеток этой стороны
     */
    public int count(Side side) {
        int n = 0;
        for (Cell[] row : grid)
            for (Cell cell : row)
                if (cell.getOwner() == side) n++;
        return n;
    }

    /**
     * Возвращает соседей клетки по четырём направлениям.
     *
     * @param cell клетка, для которой ищутся соседи
     * @return список соседних клеток, лежащих в пределах карты
     */
    public List<Cell> neighbors(Cell cell) {
        List<Cell> res = new ArrayList<>();
        for (int[] d : DIRS) {
            int r = cell.getRow() + d[0];
            int c = cell.getCol() + d[1];
            if (r >= 0 && r < rows && c >= 0 && c < cols) res.add(grid[r][c]);
        }
        return res;
    }

    /**
     * Возвращает свободные клетки, граничащие с территорией стороны.
     * Именно эти клетки сторона может осваивать.
     *
     * @param side сторона, для которой ищется граница
     * @return список свободных клеток, у которых есть сосед этой стороны
     */
    public List<Cell> frontier(Side side) {
        List<Cell> res = new ArrayList<>();
        for (Cell[] row : grid) {
            for (Cell cell : row) {
                if (cell.getOwner() != Side.NONE) continue;
                for (Cell n : neighbors(cell)) {
                    if (n.getOwner() == side) {
                        res.add(cell);
                        break;
                    }
                }
            }
        }
        return res;
    }
}
