package ricegame.gui;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import ricegame.Game;
import ricegame.Side;

/**
 * Экран результата партии: победа, поражение или ничья.
 *
 * <p>Показывается поверх игрового поля (оно остаётся видно, но затемнено) и содержит
 * кнопки «Выгрузить графики игры», «Выход в главное меню» и «Выход из игры».
 */
public class ResultPane extends StackPane {

    /** Имя вложенной папки, в которую выгружаются графики. */
    private static final String CHARTS_FOLDER = "ricegame_charts";

    /** Приложение, которое переключает экраны. */
    private final RiceGameApp app;

    /** Сессия завершённой партии. */
    private final GameSession session;

    /** Сообщение о результате выгрузки графиков. */
    private final Label feedback = Ui.label("", "feedback");

    /**
     * Создаёт экран результата.
     *
     * @param app     приложение, которое переключает экраны
     * @param session сессия завершённой партии
     */
    public ResultPane(RiceGameApp app, GameSession session) {
        this.app = app;
        this.session = session;
        getStyleClass().add("overlay-dim");

        GameSession.Outcome outcome = session.outcome();
        Game game = session.getGame();
        int mine = game.getMap().count(Side.PLAYER);
        int theirs = game.getMap().count(Side.AI);

        String title;
        String styleName;
        String subtitle;
        switch (outcome) {
            case VICTORY -> {
                title = "Победа!";
                styleName = "result-win";
                subtitle = "Вы первыми заняли половину поля.";
            }
            case DEFEAT -> {
                title = "Поражение";
                styleName = "result-lose";
                subtitle = "ИИ первым занял половину поля.";
            }
            default -> {
                title = "Ничья";
                styleName = "result-draw";
                subtitle = "Никто не смог занять половину поля.";
            }
        }

        Label titleLabel = Ui.label(title, "result-title", styleName);
        titleLabel.setId("resultTitle");
        Label summary = Ui.label(subtitle + "\nХодов сыграно: " + session.turnsPlayed()
                + "\nВаша территория: " + mine + " клеток, территория ИИ: " + theirs
                + " (всего " + game.getMap().total() + ")", "result-summary");
        summary.setId("resultSummary");

        Button charts = Ui.button("Выгрузить графики игры", "btnExportCharts",
                this::chooseFolderAndExport, "menu-button");
        Button toMenu = Ui.button("Выход в главное меню", "btnToMenu",
                app::showMainMenu, "menu-button", "menu-button-secondary");
        Button quit = Ui.button("Выход из игры", "btnQuit",
                app::exit, "menu-button", "menu-button-secondary");
        for (Button b : new Button[]{charts, toMenu, quit}) b.setPrefSize(320, 50);

        Region gap = new Region();
        gap.setPrefHeight(6);
        feedback.setId("feedback");
        feedback.setWrapText(true);
        feedback.setMaxWidth(320);

        VBox card = new VBox(12, titleLabel, summary, gap, charts, toMenu, quit, feedback);
        card.getStyleClass().add("result-card");
        card.setAlignment(Pos.CENTER);
        card.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        getChildren().add(card);
    }

    /** Предлагает выбрать папку и выгружает в неё графики. */
    private void chooseFolderAndExport() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Выберите папку для графиков");
        File home = new File(System.getProperty("user.home", "."));
        if (home.isDirectory()) chooser.setInitialDirectory(home);
        File dir = chooser.showDialog(app.getStage());
        if (dir == null) return;                                   // выбор отменён
        exportTo(dir.toPath().resolve(CHARTS_FOLDER));
    }

    /**
     * Выгружает графики в указанную папку и показывает результат на экране.
     *
     * @param target папка для файлов (создаётся при необходимости)
     */
    void exportTo(Path target) {
        try {
            List<Path> files = session.exportCharts(target);
            showFeedback("Готово: файлов — " + files.size() + ". Папка: " + target.toAbsolutePath(), true);
        } catch (IOException | RuntimeException e) {
            String reason = (e instanceof IOException io) ? ricegame.SaveManager.describeError(io) : e.toString();
            showFeedback("Не удалось выгрузить графики: " + reason, false);
        }
    }

    /**
     * Показывает сообщение под кнопками.
     *
     * @param text сообщение
     * @param ok   {@code true} — успех (зелёный), {@code false} — ошибка (красный)
     */
    private void showFeedback(String text, boolean ok) {
        feedback.setText(text);
        feedback.getStyleClass().removeAll("feedback-ok", "feedback-error");
        feedback.getStyleClass().add(ok ? "feedback-ok" : "feedback-error");
    }
}
