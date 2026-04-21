
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;

public class GuiClient extends Application {

	Client clientConnection;
	String currentUsername;
	String myColor;
	String opponentName;
	GameController gameController;
	Stage primaryStage;
	ChatPanel chatPanel;

	TextField usernameField;
	Button joinButton;
	ListView<String> globalChatList = new ListView<>();
	Label turnLabel;
	Label opponentTurnLabel;

	public static void main(String[] args) { launch(args); }

	@Override
	public void start(Stage primaryStage) {
		this.primaryStage = primaryStage;
		setupNetworkConnection();

		usernameField = new TextField();
		usernameField.setPromptText("Enter username");
		joinButton = new Button("Join");
		joinButton.setOnAction(e -> {
			if (!usernameField.getText().trim().isEmpty()) {
				currentUsername = usernameField.getText().trim();
				Message msg = new Message("set_username");
				msg.setSender(currentUsername);
				clientConnection.send(msg);
			}
		});

		primaryStage.setScene(new Scene(createInitialLoginGui(), 400, 700));
		primaryStage.setTitle("Checkers - UIC CS 342");
		primaryStage.show();

		primaryStage.setOnCloseRequest(t -> {
			Platform.exit();
			System.exit(0);
		});
	}

	private void setupNetworkConnection() {
		clientConnection = new Client(data -> {
			Platform.runLater(() -> {
				if (data instanceof Message) handleServerMessage((Message) data);
			});
		});
		clientConnection.start();
	}

	private void handleServerMessage(Message msg) {
		switch (msg.getType()) {
			case "username_response":
				if (msg.isSuccess()) {
					usernameField.setDisable(true);
					joinButton.setDisable(true);
				}
				break;
			case "match_found":
				myColor = msg.getText();
				opponentName = msg.getOpponentName();
				switchToLobbyScene(currentUsername, msg.getOpponentName(), myColor.equals("red"));
				break;
			case "begin_game_now":
				switchToGameScene();
				gameController.setMyColor(myColor);
				gameController.setMyTurn(msg.isYourTurn());
				updateTurnLabel(msg.isYourTurn());
				break;
			case "move":
				if (gameController != null && !msg.getSender().equals(currentUsername)) {
					gameController.applyOpponentMove(msg.getFromRow(), msg.getFromCol(), msg.getToRow(), msg.getToCol());
				}
				break;
			case "your_turn":
				if (gameController != null) gameController.setMyTurn(true);
				updateTurnLabel(true);
				break;
			case "wait_turn":
				if (gameController != null) gameController.setMyTurn(false);
				updateTurnLabel(false);
				break;
			case "chat_all":
				if (chatPanel != null) {
					boolean isMe = msg.getSender().equals(currentUsername);
					chatPanel.addMessage(msg.getSender(), msg.getText(), isMe);
				}
				break;
		}
	}

	public VBox createInitialLoginGui() {
		VBox box = new VBox(20, new Label("Login"), usernameField, joinButton, new Label("Global Chat"), globalChatList);
		box.setStyle("-fx-background-color: #F5EDE4; -fx-padding: 30;");
		return box;
	}

	public void switchToLobbyScene(String p1Name, String p2Name, boolean isRed) {
		StackPane root = new StackPane();
		root.setStyle("-fx-background-color: #F5EDE4;");

		VBox card = new VBox(40);
		card.setMaxSize(850, 650);
		card.setAlignment(Pos.CENTER);
		card.setStyle("-fx-background-color: white; -fx-background-radius: 40; " +
				"-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.25), 12, 0, 12, 12);");

		Label title = new Label("Checkers Game");
		title.setStyle("-fx-font-family: 'Manrope'; -fx-font-weight: 800; -fx-font-size: 48; -fx-text-fill: #AE8367;");

		HBox vs = new HBox(40, createPlayerBox(p1Name, "🎮", "#9F86F9"), new Label("vs"), createPlayerBox(p2Name, "👾", "#86A2F9"));
		vs.setAlignment(Pos.CENTER);

		Button startBtn = new Button("Start Game →");
		startBtn.setStyle("-fx-background-color: #AE8367; -fx-text-fill: white; -fx-font-size: 24; -fx-background-radius: 40;");
		startBtn.setPrefSize(300, 60);
		startBtn.setOnAction(e -> {
			Message m = new Message("player_ready");
			m.setSender(currentUsername);
			clientConnection.send(m);
			startBtn.setDisable(true);
			startBtn.setText("Waiting...");
		});

		card.getChildren().addAll(title, vs, startBtn);
		root.getChildren().add(card);
		primaryStage.setScene(new Scene(root, 1200, 800));
	}

