package ricegame.gui;

import javafx.application.Application;

/**
 * Точка входа графического приложения.
 */
public final class GuiLauncher {

    /** Запрещает создание экземпляров, класс содержит только метод {@link #main(String[])}. */
    private GuiLauncher() {}

    /**
     * Запускает графическое приложение.
     *
     * @param args аргументы командной строки (передаются в JavaFX)
     */
    public static void main(String[] args) {
        Application.launch(RiceGameApp.class, args);
    }
}
