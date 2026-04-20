import javafx.scene.control.Label;

import java.util.Stack;



public class GameController {
    private int selectedRow = -1;
    private int selectedCol = -1;

    // Add this field at the top of the class:
    private Stack<CheckersPiece[][]> history = new Stack<>();
    private Stack<Boolean> turnHistory = new Stack<>();

    private CheckersBoard checkersBoard;        // so it can update the visual
    private CheckersPiece[][] pieces;   // so it can check piece positions
    private boolean redTurn = true; // red goes first

    private static final int SIZE = 8;
    private Client clientConnection;
    private String currentUsername;
    private GuiClient guiClient;



    private Label p1TurnLabel;
    private Label p2TurnLabel;
    //construtor
    public GameController(CheckersBoard checkersBoard, Client clientConnection, String currentUsername, GuiClient guiClient) {
        this.checkersBoard = checkersBoard;
        this.pieces = checkersBoard.getBoard();
        this.clientConnection = clientConnection;
        this.currentUsername = currentUsername;
        this.guiClient = guiClient;
    }




    public void handlesClick(int row, int col){
        //if none is selected

        if(selectedRow == -1) {

            //if click has a pieces meaning its not empty
            if (pieces[row][col] != null) {
                //check if its right player turn
                System.out.println("there is a piece here, color: " + pieces[row][col].getColor());
                if (redTurn && pieces[row][col].getColor() == CheckersPiece.Color.RED) {
                    System.out.println("RED piece selected!");

                    selectedRow = row;
                    selectedCol = col;
                } else if (!redTurn && pieces[row][col].getColor() == CheckersPiece.Color.BLACK) {
                    selectedRow = row;
                    selectedCol = col;
                    //   checkersBoard.highlightSquare(row,col);
                }
                // if select piece try to move
            }
        }else{
                if(isValidMove(selectedRow, selectedCol, row, col))
                {
                    // then move pieces
                    movePiece(selectedRow,selectedCol,row,col);
                    redTurn = !redTurn; //switch turns
                    updateTurnLabels();
                }
                selectedCol = -1;
                selectedRow = -1;
              //  checkersBoard.clearHighlight();
            }


    }
    private boolean isValidMove(int fromRow, int fromCol, int toRow, int toCol){
        int rowDiff = toRow - fromRow;
        int colDiff = toCol - fromCol;
        //    // square must be empty
        if(pieces[toRow][toCol] != null){
            return false;
        }


        // RED moves up - both diagonals
        if (redTurn) {
            if (rowDiff == -1 && colDiff == 1) return true;
            if (rowDiff == -1 && colDiff == -1) return true;
        }
        //black moves down
        if(!redTurn){
            //move down
            if(rowDiff == 1 && colDiff == 1){ return true;}
            //move up
            if(rowDiff == 1 && colDiff == -1){ return true;}
        }

        if(redTurn){
            if(rowDiff == -2 && Math.abs(colDiff) == 2){
                int middleRow = (fromRow + toRow) / 2;
                int middleCol = (fromCol + toCol) / 2;
                if(pieces[middleRow][middleCol] != null &&
                        pieces[middleRow][middleCol].getColor() == CheckersPiece.Color.BLACK){
                    return true;
                }
            }
        }

// BLACK jump
        if(!redTurn){
            if(rowDiff == 2 && Math.abs(colDiff) == 2){
                int middleRow = (fromRow + toRow) / 2;
                int middleCol = (fromCol + toCol) / 2;
                if(pieces[middleRow][middleCol] != null &&
                        pieces[middleRow][middleCol].getColor() == CheckersPiece.Color.RED){
                    return true;
                }
            }
        }
        //otherwise retur
        return false;
    }
    private void saveState() {
        CheckersPiece[][] copy = new CheckersPiece[SIZE][SIZE];
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                copy[r][c] = pieces[r][c]; // pieces are immutable, shallow copy is fine
        history.push(copy);
        turnHistory.push(redTurn);
    }

    public void undoMove() {
        if (history.isEmpty()) return;
        CheckersPiece[][] prev = history.pop();
        redTurn = turnHistory.pop();
        for (int r = 0; r < SIZE; r++)
            for (int c = 0; c < SIZE; c++)
                pieces[r][c] = prev[r][c];
        checkersBoard.redrawBoard();
    }

    private void movePiece(int fromRow, int fromCol, int toRow, int toCol){
        saveState();
        //  // step 1 - move the piece to the new spot
        pieces[toRow][toCol] = pieces[fromRow][fromCol];

        //make spot empty
        pieces[fromRow][fromCol] = null;

        // check if it was a jump moved 2 squares
        if(Math.abs(toRow - fromRow) == 2) {
            int middleRow = (fromRow + toRow) / 2;
            int middleCol = (fromCol + toCol) / 2;
            pieces[middleRow][middleCol] = null; // remove captured piece
        }

        //redraw boar d
        checkersBoard.redrawBoard();


        String winner = checkWin();
        if(winner != null){
            guiClient.showEndScreen(winner);
        }
        // send move to server
        Message msg = new Message("move");
        msg.setFromRow(fromRow);
        msg.setFromCol(fromCol);
        msg.setToRow(toRow);
        msg.setToCol(toCol);
        msg.setSender(currentUsername);
        clientConnection.send(msg);
    }
    public String checkWin(){
        int blackcount = 0 ;
        int redcount = 0;

        for(int row = 0 ; row< SIZE; row++){
            for(int col =0; col < SIZE; col++){
                if(pieces[row][col] != null){
                    if(pieces[row][col].getColor() == CheckersPiece.Color.BLACK){
                        blackcount++;
                    }else{
                        redcount++;
                    }
                }
            }
        }
        if(blackcount == 0){ return "RED";}
        if(redcount == 0){ return "BLACK";}


        return null;
    }
    public void applyOpponentMove(int fromRow, int fromCol, int toRow, int toCol) {
        movePiece(fromRow, fromCol, toRow, toCol);
        redTurn = !redTurn; // switch turns after opponent moves
    }

    public void setTurnLabels(Label p1, Label p2) {
        this.p1TurnLabel = p1;
        this.p2TurnLabel = p2;
    }

    private void updateTurnLabels() {
        if (p1TurnLabel != null) p1TurnLabel.setVisible(redTurn);
        if (p2TurnLabel != null) p2TurnLabel.setVisible(!redTurn);
    }


}