	private VBox createPlayerBox(String name, String emoji, String color) {
		VBox box = new VBox(15);
		box.setAlignment(Pos.CENTER);
		StackPane icon = new StackPane(new Label(emoji));
		icon.setPrefSize(120, 120);
		icon.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 20;");
		box.getChildren().addAll(icon, new Label(name));
		return box;
	}

	public void switchToGameScene() {
		CheckersBoard board = new CheckersBoard();
		gameController = new GameController(board, clientConnection, currentUsername, this);
		board.setGameController(gameController);
		board.redrawBoard();
		board.setMaxSize(300, 300);

		BorderPane layout = new BorderPane();
		layout.setStyle("-fx-background-color: #F5EDE4;");

		// --- TOP BAR ---
		HBox topBar = new HBox(30);
		topBar.setAlignment(Pos.CENTER_LEFT);
		topBar.setPrefHeight(70);
		topBar.setStyle("-fx-background-color: #AE8367; -fx-padding: 0 30;");

		Circle topAvatar = new Circle(22);
		topAvatar.setFill(Color.web("#9F86F9"));
		Label topName = new Label(currentUsername);
		topName.setStyle("-fx-font-family: 'Manrope'; -fx-font-weight: 700; -fx-font-size: 20; -fx-text-fill: white;");
		HBox leftUser = new HBox(10, topAvatar, topName);
		leftUser.setAlignment(Pos.CENTER_LEFT);

		Label title = new Label("Checkers Game");
		title.setStyle("-fx-font-family: 'Manrope'; -fx-font-weight: 800; -fx-font-size: 36; -fx-text-fill: white;");

		Region spacer1 = new Region(); HBox.setHgrow(spacer1, Priority.ALWAYS);
		Region spacer2 = new Region(); HBox.setHgrow(spacer2, Priority.ALWAYS);

		Button addFriendsBtn = createNavButton("Add Friends");
		Button howToPlayBtn = createNavButton("How to Play");
		Button menuBtn = createNavButton("Menu");

		topBar.getChildren().addAll(leftUser, spacer1, title, spacer2, addFriendsBtn, howToPlayBtn, menuBtn);

		// --- LEFT SIDE PANEL ---
		VBox sidePanel = new VBox(10);
		sidePanel.setPadding(new Insets(30, 10, 20, 10));
		sidePanel.setMaxWidth(280);
		sidePanel.setAlignment(Pos.TOP_CENTER);
		sidePanel.getChildren().addAll(
				createPlayerCard(currentUsername, "Player one", myColor.equals("red") ? "Red" : "Blue", "0", true),
				createPlayerCard(opponentName, "Player two", myColor.equals("red") ? "Blue" : "Red", "0", false)
		);

		// --- CHAT PANEL ---
		chatPanel = new ChatPanel();

		VBox chatWrapper = new VBox(chatPanel);
		chatWrapper.setAlignment(Pos.CENTER);
		chatWrapper.setPadding(new Insets(20, 15, 20, 0));
		VBox.setVgrow(chatWrapper, Priority.ALWAYS);
		VBox.setVgrow(chatPanel, Priority.ALWAYS);
		chatWrapper.setMaxHeight(Double.MAX_VALUE);

		chatPanel.setMaxHeight(500);
		chatPanel.setPrefHeight(500);

		BorderPane.setAlignment(chatWrapper, Pos.CENTER_RIGHT);
		BorderPane.setMargin(chatWrapper, new Insets(20, 15, 20, 0));
		layout.setRight(chatWrapper);

		chatPanel.getSendButton().setOnAction(e -> {
			String msgText = chatPanel.getMessage();
			if (!msgText.isEmpty()) {
				Message m = new Message("chat_all");
				m.setSender(currentUsername);
				m.setText(msgText);
				clientConnection.send(m);
			}
		});

		// --- BOARD with padding ---
		VBox boardWrapper = new VBox(board);
		boardWrapper.setAlignment(Pos.CENTER);
		boardWrapper.setPadding(new Insets(20, 20, 0, 20));
		VBox.setVgrow(boardWrapper, Priority.ALWAYS);

		// --- BOTTOM BUTTONS aligned under board ---
		Button undoBtn = new Button("Undo Move");
		undoBtn.setStyle(
				"-fx-background-color: #F5C6C6;" +
						"-fx-text-fill: #333;" +
						"-fx-font-family: 'Manrope';" +
						"-fx-font-size: 16;" +
						"-fx-font-weight: 600;" +
						"-fx-background-radius: 20;" +
						"-fx-padding: 12 35;" +
						"-fx-cursor: hand;"
		);

		Button newGameBtn = new Button("New Game");
		newGameBtn.setStyle(
				"-fx-background-color: #C6F5D0;" +
						"-fx-text-fill: #333;" +
						"-fx-font-family: 'Manrope';" +
						"-fx-font-size: 16;" +
						"-fx-font-weight: 600;" +
						"-fx-background-radius: 20;" +
						"-fx-padding: 12 35;" +
						"-fx-cursor: hand;"
		);

		HBox bottomBar = new HBox(20, undoBtn, newGameBtn);
		bottomBar.setAlignment(Pos.CENTER);
		bottomBar.setPadding(new Insets(15));

		// Board + buttons together in center
		VBox centerSection = new VBox(0, boardWrapper, bottomBar);
		centerSection.setAlignment(Pos.CENTER);
		centerSection.setFillWidth(true);
		HBox.setHgrow(centerSection, Priority.ALWAYS);

		// --- TIMER LABEL ---
		Label timerLabel = new Label("⏱ 00:00");
		timerLabel.setStyle(
				"-fx-font-family: 'Manrope';" +
						"-fx-font-size: 20;" +
						"-fx-font-weight: 700;" +
						"-fx-text-fill: #333;"
		);

		// --- ASSEMBLE ---
		layout.setTop(topBar);
		layout.setLeft(sidePanel);
		layout.setCenter(centerSection);
		layout.setRight(chatWrapper);
		layout.setBottom(null);

		StackPane rootStack = new StackPane(layout, timerLabel);
		StackPane.setAlignment(timerLabel, Pos.BOTTOM_LEFT);
		StackPane.setMargin(timerLabel, new Insets(0, 0, 20, 20));

		primaryStage.setScene(new Scene(rootStack, 1400, 850));
		primaryStage.setMaximized(true);
	}

