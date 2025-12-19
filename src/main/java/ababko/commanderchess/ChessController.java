/*
package ababko.commanderchess;

import ababko.commanderchess.model.*;
import ababko.commanderchess.movement_input.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.TextField;
import javafx.scene.paint.*;
import javafx.scene.text.*;

import java.net.URL;
import java.util.Random;
import java.util.ResourceBundle;
import java.util.function.Consumer;

public class ChessController implements Initializable {
    @FXML
    private Canvas canvas;
    @FXML
    private TextFlow textFlow;
    @FXML
    private Button gameButton;
    @FXML
    private Button nextTurnButton;

    private final String endGameText = "Завершить игру";
    private String newGameText;

    @FXML
    private ColorPicker player1Color;
    @FXML
    private ColorPicker player2Color;
    @FXML
    private TextField player1Name;
    @FXML
    private TextField player2Name;

    private GameManager gameManager;
    private PartyGame currentGame;

    private Drawer drawer;
    private MouseHandler mouseHandler;

    private FieldDrawingData fieldDrawingData;

    private UISelectionData selectionData = new UISelectionData();

    private MovementInputHandler movementInputHandler;

    @Override
    @FXML
    public void initialize(URL url, ResourceBundle resourceBundle) {
        gameManager = new GameManager();

        fieldDrawingData = new FieldDrawingData(canvas);

        drawer = new Drawer(fieldDrawingData, canvas.getGraphicsContext2D());
        drawer.draw(null);

        movementInputHandler = new MovementInputHandler(() -> this.currentGame);
        movementInputHandler.addFigureToMoveSelectedEventListener(args -> {
            this.selectionData.setAvailable(args.getAvailableToMove());
            drawer.draw(selectionData);
        });
        movementInputHandler.addSelectionResetEventEventListener(() -> {
            this.selectionData.setAvailable(null);
            drawer.draw(selectionData);
        });
        movementInputHandler.addMoveCompletedEventListener(args -> {
            handleMoveCompleted(args);
        });

        mouseHandler = new MouseHandler(fieldDrawingData, canvas);
        mouseHandler.addFieldNodeHoveredEventListener(args -> {
            selectionEventHandler(args, this::hoverNode, false);
        });
        mouseHandler.addFieldNodeClickedEventListener(args -> {
            movementInputHandler.handleSelection(new NodePos(args.getPosX(), args.getPosY()),
                    (canSelect) -> {
                        selectionEventHandler(args, this::selectNode, !canSelect);
                    });
        });

        newGameText = gameButton.getText();
        nextTurnButton.setVisible(false);
        nextTurnButton.setManaged(false);
    }

    private void handleMoveCompleted(MoveCompletedEventArgs args) {
        // Перерисовываем поле
        drawer.draw(selectionData);

        // Выводим информацию о ходе
        if (args.getMoveResult().getCapturedFigure() != null) {
            System.out.println("Захвачена фигура: " +
                    args.getMoveResult().getCapturedFigure().getFigure().getFigureType());
        }
        if (args.getMoveResult().isHeadquartersDestroyed()) {
            System.out.println("Штаб уничтожен!");
        }
        if (args.getMoveResult().isMovingFigureDestroyed()) {
            System.out.println("Атакующая фигура уничтожена!");
        }

        // Проверяем условия победы
        if (currentGame.isGameOver()) {
            Player winner = currentGame.getWinner();
            endGame("Победа игрока " + winner.getName() + "!");
            return;
        }

        // АВТОМАТИЧЕСКИ переходим к следующему ходу
        nextTurn();
    }

    @FXML
    public void nextTurnButtonPressed(ActionEvent event) {
        nextTurn();
        nextTurnButton.setVisible(false);
        nextTurnButton.setManaged(false);
    }

    private void selectionEventHandler(FieldNodeSelectedEventArgs args,
                                       Consumer<NodePos> callback, boolean canNotSelect) {
        if (currentGame == null)
            return;

        int x = args.getPosX();
        int y = args.getPosY();

        if (canNotSelect || x < 0 || y < 0 ||
                x >= FieldData.FIELD_NODES_X || y >= FieldData.FIELD_NODES_Y) {
            callback.accept(null);
        } else {
            callback.accept(new NodePos(args.getPosX(), args.getPosY()));
        }
        drawer.draw(this.selectionData);
    }

    private void selectNode(NodePos nodePos) {
        selectionData.setSelectedPos(nodePos);
    }

    private void hoverNode(NodePos nodePos) {
        selectionData.setHoverPos(nodePos);
    }

    private void newGame() {
        Color p1Color = player1Color.getValue();
        Color p2Color = player2Color.getValue();

        String p1Name = player1Name.getText();
        String p2Name = player2Name.getText();

        if (p1Name.isBlank())
            p1Name = "Player 1";
        if (p2Name.isBlank())
            p2Name = "Player 2";

        Random rnd = new Random();
        while (p1Color.equals(p2Color)) {
            p2Color = new Color(rnd.nextDouble(), rnd.nextDouble(), rnd.nextDouble(), 1);
        }

        player1Color.setValue(p1Color);
        player2Color.setValue(p2Color);
        player1Name.setText(p1Name);
        player2Name.setText(p2Name);

        fixNewGameControls();

        currentGame = gameManager.newGame(p1Name, p1Color, p2Name, p2Color);
        drawer.setFiguresDataSupplier(() -> {
            return currentGame.getFieldData();
        });
        currentGame.startGame();
        nextTurn();
    }

    private void resetSelectionsUI() {
        this.selectionData = new UISelectionData();
        drawer.draw(this.selectionData);
    }

    private void endGame(String endGameMessage) {
        resetSelectionsUI();

        drawer.setFiguresDataSupplier(() -> null);

        currentGame = null;
        setEndGameUI(endGameMessage);
    }

    private void setEndGameUI(String endGameMessage) {
        textFlow.getChildren().clear();
        textFlow.getChildren().add(new Text(endGameMessage));
        unfixNewGameControls();
        nextTurnButton.setVisible(false);
        nextTurnButton.setManaged(false);
    }

    @FXML
    public void gameButtonPressed(ActionEvent event) {
        if (currentGame == null)
            newGame();
        else
            endGame("Игра завершена досрочно. Никто не победил");
    }

    private void nextTurn() {
        updateTurnUI(currentGame.nextTurn());
        drawer.draw(selectionData);
    }

    private Font toBoldFont(Font font) {
        return Font.font(font.getName(), FontWeight.BOLD, font.getSize());
    }

    private void updateTurnUI(TurnData turnData) {
        textFlow.getChildren().clear();
        Text t1 = new Text("Ход " + turnData.getTurnNumber() + ". ");
        Text t2 = new Text(turnData.getPlayer().getName());
        t2.setFont(toBoldFont(t2.getFont()));

        textFlow.getChildren().add(t1);
        textFlow.getChildren().add(t2);
    }

    private void setDisableNewGameControls(boolean value) {
        player1Color.setDisable(value);
        player2Color.setDisable(value);
        player1Name.setDisable(value);
        player2Name.setDisable(value);
    }

    private void fixNewGameControls() {
        setDisableNewGameControls(true);
        gameButton.setText(endGameText);
    }

    private void unfixNewGameControls() {
        setDisableNewGameControls(false);
        gameButton.setText(newGameText);
    }
}*/
package ababko.commanderchess;

