package ricegame.gui;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javafx.animation.PauseTransition;
import javafx.beans.binding.Bindings;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import ricegame.Action;
import ricegame.ActionResult;
import ricegame.Cell;
import ricegame.Config;
import ricegame.Game;
import ricegame.GameMap;
import ricegame.Player;

/**
 * Игровой экран.
 *
 * <p>Состав:
 * <ul>
 *   <li>сверху — ресурсы игрока (ресурсы ИИ скрыты), счётчик ходов и кнопка «В меню»;</li>
 *   <li>в центре — поле: свободные клетки (с ценой в крестьянах), клетки игрока и ИИ;
 *       клетки, которые можно освоить, подсвечены и нажимаются мышью;</li>
 *   <li>справа — журнал событий;</li>
 *   <li>снизу — кнопки действий, подсказка и строка состояния.</li>
 * </ul>
 *
 * <p>После действия игрока экран делает короткую паузу, затем ходит ИИ и завершается день.
 * Когда партия заканчивается, поверх игры показывается {@link ResultPane}.
 */
public class GameView extends StackPane {

    /** Расстояние между клетками поля в пикселях. */
    private static final double GAP = 5;

    /** Пауза перед ответным ходом ИИ. */
    private static final Duration AI_DELAY = Duration.millis(300);

    /** Приложение, которое переключает экраны. */
    private final RiceGameApp app;

    /** Сессия партии. */
    private final GameSession session;

    /** Игра. */
    private final Game game;

    /** Карта. */
    private final GameMap map;

    /** Подписи со значениями ресурсов игрока (ключ — внутреннее имя ресурса). */
    private final Map<String, Label> chipValues = new LinkedHashMap<>();

    /** Значение счётчика ходов. */
    private final Label turnValue = new Label();

    /** Кнопки клеток поля: {@code cells[строка][столбец]}. */
    private final Button[][] cells;

    /** Текущий размер клетки в пикселях (зависит от размера окна). */
    private final DoubleProperty cellSize = new SimpleDoubleProperty(64);

    /** Журнал событий. */
    private final ListView<String> logView = new ListView<>();

    /** Подсказка над журналом. */
    private final Label hintLabel = Ui.label(
            "Чтобы освоить территорию, нажмите на подсвеченную клетку рядом с вашей.", "hint-label");

    /** Строка состояния внизу экрана. */
    private final Label statusLabel = Ui.label("", "status-label");

    /** Кнопка «Набрать воды». */
    private Button waterButton;

    /** Кнопка «Полить рис». */
    private Button irrigateButton;

    /** Кнопка «Построить дом». */
    private Button buildButton;

    /** Идёт пауза перед ходом ИИ: ввод игрока заблокирован. */
    private boolean busy;

    /**
     * Создаёт игровой экран.
     *
     * @param app     приложение, которое переключает экраны
     * @param session сессия партии
     */
    public GameView(RiceGameApp app, GameSession session) {
        this.app = app;
        this.session = session;
        this.game = session.getGame();
        this.map = game.getMap();
        this.cells = new Button[map.getRows()][map.getCols()];
        getStyleClass().add("game-root");

        BorderPane content = new BorderPane();
        content.setTop(buildTopBar());
        content.setCenter(buildMapArea());
        content.setRight(buildJournal());
        content.setBottom(buildBottomPanel());
        getChildren().add(content);

        addLog("Игра началась. Цель: занять " + session.winTarget() + " из " + map.total() + " клеток.");
        refresh();
    }

    // Построение интерфейса