	private void updateTurnLabel(boolean isMyTurn) {
		if (turnLabel != null) {
			turnLabel.setVisible(isMyTurn);
		}
		if (opponentTurnLabel != null) {
			opponentTurnLabel.setText("Opponent's Turn");
			opponentTurnLabel.setStyle(
					"-fx-font-family: 'Manrope';" +
							"-fx-font-size: 14px;" +
							"-fx-font-weight: 600;" +
							"-fx-text-fill: #9E9E9E;" +
							"-fx-background-color: #E0E0E0;" +
							"-fx-border-color: #9E9E9E;" +
							"-fx-border-width: 2;" +
							"-fx-border-radius: 20;" +
							"-fx-background-radius: 20;" +
							"-fx-padding: 6 18;"
			);
			opponentTurnLabel.setVisible(!isMyTurn);
		}
	}

	private VBox createPlayerCard(String name, String playerLabel, String color, String score, boolean isMyCard) {
		Circle avatar = new Circle(35);
		avatar.setFill(Color.web(color.equalsIgnoreCase("Red") ? "#9F86F9" : "#86A2F9"));

		VBox content = new VBox(6);
		content.setAlignment(Pos.CENTER);
		content.setPrefWidth(220);
		content.setMinWidth(220);
		content.setPadding(new Insets(20, 15, 30, 15));
		content.setStyle(
				"-fx-background-color: #F5EDE4;" +
						"-fx-border-color: #AE8367;" +
						"-fx-border-width: 2;" +
						"-fx-border-radius: 15;" +
						"-fx-background-radius: 15;"
		);

		Label colorLabel = new Label(color);
		colorLabel.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 13px; -fx-text-fill: #000000;");
		colorLabel.setMaxWidth(Double.MAX_VALUE);
		colorLabel.setAlignment(Pos.CENTER_LEFT);

		Label usernameLabel = new Label(name);
		usernameLabel.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 28px; -fx-font-weight: 700; -fx-text-fill: #000000;");

		Label roleLabel = new Label(playerLabel);
		roleLabel.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 13px; -fx-text-fill: #000000;");

		Label scoreLabel = new Label(score);
		scoreLabel.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 26px; -fx-font-weight: 500; -fx-text-fill: #000000;");

		content.getChildren().addAll(colorLabel, usernameLabel, roleLabel, scoreLabel);

		Label badge = new Label(isMyCard ? "Your Turn" : "Opponent's Turn");
		badge.setPrefWidth(160);
		badge.setAlignment(Pos.CENTER);
		badge.setStyle(
				"-fx-font-family: 'Manrope';" +
						"-fx-font-size: 14px;" +
						"-fx-font-weight: 600;" +
						"-fx-text-fill: #DFA916;" +
						"-fx-background-color: #F9ECC7;" +
						"-fx-border-color: #DFA916;" +
						"-fx-border-width: 2;" +
						"-fx-border-radius: 20;" +
						"-fx-background-radius: 20;" +
						"-fx-padding: 6 18;"
		);
		badge.setVisible(false);

		if (isMyCard) {
			turnLabel = badge;
		} else {
			opponentTurnLabel = badge;
		}

		StackPane stack = new StackPane();
		StackPane.setAlignment(avatar, Pos.TOP_RIGHT);
		StackPane.setMargin(avatar, new Insets(-15, -15, 0, 0));
		StackPane.setAlignment(badge, Pos.BOTTOM_CENTER);
		StackPane.setMargin(badge, new Insets(0, 0, -18, 0));

		stack.getChildren().addAll(content, avatar, badge);
		stack.setMinWidth(220);
		stack.setMaxWidth(220);

		VBox wrapper = new VBox(stack);
		wrapper.setPadding(new Insets(15, 0, 25, 0));
		return wrapper;
	}

