package ricegame;

/**
 * Клетка игровой карты.
 *
 * <p>Значение клетки ({@link #getCost()}) — необходимое количество крестьян,
 * которое нужно потратить, чтобы освоить эту территорию.
 *
 * @see GameMap
 */
public class Cell {

    /** Номер строки клетки на карте. */
    private final int row;

    /** Номер столбца клетки на карте. */
    private final int col;

    /** Количество крестьян, необходимое для освоения клетки. */
    private final int cost;

    /** Текущий владелец клетки. */
    private Side owner = Side.NONE;

    /**
     * Создаёт свободную клетку.
     *
     * @param row  номер строки (с нуля)
     * @param col  номер столбца (с нуля)
     * @param cost сколько крестьян нужно для освоения клетки
     */
    public Cell(int row, int col, int cost) {
        this.row = row;
        this.col = col;
        this.cost = cost;
    }

    /**
     * Возвращает номер строки клетки.
     *
     * @return номер строки (с нуля)
     */
    public int getRow() { return row; }

    /**
     * Возвращает номер столбца клетки.
     *
     * @return номер столбца (с нуля)
     */
    public int getCol() { return col; }

    /**
     * Возвращает стоимость освоения клетки.
     *
     * @return необходимое количество крестьян
     */
    public int getCost() { return cost; }

    /**
     * Возвращает текущего владельца клетки.
     *
     * @return владелец клетки; {@link Side#NONE}, если клетка свободна
     */
    public Side getOwner() { return owner; }

    /**
     * Назначает владельца клетки.
     *
     * @param owner новый владелец
     */
    public void setOwner(Side owner) { this.owner = owner; }

    /**
     * Возвращает координаты клетки в виде строки.
     *
     * @return строка вида {@code (строка,столбец)}
     */
    @Override
    public String toString() {
        return "(" + row + "," + col + ")";
    }
}