    /**
     * Строит верхнюю панель: ресурсы игрока, счётчик ходов, кнопку «В меню».
     * Ресурсов ИИ здесь намеренно нет.
     *
     * @return верхняя панель
     */
    private Node buildTopBar() {
        HBox bar = new HBox(10);
        bar.getStyleClass().add("top-bar");
        bar.setAlignment(Pos.CENTER_LEFT);

        bar.getChildren().addAll(
                chip("rice", "Рис", "chip-rice", "Запас риса: тратится на постройку домов и новых крестьян"),
                chip("water", "Вода", "chip-water", "Запас воды: нужна для полива и постройки домов"),
                chip("field", "Рис на поле", "chip-field", "Рис, который растёт на вашем поле; его собирают крестьяне"),
                chip("peasants", "Крестьяне", "chip-people", "Крестьяне собирают рис и расходуются на освоение клеток и постройку домов"),
                chip("houses", "Дома", "chip-people", "Каждый дом в конце дня создаёт крестьянина (за " + Config.NEW_PEASANT_RICE_COST + " риса)"),
                chip("irrigation", "Полив", "chip-field", "Полив ускоряет рост риса на следующий день"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox turn = new VBox(0, Ui.label("Ход", "chip-title"), turnValue);
        turnValue.getStyleClass().add("chip-value");
        turnValue.setId("turnValue");
        turn.getStyleClass().addAll("chip", "turn-chip");
        turn.setAlignment(Pos.CENTER);
        Tooltip.install(turn, new Tooltip("Номер хода (1 ход = 1 день = 1 действие)"));

        Button menu = Ui.button("В меню", "btnMenu", this::onMenuClicked, "ghost-button");

        Button load = Ui.button("Загрузить", "btnLoad", app::loadGame,
                "ghost-button");
        Button save = Ui.button("Сохранить", "btnSave", app::saveGame,
                "ghost-button");
        bar.getChildren().addAll(spacer, turn, save, load, menu);
        return bar;
    }

    /**
     * Создаёт плашку с названием и значением ресурса.
     *
     * @param key       внутреннее имя ресурса (для обновления значения)
     * @param title     название на плашке
     * @param styleName CSS-класс для цвета значения
     * @param tip       подсказка при наведении
     * @return плашка
     */
    private Node chip(String key, String title, String styleName, String tip) {
        Label value = new Label("0");
        value.getStyleClass().add("chip-value");
        value.setId("res_" + key);
        chipValues.put(key, value);
        VBox box = new VBox(0, Ui.label(title, "chip-title"), value);
        box.getStyleClass().addAll("chip", styleName);
        box.setAlignment(Pos.CENTER);
        Tooltip.install(box, new Tooltip(tip));
        return box;
    }

    /**
     * Строит центральную область с полем и легендой.
     *
     * @return область поля
     */
    private Node buildMapArea() {
        GridPane grid = new GridPane();
        grid.setHgap(GAP);
        grid.setVgap(GAP);
        grid.setAlignment(Pos.CENTER);
        for (int r = 0; r < map.getRows(); r++) {
            for (int c = 0; c < map.getCols(); c++) {
                cells[r][c] = createCellButton(r, c);
                grid.add(cells[r][c], c, r);
            }
        }

        StackPane holder = new StackPane(grid);
        holder.setMinSize(0, 0);
        holder.getStyleClass().add("map-holder");
        ChangeListener<Number> resize = (obs, oldV, newV) -> updateCellSize(holder);
        holder.widthProperty().addListener(resize);
        holder.heightProperty().addListener(resize);

        VBox box = new VBox(8, holder, buildLegend());
        box.setPadding(new Insets(10, 16, 4, 16));
        VBox.setVgrow(holder, Priority.ALWAYS);
        return box;
    }

    /**
     * Пересчитывает размер клетки так, чтобы поле помещалось в области.
     *
     * @param holder область, в которой лежит поле
     */
    private void updateCellSize(Region holder) {
        double w = holder.getWidth() - 24;
        double h = holder.getHeight() - 24;
        if (w <= 0 || h <= 0) return;
        double byWidth = (w - (map.getCols() - 1) * GAP) / map.getCols();
        double byHeight = (h - (map.getRows() - 1) * GAP) / map.getRows();
        double size = Math.floor(Math.min(byWidth, byHeight));
        cellSize.set(Math.max(34, Math.min(size, 110)));
    }

    /**
     * Создаёт кнопку-клетку поля.
     *
     * @param r номер строки
     * @param c номер столбца
     * @return кнопка
     */
    private Button createCellButton(int r, int c) {
        Button b = new Button();
        b.setId("cell_" + r + "_" + c);
        b.getStyleClass().add("cell");
        b.minWidthProperty().bind(cellSize);
        b.prefWidthProperty().bind(cellSize);
        b.maxWidthProperty().bind(cellSize);
        b.minHeightProperty().bind(cellSize);
        b.prefHeightProperty().bind(cellSize);
        b.maxHeightProperty().bind(cellSize);

        Label big = new Label();
        big.getStyleClass().add("cell-big");
        big.styleProperty().bind(Bindings.format("-fx-font-size: %.0fpx;", cellSize.multiply(0.34)));
        Label small = new Label();
        small.getStyleClass().add("cell-small");
        small.styleProperty().bind(Bindings.format("-fx-font-size: %.0fpx;", cellSize.multiply(0.16)));
        VBox graphic = new VBox(0, big, small);
        graphic.setAlignment(Pos.CENTER);
        b.setGraphic(graphic);
        b.setTooltip(new Tooltip());
        b.setOnAction(e -> onCellClicked(map.get(r, c)));
        return b;
    }

    /**
     * Строит легенду поля.
     *
     * @return легенда
     */
    private Node buildLegend() {
        // FlowPane переносит пункты на вторую строку, если окно узкое
        FlowPane legend = new FlowPane(18, 4,
                legendItem("legend-player", "Ваши клетки"),
                legendItem("legend-ai", "Клетки ИИ"),
                legendItem("legend-free", "Свободная (число — цена в крестьянах)"),
                legendItem("legend-open", "Можно освоить"));
        legend.setAlignment(Pos.CENTER);
        legend.getStyleClass().add("legend");
        return legend;
    }

    /**
     * Создаёт один пункт легенды.
     *
     * @param styleName CSS-класс цветного квадратика
     * @param text      подпись
     * @return пункт легенды
     */
    private Node legendItem(String styleName, String text) {
        Region swatch = new Region();
        swatch.getStyleClass().addAll("legend-swatch", styleName);
        swatch.setMinSize(16, 16);
        swatch.setPrefSize(16, 16);
        swatch.setMaxSize(16, 16);
        Label caption = Ui.label(text, "legend-text");
        caption.setMinWidth(Region.USE_PREF_SIZE);          // подпись не обрезается многоточием
        HBox item = new HBox(6, swatch, caption);
        item.setAlignment(Pos.CENTER_LEFT);
        return item;
    }

    /**
     * Строит правую панель с журналом событий.
     *
     * @return панель журнала
     */
    private Node buildJournal() {
        logView.setId("logView");
        logView.getStyleClass().add("log-view");
        logView.setFocusTraversable(false);
        // длинные записи переносятся на следующую строку, а не обрезаются
        logView.setCellFactory(list -> new ListCell<String>() {
            {
                setWrapText(true);
                prefWidthProperty().bind(list.widthProperty().subtract(26));
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
            }
        });
        VBox.setVgrow(logView, Priority.ALWAYS);

        VBox box = new VBox(6, Ui.label("Журнал", "journal-title"), logView);
        box.getStyleClass().add("journal-panel");
        box.setPrefWidth(310);
        box.setMinWidth(220);
        return box;
    }

    /**
     * Строит нижнюю панель: кнопки действий, подсказка и строка состояния.
     *
     * @return нижняя панель
     */
    private Node buildBottomPanel() {
        waterButton = Ui.button("Набрать воды  +" + Config.WATER_PER_GATHER, "btnWater",
                () -> onHumanAction(Action.gatherWater()), "action-button", "action-water");
        irrigateButton = Ui.button("Полить рис  −" + Config.IRRIGATE_WATER_COST + " воды", "btnIrrigate",
                () -> onHumanAction(Action.irrigate()), "action-button", "action-field");
        buildButton = Ui.button("Построить дом  (рис " + Config.HOUSE_COST_RICE + ", вода "
                        + Config.HOUSE_COST_WATER + ", крестьянин " + Config.HOUSE_COST_PEASANTS + ")",
                "btnBuild", () -> onHumanAction(Action.buildHouse()), "action-button", "action-build");

        HBox actions = new HBox(10, waterButton, irrigateButton, buildButton);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(8, actions, hintLabel, statusLabel);
        box.getStyleClass().add("bottom-panel");
        return box;
    }

    // Обработка действий

    /**
     * Обрабатывает нажатие на клетку: пытается освоить её.
     *
     * @param cell нажатая клетка
     */
    private void onCellClicked(Cell cell) {
        onHumanAction(Action.expand(cell));
    }

    /**
     * Выполняет действие игрока и запускает ответный ход ИИ.
     * Если действие невозможно, причина записывается в журнал, а день не тратится.
     *
     * @param action действие игрока
     */
    private void onHumanAction(Action action) {
        if (busy || game.isOver()) return;

        int turn = session.displayTurn();
        ActionResult result = session.humanAct(action);
        if (!result.ok()) {
            addLog("Ход " + turn + ": не получилось — " + result.message());
            return;
        }
        addLog("Ход " + turn + ": " + result.message());

        busy = true;
        refresh();

        PauseTransition pause = new PauseTransition(AI_DELAY);
        pause.setOnFinished(e -> {
            if (getScene() == null || getScene().getRoot() != this) return;   // игрок ушёл в меню
            for (String line : session.finishDay()) addLog("Ход " + turn + ": " + line);
            busy = false;
            refresh();
            if (game.isOver()) showResult();
        });
        pause.play();
    }

    /** Показывает поверх игры экран победы или поражения. */
    private void showResult() {
        getChildren().add(new ResultPane(app, session));
    }

    /** Возвращает игрока в главное меню (с подтверждением, если партия идёт). */
    private void onMenuClicked() {
        if (game.isOver()) {
            app.showMainMenu();
            return;
        }
        ButtonType leave = new ButtonType("Выйти в меню", ButtonBar.ButtonData.OK_DONE);
        ButtonType stay = new ButtonType("Остаться", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Вернуться в главное меню? Текущая партия будет потеряна.", leave, stay);
        alert.setTitle("Выход в меню");
        alert.setHeaderText(null);
        if (app.getStage() != null) alert.initOwner(app.getStage());
        Optional<ButtonType> answer = alert.showAndWait();
        if (answer.isPresent() && answer.get() == leave) app.showMainMenu();
    }

    // Обновление экрана

    /**
     * Добавляет строку в журнал и прокручивает его вниз.
     *
     * @param line текст события
     */
    private void addLog(String line) {
        logView.getItems().add(line);
        logView.scrollTo(logView.getItems().size() - 1);
    }

    /** Обновляет на экране ресурсы, счётчик, клетки, кнопки и строку состояния. */
    private void refresh() {
        Player me = game.getHuman();
        chipValues.get("rice").setText(String.valueOf(me.getRice()));
        chipValues.get("water").setText(String.valueOf(me.getWater()));
        chipValues.get("field").setText(String.valueOf(me.getRiceField()));
        chipValues.get("peasants").setText(String.valueOf(me.peasantCount()));
        chipValues.get("houses").setText(String.valueOf(me.houseCount()));
        chipValues.get("irrigation").setText(me.isWatered() ? "активен" : (me.isPendingWater() ? "завтра" : "нет"));
        turnValue.setText(String.valueOf(session.displayTurn()));

        Set<Cell> expandable = new HashSet<>(session.expandableCells());
        for (int r = 0; r < map.getRows(); r++) {
            for (int c = 0; c < map.getCols(); c++) {
                updateCell(cells[r][c], map.get(r, c), expandable.contains(map.get(r, c)), me);
            }
        }

        boolean blocked = busy || game.isOver();
        waterButton.setDisable(blocked);
        irrigateButton.setDisable(blocked || !me.canIrrigate());
        buildButton.setDisable(blocked || !me.canBuildHouse());

        String irrigateTip;
        if (me.isPendingWater()) {
            irrigateTip = "Рис уже полит: эффект проявится в следующий день";
        } else {
            irrigateTip = "Нужно воды: " + Config.IRRIGATE_WATER_COST;
        }
        irrigateButton.setTooltip(new Tooltip(irrigateTip));

        buildButton.setTooltip(new Tooltip("Нужно: рис " + Config.HOUSE_COST_RICE + ", вода "
                + Config.HOUSE_COST_WATER + ", крестьян " + Config.HOUSE_COST_PEASANTS));

        statusLabel.setText("Цель: занять " + session.winTarget() + " из " + map.total()
                + " клеток   •   Ваша территория: " + map.count(me.getSide()));
    }

    /**
     * Обновляет вид одной клетки.
     *
     * @param b          кнопка клетки
     * @param cell       клетка карты
     * @param expandable можно ли сейчас освоить клетку
     * @param me         игрок
     */
    private void updateCell(Button b, Cell cell, boolean expandable, Player me) {
        VBox graphic = (VBox) b.getGraphic();
        Label big = (Label) graphic.getChildren().get(0);
        Label small = (Label) graphic.getChildren().get(1);
        String where = "Клетка " + cell;
        String style;
        switch (cell.getOwner()) {
            case PLAYER -> {
                style = "cell-player";
                big.setText("Вы");
                small.setText("");
                b.getTooltip().setText(where + ": ваша территория");
            }
            case AI -> {
                style = "cell-ai";
                big.setText("ИИ");
                small.setText("");
                b.getTooltip().setText(where + ": территория ИИ");
            }
            default -> {
                big.setText(String.valueOf(cell.getCost()));
                small.setText("крест.");
                boolean affordable = me.peasantCount() >= cell.getCost();
                if (expandable) {
                    style = affordable ? "cell-open" : "cell-poor";
                    b.getTooltip().setText(where + ": освоить за " + cell.getCost() + " крест."
                            + (affordable ? "" : " (пока не хватает крестьян)"));
                } else {
                    style = "cell-free";
                    b.getTooltip().setText(where + ": цена " + cell.getCost()
                            + " крест. (сначала займите соседнюю клетку)");
                }
            }
        }
        b.getStyleClass().setAll("cell", style);
        b.setDisable(!expandable || game.isOver());
    }
}