	private Button createStyledBtn(String text) {
		Button btn = new Button(text);
		btn.setStyle("-fx-background-color: white; -fx-border-color: #AE8367; -fx-border-radius: 10;");
		return btn;
	}

	public void showEndScreen(String winner) {
		Label l = new Label(winner + " Wins!");
		l.setStyle("-fx-font-size: 50;");
		VBox v = new VBox(30, l, new Button("Quit"));
		v.setAlignment(Pos.CENTER);
		primaryStage.setScene(new Scene(v, 600, 400));
	}

	private Button createNavButton(String text) {
		Button btn = new Button(text);
		// Matching your CSS: background #FFFFFF, border #AE8367, radius 20px
		btn.setStyle(
				"-fx-background-color: white; " +
						"-fx-text-fill: black; " +
						"-fx-font-family: 'Manrope'; " +
						"-fx-font-weight: 500; " +
						"-fx-font-size: 18; " +
						"-fx-background-radius: 20; " +
						"-fx-border-color: #AE8367; " +
						"-fx-border-radius: 20; " +
						"-fx-border-width: 2; " +
						"-fx-padding: 10 25; " +
						"-fx-cursor: hand;"
		);

		// Hover effect to match "hover:bg-accent"
		btn.setOnMouseEntered(e -> btn.setStyle(btn.getStyle() + "-fx-background-color: #F5EDE4;"));
		btn.setOnMouseExited(e -> btn.setStyle(btn.getStyle() + "-fx-background-color: white;"));

		return btn;
	}
}
