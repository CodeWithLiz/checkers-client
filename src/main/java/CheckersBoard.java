import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

import static javafx.scene.paint.Color.RED;

public class CheckersBoard extends GridPane {
    private static final int SIZE = 8;
    private CheckersPiece[][] board = new CheckersPiece[SIZE][SIZE];
    private Rectangle[][] squares = new Rectangle[SIZE][SIZE];



    private GameController gameController;
    public CheckersBoard() {
        setupBoard();
        drawBoard();
        setStyle("-fx-border-color: #C4A882; -fx-border-width: 8; -fx-border-radius: 5;");
        setAlignment(javafx.geometry.Pos.CENTER);
    }
    public void setGameController(GameController gameController) {
        this.gameController = gameController;
    }
    private void setupBoard(){
        for(int row =0; row < 3; row++){
            for(int col =0; col <SIZE; col++){
                if((row + col) % 2 == 1){
                    board[row][col] = new CheckersPiece(CheckersPiece.Color.BLACK);
                }
            }
        }
        //place red piceces on row 5-7
        for(int row = 5; row < SIZE; row++){
            for(int col =0; col < SIZE; col++){
                if((row+ col) % 2 == 1){
                    board[row][col] = new CheckersPiece(CheckersPiece.Color.RED);
                }


            }
        }

    }
    private void drawBoard(){
        for(int row =0; row < SIZE; row++){
            for(int col =0; col < SIZE; col++) {
                Rectangle square = new Rectangle(80, 80);
                square.setFill((row + col) % 2 == 0 ? Color.WHITE : Color.web("003366"));
                squares[row][col] = square;

                StackPane cell = new StackPane();
                cell.getChildren().add(square);

                if (board[row][col] != null) {
                    Circle piece = new Circle(30);

                    piece.setFill(board[row][col].getColor() == CheckersPiece.Color.RED ? Color.web("F9A186")  : Color.web("147493"));
                    cell.getChildren().add(piece);
                }
                final int r = row;
                final int c = col;
                if (gameController != null) {
                    System.out.println("attaching click listener for row: " + r + " col: " + c);
                    cell.setOnMouseClicked(e -> gameController.handlesClick(r, c));
                } else {
                    System.out.println("gameController is null, no listener attached");
                }



                add(cell, col, row); // add to gridpane
            }
        }

    }
    public void redrawBoard() {
        // clear everything on the grid first
        getChildren().clear();

        // then redraw
        drawBoard();
    }

    public CheckersPiece[][] getBoard() {
        return board;
    }


}
