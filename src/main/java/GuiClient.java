import java.util.HashMap;
import java.util.ArrayList;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

public class GuiClient extends Application {

	TextField c1;
	Button b1;

	TextField usernameField;
	Button joinButton;

	HashMap<String, Scene> sceneMap;
	VBox clientBox;
	Client clientConnection;

	String currentUsername;

	ListView<String> listItems2;
	ListView<String> usersList;

	TextField groupNameField;
	Button createGroupButton;
	ListView<String> groupsList;
	Stage primaryStage;
	Button testGameButton;//
	GameController gameController;// add this line


	public static void main(String[] args) {
		launch(args);
	}

	@Override

	public void start(Stage primaryStage) throws Exception {

		listItems2 = new ListView<>();
		usersList = new ListView<>();
		groupsList = new ListView<>();
		this.primaryStage = primaryStage;


		testGameButton = new Button("Test Game");
		testGameButton.setOnAction(e -> switchToGameScene());

		usersList.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

		groupNameField = new TextField();
		groupNameField.setPromptText("Enter group name");

		createGroupButton = new Button("Create Group");
		try {
		clientConnection = new Client(data -> {
			Platform.runLater(() -> {
				if (data instanceof Message) {
					Message msg = (Message) data;

					if (msg.getType().equals("username_response")) {
						listItems2.getItems().add(msg.getText());

						if (msg.isSuccess()) {
							currentUsername = usernameField.getText();
							usernameField.setDisable(true);
							joinButton.setDisable(true);
						}
					}
					else if (msg.getType().equals("chat_all")) {
						listItems2.getItems().add("[All] " + msg.getSender() + ": " + msg.getText());
					}
					else if (msg.getType().equals("chat_private")) {
						listItems2.getItems().add("[Private] " + msg.getSender() + ": " + msg.getText());
					}
					else if (msg.getType().equals("server_notice")) {
						listItems2.getItems().add(msg.getText());

					}
					else if (msg.getType().equals("user_list")) {
						usersList.getItems().clear();
						usersList.getItems().addAll(msg.getUsers());
					}else if (msg.getType().equals("move")) {
						// opponent made a move, update our board
						gameController.applyOpponentMove(
								msg.getFromRow(), msg.getFromCol(),
								msg.getToRow(), msg.getToCol()
						);
					}

					else if (msg.getType().equals("group_created")) {
						listItems2.getItems().add("Group created: " + msg.getGroup());
						if (!groupsList.getItems().contains(msg.getGroup())) {
							groupsList.getItems().add(msg.getGroup());
						}
						//if two player matched match then switch to gamesence
					}else if (msg.getType().equals("game_start")) {
						switchToGameScene();
					}
					else if (msg.getType().equals("chat_group")) {
						listItems2.getItems().add("[Group " + msg.getGroup() + "] " + msg.getSender() + ": " + msg.getText());
					}
					else if (msg.getType().equals("error")) {
						listItems2.getItems().add(msg.getText());
					}
					else {
						listItems2.getItems().add(msg.toString());
					}
				} else {
					listItems2.getItems().add(data.toString());
				}
			});
		});



		clientConnection.start();
	} catch(Exception e) {
		System.out.println("No server, continuing without network");
	}

		c1 = new TextField();
		b1 = new Button("Send");

		usernameField = new TextField();
		usernameField.setPromptText("Enter username");

		joinButton = new Button("Join");
		joinButton.setOnAction(e -> {
			if (usernameField.getText().trim().isEmpty()) {
				listItems2.getItems().add("Enter a username.");
				return;
			}

			Message msg = new Message("set_username");
			msg.setSender(usernameField.getText().trim());
			clientConnection.send(msg);
		});

		createGroupButton.setOnAction(e -> {
			if (currentUsername == null || currentUsername.isEmpty()) {
				listItems2.getItems().add("Pick a username first.");
				return;
			}

			String groupName = groupNameField.getText().trim();
			if (groupName.isEmpty()) {
				listItems2.getItems().add("Enter a group name please.");
				return;
			}

			ArrayList<String> selectedUsers =
					new ArrayList<>(usersList.getSelectionModel().getSelectedItems());

			if (!selectedUsers.contains(currentUsername)) {
				selectedUsers.add(currentUsername);
			}

			Message msg = new Message("group_create");
			msg.setSender(currentUsername);
			msg.setGroupName(groupName);
			msg.setUsers(selectedUsers);

			clientConnection.send(msg);
			groupNameField.clear();
		});

		b1.setOnAction(e -> {
			if (currentUsername == null || currentUsername.isEmpty()) {
				listItems2.getItems().add("Pick a username first.");
				return;
			}

			if (c1.getText().trim().isEmpty()) {
				return;
			}

			String selectedUser = usersList.getSelectionModel().getSelectedItem();
			String selectedGroup = groupsList.getSelectionModel().getSelectedItem();

			Message msg;

			if (selectedGroup != null) {
				msg = new Message("chat_group");
				msg.setGroupName(selectedGroup);
			}
			else if (selectedUser != null && !selectedUser.equals(currentUsername)) {
				msg = new Message("chat_private");
				msg.setRecipient(selectedUser);
			}
			else {
				msg = new Message("chat_all");
			}

			msg.setSender(currentUsername);
			msg.setText(c1.getText());

			clientConnection.send(msg);
			c1.clear();
		});

		sceneMap = new HashMap<>();
		sceneMap.put("client", createClientGui());



		primaryStage.setOnCloseRequest(new EventHandler<WindowEvent>() {
			@Override
			public void handle(WindowEvent t) {
				Platform.exit();
				System.exit(0);
			}
		});

		switchToGameScene();
		primaryStage.setTitle("Checkers");
		primaryStage.show();
	}