import ababko.commanderchess.model.*;
import ababko.commanderchess.movement_input.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.TextField;
import javafx.scene.paint.*;
import javafx.scene.text.*;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.function.Consumer;

/**
 * Главный контроллер - связывает модель, представление и обработку ввода.
 * Ключевые методы:
 * - initialize: настройка всех компонентов и подписка на события
 * - handleMoveCompleted: обработка завершения хода, проверка победы
 * - newGame: создание новой игры
 * - nextTurn: переключение хода
 * - showVictoryDialog: модальное окно победы
 */

public class ChessController implements Initializable {
    @FXML
    private Canvas canvas;
    @FXML
    private TextFlow textFlow;
    @FXML
    private Button gameButton;
    @FXML
    private Button nextTurnButton;

    private final String endGameText = "Завершить игру";
    private String newGameText;

    @FXML
    private ColorPicker player1Color;
    @FXML
    private ColorPicker player2Color;
    @FXML
    private TextField player1Name;
    @FXML
    private TextField player2Name;

    private GameManager gameManager;
    private PartyGame currentGame;

    private Drawer drawer;
    private MouseHandler mouseHandler;

    private FieldDrawingData fieldDrawingData;

    private UISelectionData selectionData = new UISelectionData();

    private MovementInputHandler movementInputHandler;

    @Override
    @FXML
    public void initialize(URL url, ResourceBundle resourceBundle) {
        gameManager = new GameManager();

        fieldDrawingData = new FieldDrawingData(canvas);

        drawer = new Drawer(fieldDrawingData, canvas.getGraphicsContext2D());
        drawer.draw(null);

        movementInputHandler = new MovementInputHandler(() -> this.currentGame);
        movementInputHandler.addFigureToMoveSelectedEventListener(args -> {
            this.selectionData.setAvailable(args.getAvailableToMove());
            drawer.draw(selectionData);
        });
        movementInputHandler.addSelectionResetEventEventListener(() -> {
            this.selectionData.setAvailable(null);
            drawer.draw(selectionData);
        });
        movementInputHandler.addMoveCompletedEventListener(args -> {
            handleMoveCompleted(args);
        });

        mouseHandler = new MouseHandler(fieldDrawingData, canvas);
        mouseHandler.addFieldNodeHoveredEventListener(args -> {
            selectionEventHandler(args, this::hoverNode, false);
        });
        mouseHandler.addFieldNodeClickedEventListener(args -> {
            movementInputHandler.handleSelection(new NodePos(args.getPosX(), args.getPosY()),
                    (canSelect) -> {
                        selectionEventHandler(args, this::selectNode, !canSelect);
                    });
        });

        newGameText = gameButton.getText();
        nextTurnButton.setVisible(false);
        nextTurnButton.setManaged(false);
    }

