package ricegame.gui;

import java.io.File;
import java.io.IOException;
import java.net.URL;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import ricegame.Game;
import ricegame.SaveManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Главный класс JavaFX-приложения: окно и переходы между экранами.
 *
 * <p>В окне одна сцена, у которой меняется корневой узел:
 * главное меню → настройки / игра → (экран результата) → главное меню.
 *
 * @see GuiLauncher
 */
public class RiceGameApp extends Application {

    /** Логирование запуска приложения*/
    private static final Logger logger = LogManager.getLogger(Game.class);

    /** Заголовок окна. */
    private static final String TITLE = "Игра про рисовые поля";

    /** Главное окно. */
    private Stage stage;

    /** Единственная сцена приложения. */
    private Scene scene;

    /** Создаёт приложение. Вызывается самой JavaFX. */
    public RiceGameApp() {}

    /**
     * Создаёт окно и показывает главное меню.
     *
     * @param primaryStage главное окно, переданное JavaFX
     */
    @Override
    public void start(Stage primaryStage) {
        logger.info("Запуск приложения «{}»", TITLE);
        this.stage = primaryStage;
        scene = new Scene(new StackPane(), 1100, 760);

        URL css = RiceGameApp.class.getResource("style.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        } else {
            System.err.println("Не найден файл style.css: интерфейс будет без оформления.");
        }

        stage.setTitle(TITLE);
        stage.setMinWidth(900);
        stage.setMinHeight(680);
        stage.setScene(scene);
        showMainMenu();
        stage.show();
    }

    /**
     * Возвращает главное окно (нужно, например, для диалогов выбора папки).
     *
     * @return главное окно
     */
    public Stage getStage() { return stage; }

    /** Показывает главное меню. */
    public void showMainMenu() {
        scene.setRoot(new MainMenuView(this));
    }


    /** Начинает новую партию со случайной картой. */
    public void startNewGame() {
        // TODO: здесь нужно применить выбранный уровень сложности GameSettings.getDifficulty()
        //       (сейчас он на игру не влияет — см. описание класса Difficulty).
        startGame(new Game(System.nanoTime()));
    }

    /**
     * Показывает игровой экран для готовой игры
     *
     * @param game игра
     */
    public void startGame(Game game) {
        scene.setRoot(new GameView(this, new GameSession(game)));
        GameSession.game = game;
    }

    /** Загружает игру из файла сохранения. */
    public void loadGame() {
        FileChooser chooser = new FileChooser();
        File file = chooser.showOpenDialog(getStage());
        if (file == null) {
            return;
        }
        try {
            startGame(SaveManager.load(file.toPath()));
        } catch (IOException e) {
            throw new RuntimeException("Не удалось загрузить игру: файл повреждён", e);
        }
    }

    /** Сохраняет игру. */
    public void saveGame() {
        FileChooser chooser = new FileChooser();
        chooser.setInitialFileName("ricegame.txt");
        File file = chooser.showSaveDialog(getStage());
        if (file == null) {
            return;
        }

        try {
            SaveManager.save(GameSession.game, file.toPath());
        } catch (IOException e) {
            throw new RuntimeException("Не удалось сохранить игру", e);
        }
    }

    /** Закрывает приложение. */
    public void exit() {
        Platform.exit();
    }
}
