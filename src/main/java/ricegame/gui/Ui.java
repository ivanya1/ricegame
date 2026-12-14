package ricegame.gui;

import javafx.scene.control.Button;
import javafx.scene.control.Label;

/**
 * Небольшие фабричные методы для создания элементов интерфейса.
 * Класс не предназначен для создания объектов.
 */
final class Ui {

    /** Запрещает создание экземпляров, класс содержит только статические методы. */
    private Ui() {}

    /**
     * Создаёт кнопку.
     *
     * @param text         надпись
     * @param id           идентификатор узла (по нему кнопку можно найти через {@code lookup})
     * @param action       действие при нажатии
     * @param styleClasses CSS-классы кнопки
     * @return кнопка
     */
    static Button button(String text, String id, Runnable action, String... styleClasses) {
        Button b = new Button(text);
        b.setId(id);
        b.getStyleClass().addAll(styleClasses);
        b.setOnAction(e -> action.run());
        return b;
    }

    /**
     * Создаёт текстовую метку.
     *
     * @param text         текст
     * @param styleClasses CSS-классы метки
     * @return метка
     */
    static Label label(String text, String... styleClasses) {
        Label l = new Label(text);
        l.getStyleClass().addAll(styleClasses);
        return l;
    }
}
