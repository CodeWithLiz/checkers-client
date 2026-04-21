import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.effect.DropShadow;
import javafx.application.Platform;
import javafx.geometry.Pos;

public class CheckersBoard extends GridPane {
    private static final int SIZE = 8;
    private CheckersPiece[][] board = new CheckersPiece[SIZE][SIZE];
    private GameController gameController;

    public CheckersBoard() {
        setupInitialPieces();

        // Board Background: #AE8367 (Board BG spec)
        this.setStyle("-fx-background-color: #AE8367; -fx-background-radius: 20; -fx-padding: 20;");

        // Board Shadow: 20px 20px 6px rgba(0, 0, 0, 0.25)
        DropShadow boardShadow = new DropShadow();
        boardShadow.setOffsetX(20);
        boardShadow.setOffsetY(20);
        boardShadow.setRadius(6);
        boardShadow.setColor(Color.rgb(0, 0, 0, 0.25));
        this.setEffect(boardShadow);

        this.setAlignment(Pos.CENTER);
    }

    public void setGameController(GameController gc) {
        this.gameController = gc;
    }

    private void setupInitialPieces() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if ((r + c) % 2 == 1) {
                    if (r < 3) board[r][c] = new CheckersPiece(CheckersPiece.Color.BLACK);
                    else if (r > 4) board[r][c] = new CheckersPiece(CheckersPiece.Color.RED);
                }
            }
        }
    }

    public void redrawBoard() {
        Platform.runLater(() -> {
            this.getChildren().clear();
            for (int r = 0; r < SIZE; r++) {
                for (int c = 0; c < SIZE; c++) {
                    StackPane cell = new StackPane();

                    // Square Styling (Rectangle 1 & 2)
                    Rectangle rect = new Rectangle(80, 80);
                    if ((r + c) % 2 == 0) {
                        rect.setFill(Color.web("#FFFFFF")); // Light
                    } else {
                        rect.setFill(Color.web("#183037")); // Dark
                    }
                    cell.getChildren().add(rect);

                    if (board[r][c] != null) {
                        boolean isRed = board[r][c].getColor() == CheckersPiece.Color.RED;

                        // Piece Base (Outer)
                        Circle p = new Circle(30);
                        p.setFill(isRed ? Color.web("#F9A186") : Color.web("#147493"));

                        // Piece Shadow (0px 8px 0px)
                        DropShadow pShadow = new DropShadow();
                        pShadow.setOffsetX(0);
                        pShadow.setOffsetY(4);
                        pShadow.setRadius(0);
                        pShadow.setColor(isRed ? Color.web("#9A6C5E") : Color.web("#0E5870"));
                        p.setEffect(pShadow);

                        // Inner Detail (Inner)
                        Circle inner = new Circle(24);
                        inner.setFill(Color.TRANSPARENT);
                        inner.setStroke(isRed ? Color.web("#FFF2EE") : Color.web("#94C6EA"));
                        inner.setStrokeWidth(2);

                        cell.getChildren().addAll(p, inner);
                    }

                    final int row = r;
                    final int col = c;
                    cell.setOnMouseClicked(e -> {
                        if (gameController != null) gameController.handlesClick(row, col);
                    });

                    this.add(cell, col, row);
                }
            }
        });
    }

    public CheckersPiece[][] getBoard() { return board; }
}