    private void handleMoveCompleted(MoveCompletedEventArgs args) {
        drawer.draw(selectionData);

        if (args.getMoveResult().getCapturedFigure() != null) {
            System.out.println("Захвачена фигура: " +
                    args.getMoveResult().getCapturedFigure().getFigure().getFigureType());
        }
        if (args.getMoveResult().isHeadquartersDestroyed()) {
            System.out.println("Штаб уничтожен!");
        }
        if (args.getMoveResult().isMovingFigureDestroyed()) {
            System.out.println("Атакующая фигура уничтожена!");
        }

        nextTurn();

        if (currentGame.isGameOver()) {
            Player winner = currentGame.getWinner();
            showVictoryDialog(winner);
            return;
        }
    }

    private void showVictoryDialog(Player winner) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Игра окончена");
        alert.setHeaderText("Победа!");
        alert.setContentText("Победил игрок: " + winner.getName());

        alert.showAndWait();

        endGame("Победа игрока " + winner.getName() + "!");
    }

    @FXML
    public void nextTurnButtonPressed(ActionEvent event) {
        nextTurn();
        nextTurnButton.setVisible(false);
        nextTurnButton.setManaged(false);
    }

    private void selectionEventHandler(FieldNodeSelectedEventArgs args,
                                       Consumer<NodePos> callback, boolean canNotSelect) {
        if (currentGame == null)
            return;

        int x = args.getPosX();
        int y = args.getPosY();

        if (canNotSelect || x < 0 || y < 0 ||
                x >= FieldData.FIELD_NODES_X || y >= FieldData.FIELD_NODES_Y) {
            callback.accept(null);
        } else {
            callback.accept(new NodePos(args.getPosX(), args.getPosY()));
        }
        drawer.draw(this.selectionData);
    }

    private void selectNode(NodePos nodePos) {
        selectionData.setSelectedPos(nodePos);
    }

    private void hoverNode(NodePos nodePos) {
        selectionData.setHoverPos(nodePos);
    }

    private void newGame() {
        Color p1Color = player1Color.getValue();
        Color p2Color = player2Color.getValue();

        String p1Name = player1Name.getText();
        String p2Name = player2Name.getText();

        if (p1Name.isBlank()) {
            p1Name = "Игрок 1";
        }
        if (p2Name.isBlank()) {
            p2Name = "Игрок 2";
        }

        if (p1Name.equals(p2Name)) {
            p2Name = p2Name + " (2)";
        }

        if (p1Color.equals(p2Color)) {
            p2Color = Color.RED;
        }

        player1Color.setValue(p1Color);
        player2Color.setValue(p2Color);
        player1Name.setText(p1Name);
        player2Name.setText(p2Name);

        fixNewGameControls();

        currentGame = gameManager.newGame(p1Name, p1Color, p2Name, p2Color);
        drawer.setFiguresDataSupplier(() -> {
            return currentGame.getFieldData();
        });
        currentGame.startGame();
        nextTurn();
    }

    private void resetSelectionsUI() {
        this.selectionData = new UISelectionData();
        drawer.draw(this.selectionData);
    }

    private void endGame(String endGameMessage) {
        resetSelectionsUI();

        drawer.setFiguresDataSupplier(() -> null);

        currentGame = null;
        setEndGameUI(endGameMessage);
    }

    private void setEndGameUI(String endGameMessage) {
        textFlow.getChildren().clear();
        textFlow.getChildren().add(new Text(endGameMessage));
        unfixNewGameControls();
        nextTurnButton.setVisible(false);
        nextTurnButton.setManaged(false);
    }

    @FXML
    public void gameButtonPressed(ActionEvent event) {
        if (currentGame == null)
            newGame();
        else
            endGame("Игра завершена досрочно. Никто не победил");
    }

    private void nextTurn() {
        updateTurnUI(currentGame.nextTurn());
        drawer.draw(selectionData);
    }

    private Font toBoldFont(Font font) {
        return Font.font(font.getName(), FontWeight.BOLD, font.getSize());
    }

    private void updateTurnUI(TurnData turnData) {
        textFlow.getChildren().clear();
        Text t1 = new Text("Ход " + turnData.getTurnNumber() + ". ");
        Text t2 = new Text(turnData.getPlayer().getName());
        t2.setFont(toBoldFont(t2.getFont()));

        textFlow.getChildren().add(t1);
        textFlow.getChildren().add(t2);
    }

    private void setDisableNewGameControls(boolean value) {
        player1Color.setDisable(value);
        player2Color.setDisable(value);
        player1Name.setDisable(value);
        player2Name.setDisable(value);
    }

    private void fixNewGameControls() {
        setDisableNewGameControls(true);
        gameButton.setText(endGameText);
    }

    private void unfixNewGameControls() {
        setDisableNewGameControls(false);
        gameButton.setText(newGameText);
    }
}