	public Scene createClientGui() {
		clientBox = new VBox(10,
				testGameButton,
				usernameField,
				joinButton,

				usersList,
				groupNameField,
				createGroupButton,
				groupsList,
				c1,
				b1,
				listItems2);

		clientBox.setStyle("-fx-background-color: blue;" + "-fx-font-family: 'serif';");
		return new Scene(clientBox, 400, 700);
	}
	public void switchToGameScene() {

		// player 1 card
		Label p1Color = new Label("Red");
		p1Color.setMaxWidth(Double.MAX_VALUE);
		p1Color.setAlignment(javafx.geometry.Pos.CENTER);

		Label p1Name = new Label(currentUsername);
		p1Name.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
		p1Name.setMaxWidth(Double.MAX_VALUE);
		p1Name.setAlignment(javafx.geometry.Pos.CENTER);

		Label p1Role = new Label("Player one");
		p1Role.setMaxWidth(Double.MAX_VALUE);
		p1Role.setAlignment(javafx.geometry.Pos.CENTER);

		Label p1Score = new Label("0");
		p1Score.setMaxWidth(Double.MAX_VALUE);
		p1Score.setAlignment(javafx.geometry.Pos.CENTER);


		Label p1Turn = new Label("Your Turn");
		p1Turn.setStyle("-fx-background-color: #F5D87A; -fx-background-radius: 20; -fx-padding: 5 15;");
		p1Turn.setMaxWidth(Double.MAX_VALUE);
		p1Turn.setAlignment(javafx.geometry.Pos.CENTER);

		VBox player1Card = new VBox(5, p1Color, p1Name, p1Role, p1Score, p1Turn);
		player1Card.setStyle("-fx-padding: 20; -fx-background-color: #F5EFE6; -fx-border-color: #C4A882; -fx-border-radius: 10; -fx-background-radius: 10;");
		player1Card.setAlignment(javafx.geometry.Pos.CENTER);


// player 2 card
		Label p2Color = new Label("Blue");
		p2Color.setMaxWidth(Double.MAX_VALUE);
		p2Color.setAlignment(javafx.geometry.Pos.CENTER);

		Label p2Role = new Label("Player two");
		p2Role.setMaxWidth(Double.MAX_VALUE);
		p2Role.setAlignment(javafx.geometry.Pos.CENTER);

		Label p2Score = new Label("0");
		p2Score.setMaxWidth(Double.MAX_VALUE);
		p2Score.setAlignment(javafx.geometry.Pos.CENTER);

		Label p2Turn = new Label("Your Turn");
		p2Turn.setStyle("-fx-background-color: #F5D87A; -fx-background-radius: 20; -fx-padding: 5 15;");
		p2Turn.setMaxWidth(Double.MAX_VALUE);
		p2Turn.setAlignment(javafx.geometry.Pos.CENTER);
		p2Turn.setVisible(false); // red goes first

		VBox player2Card = new VBox(5, p2Color, p2Role, p2Score, p2Turn);
		player2Card.setStyle("-fx-padding: 20; -fx-background-color: #F5EFE6; -fx-border-color: #C4A882; -fx-border-radius: 10; -fx-background-radius: 10;");
		player2Card.setAlignment(javafx.geometry.Pos.CENTER);



		CheckersBoard board = new CheckersBoard();
		gameController = new GameController(board, clientConnection, currentUsername, this);
		board.setGameController(gameController);  // set BEFORE redraw
		board.redrawBoard();                       // now listeners have valid controller
		gameController.setTurnLabels(p1Turn, p2Turn); // set AFTER controller is ready

		// top bar
		Label title = new Label("Checkers Game");
		title.setStyle("-fx-font-size: 24px; -fx-font-weight:  bold; -fx-text-fill: white;");
		Button addFriends = new Button("Add Friends");
		Button menuBtn = new Button("Menu");
		Button howToPlay = new Button("How to Play");

		howToPlay.setOnAction(e -> {
			Stage popup = new Stage();
			popup.setTitle("How to Play");
			Label header = new Label("How to Play");
			header.setStyle("-fx-font-size: 20px; -fx-font-weight: 900; -fx-text-fill: white;");
			header.setMaxWidth(Double.MAX_VALUE);
			header.setAlignment(javafx.geometry.Pos.CENTER);
			HBox headerBar = new HBox(header);
			headerBar.setStyle("-fx-background-color: #C4A882; -fx-padding: 15;");
			headerBar.setAlignment(javafx.geometry.Pos.CENTER);


			Label rules = new Label(
					"The rules\n\n" +
							"1. The two players alternate turns and can only move their own pieces\n" +
							"2. The dark squares are the only ones that may be occupied on the board. " +
							"The light squares must remain empty\n" +
							"3. Each turn involves the moving of one piece, which can consist of a piece \n" +
							" moving forward to a diagonally " +
							"adjacent square that is unoccupied," +
							" or jumping toward over an occupied diagonally adjacent square. provided that the square\n" +
							" beyond is alsó empty.\n" +
							"4. If a player lumos over their opponent's piece, they have successfully captured that piece and " +
							"it is removed from the game.\n" +
							"5. Each piece is initially referred to as a man, but if it reaches the furthest side of the board it becomes a\n" +
							"King. When this happends the player stacks an\n" +
							"additional piece on too of the original to signify the\n" +
							"6. Men may only move forward, but kings can move diagonally forwards as well as backwards.\n" +
							"7. Multiple pieces mabe lumped bv both men and kings provided that there are successive" +
							" unoccupied squares beyond each piece that is jumped"
			);
			rules.setStyle("-fx-font-size: 14px; -fx-padding: 20;");

			Button closeBtn = new Button("Got it!");
			closeBtn.setOnAction(close -> popup.close());
			closeBtn.setStyle("-fx-background-color: #C4A882; -fx-padding: 8 20;");

			VBox popupBox = new VBox(15, headerBar, rules, closeBtn);
			popupBox.setStyle(" -fx-alignment: center;");
			popupBox.setAlignment(Pos.TOP_CENTER);
			popupBox.setStyle("-fx-background-color: #EDE0D0;");

			Scene popupScene = new Scene(popupBox, 600, 500);
			popup.setScene(popupScene);
			popup.show();
		});


// /this pushes title to center
		HBox topBar = new HBox();
		HBox.setHgrow(title, javafx.scene.layout.Priority.ALWAYS);
		title.setMaxWidth(Double.MAX_VALUE);
		title.setAlignment(javafx.geometry.Pos.CENTER);

		topBar.getChildren().addAll(title, addFriends, menuBtn, howToPlay);
		topBar.setStyle("-fx-padding: 10; -fx-background-color: #C4A882;");




		//left Panel player track
		VBox leftPanel = new VBox(20, player1Card, player2Card);
		leftPanel.setStyle("-fx-padding: 20; -fx-min-width: 150;");
		leftPanel.setAlignment(javafx.geometry.Pos.TOP_CENTER);


		// right panel - chat
		ListView<String> chatLog = new ListView<>();
		chatLog.setStyle("-fx-background-color: #F5EFE6; -fx-background-insets: 0; -fx-padding: 0; -fx-border-width: 0;");

		TextField chatField = new TextField();
		chatField.setPromptText("Send a Message");
		chatField.setMaxWidth(Double.MAX_VALUE);
		Button sendChat = new Button("→");
		HBox chatInput = new HBox(5, chatField, sendChat);
		chatInput.setStyle("-fx-padding: 10;");


		Label headerGC = new Label("Group Chat");
		headerGC.setStyle("-fx-font-size: 20px; -fx-font-weight: 900; -fx-text-fill: white;");
		headerGC.setMaxWidth(Double.MAX_VALUE);
		headerGC.setAlignment(javafx.geometry.Pos.CENTER);

		HBox headerBar = new HBox(headerGC);
		headerBar.setStyle("-fx-background-color: #C4A882; -fx-padding: 15;");
		headerBar.setAlignment(javafx.geometry.Pos.CENTER);

// put chat panel together
		VBox rightPanel = new VBox(0, headerBar, chatLog, chatInput);
		rightPanel.setStyle("-fx-background-color: #F5EFE6; -fx-border-color: #C4A882; -fx-min-width: 250;-fx-border-color: transparent;");
		VBox.setVgrow(chatLog, javafx.scene.layout.Priority.ALWAYS);
		// bottom buttons
		Button undoBtn = new Button("Undo Move");
		Button newGameBtn = new Button("New Game");
		undoBtn.setStyle("-fx-background-color: #F4A7B9; -fx-background-radius: 8; -fx-padding: 10 40;");
		newGameBtn.setStyle("-fx-background-color: #A8D5A2; -fx-background-radius: 8; -fx-padding: 10 40;");

		undoBtn.setOnAction(e -> {
			if (gameController != null) gameController.undoMove();
		});

		newGameBtn.setOnAction(e -> switchToGameScene());


		HBox bottomBar = new HBox(15, undoBtn, newGameBtn);
		bottomBar.setStyle(
				"-fx-padding: 15 30;" +
						"-fx-background-color: #F5D5B8;" +
						"-fx-background-radius: 50;" +
						"-fx-alignment: center;"
		);
		bottomBar.setAlignment(javafx.geometry.Pos.CENTER);

		VBox bottomPanel = new VBox(bottomBar);
		bottomPanel.setStyle("-fx-padding: 5;");
		bottomPanel.setMaxHeight(70);
		bottomPanel.setMaxWidth(Double.MAX_VALUE);

		bottomPanel.setAlignment(javafx.geometry.Pos.CENTER);
		BorderPane.setAlignment(bottomPanel, javafx.geometry.Pos.CENTER);


		BorderPane layout = new BorderPane();
		layout.setTop(topBar);
		layout.setLeft(leftPanel);


		StackPane centerPane = new StackPane(board);
		centerPane.setAlignment(javafx.geometry.Pos.CENTER);
		centerPane.setStyle("-fx-background-color: #EDE0D0;");
		centerPane.setMaxWidth(Double.MAX_VALUE);
		centerPane.setMaxHeight(Double.MAX_VALUE);
		BorderPane.setAlignment(centerPane, javafx.geometry.Pos.CENTER);
		layout.setCenter(centerPane);

		layout.setRight(rightPanel);
		layout.setBottom(bottomPanel);
		layout.setStyle("-fx-background-color: #EDE0D0;");
		Scene gameScene = new Scene(layout, 1100, 750);
		primaryStage.setScene(gameScene);
		primaryStage.show();
	}
	public void showEndScreen(String winner) {
		Label winnerLabel = new Label(winner + " wins!");
		Button playAgain = new Button("Play Again");
		Button quit = new Button("Quit");

		playAgain.setOnAction(e -> switchToGameScene());
		quit.setOnAction(e -> {
			Platform.exit();
			System.exit(0);
		});
	}


}