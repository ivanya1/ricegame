package ricegame.gui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Главное меню: кнопки «Играть», «Настройки» и «Выход».
 */
public class MainMenuView extends StackPane {

    /**
     * Создаёт экран главного меню.
     *
     * @param app приложение, которое переключает экраны
     */
    public MainMenuView(RiceGameApp app) {
        getStyleClass().add("menu-root");

        Button play = Ui.button("Играть", "btnPlay", app::startNewGame, "menu-button");
        Button exit = Ui.button("Выход", "btnExit", app::exit,
                "menu-button", "menu-button-secondary");
        Button load = Ui.button("Загрузить", "btnLoad", app::loadGame,
                "menu-button", "menu-button-secondary");
        for (Button b : new Button[]{play, load, exit}) {
            b.setPrefSize(300, 54);
        }

        Region gap = new Region();
        gap.setPrefHeight(26);

        VBox box = new VBox(14,
                Ui.label("Игра про рисовые поля", "menu-title"),
                Ui.label("Пошаговая стратегия", "menu-subtitle"),
                gap, play, load, exit);
        box.setAlignment(Pos.CENTER);
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        getChildren().add(box);
    }
}
