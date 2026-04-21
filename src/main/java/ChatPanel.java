import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

public class ChatPanel extends VBox {
    private ListView<VBox> chatList;
    private TextField messageInput;
    private Button sendButton;

    public ChatPanel() {
        this.setPrefWidth(380);
        this.setPrefHeight(Double.MAX_VALUE);
        VBox.setVgrow(this, Priority.ALWAYS);
        this.setSpacing(0);
        this.setStyle(
                "-fx-background-color: #EDD9C0;" +
                        "-fx-background-radius: 32;" +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 8, 0, 0, 4);"
        );

        // Header
        HBox header = new HBox();
        header.setPrefHeight(65);
        header.setAlignment(Pos.CENTER);
        header.setStyle(
                "-fx-background-color: #AE8367;" +
                        "-fx-background-radius: 32 32 0 0;"
        );

        Label headerLabel = new Label("Group Chat");
        headerLabel.setStyle(
                "-fx-font-family: 'Manrope';" +
                        "-fx-font-weight: 800;" +
                        "-fx-font-size: 26;" +
                        "-fx-text-fill: white;"
        );
        header.getChildren().add(headerLabel);

        // Message list — transparent, grows to fill
        chatList = new ListView<>();
        chatList.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-background-insets: 0;" +
                        "-fx-border-color: transparent;" +
                        "-fx-padding: 10 15 0 15;"
        );
        // Remove the default focus border
        chatList.setFocusTraversable(false);
        VBox.setVgrow(chatList, Priority.ALWAYS);

        // Input row
        HBox inputArea = new HBox(10);
        inputArea.setAlignment(Pos.CENTER);
        inputArea.setPadding(new Insets(12, 16, 12, 16));
        inputArea.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 25;" +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 4, 0, 0, 2);"
        );

        messageInput = new TextField();
        messageInput.setPromptText("Send a Message");
        messageInput.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-font-family: 'Manrope';" +
                        "-fx-font-size: 15;" +
                        "-fx-border-color: transparent;"
        );
        HBox.setHgrow(messageInput, Priority.ALWAYS);

        sendButton = new Button("→");
        sendButton.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-font-size: 20;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #AE8367;" +
                        "-fx-cursor: hand;"
        );

        inputArea.getChildren().addAll(messageInput, sendButton);

        VBox inputWrapper = new VBox(inputArea);
        inputWrapper.setPadding(new Insets(12, 15, 15, 15));

        this.getChildren().addAll(header, chatList, inputWrapper);
    }

    public void addMessage(String user, String message, boolean isMe) {
        VBox msgContainer = new VBox(4);
        // All messages align left like your screenshot
        msgContainer.setAlignment(Pos.CENTER_LEFT);
        msgContainer.setPadding(new Insets(4, 0, 4, 0));

        Label userLabel = new Label(user);
        userLabel.setStyle(
                "-fx-font-family: 'Manrope';" +
                        "-fx-font-size: 12;" +
                        "-fx-text-fill: rgba(0,0,0,0.55);"
        );

        Label textLabel = new Label(message);
        textLabel.setWrapText(true);
        textLabel.setMaxWidth(260);
        textLabel.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 18 18 18 4;" +  // flat bottom-left corner like iMessage
                        "-fx-padding: 10 14;" +
                        "-fx-font-family: 'Manrope';" +
                        "-fx-font-size: 14;" +
                        "-fx-text-fill: black;" +
                        "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.08), 3, 0, 0, 2);"
        );

        msgContainer.getChildren().addAll(userLabel, textLabel);
        chatList.getItems().add(msgContainer);
        chatList.scrollTo(chatList.getItems().size() - 1);
    }

    public String getMessage() {
        String text = messageInput.getText().trim();
        messageInput.clear();
        return text;
    }

    public Button getSendButton() { return sendButton; }
}