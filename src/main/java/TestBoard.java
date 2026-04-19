import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class TestBoard extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        CheckersBoard board = new CheckersBoard();
        Scene scene = new Scene(board, 640, 640);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Checkers Test");
        primaryStage.show();
    }
}