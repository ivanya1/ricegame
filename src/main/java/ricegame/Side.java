package ricegame;

/**
 * Принадлежность клетки карты.
 *
 * @see Cell#getOwner()
 */
public enum Side {

    /** Клетка свободна. */
    NONE,

    /** Клетка принадлежит игроку. */
    PLAYER,

    /** Клетка принадлежит ИИ. */
    AI
}
