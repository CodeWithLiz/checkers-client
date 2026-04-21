import javafx.application.Platform;

public class GameController {
    private int selectedRow = -1;
    private int selectedCol = -1;
    private CheckersBoard checkersBoard;
    private CheckersPiece[][] pieces;
    private boolean myTurn = false;
    private String myColor = "red";
    private Client clientConnection;
    private String currentUsername;
    private GuiClient guiClient;

    public GameController(CheckersBoard board, Client conn, String user, GuiClient gui) {
        this.checkersBoard = board;
        this.pieces = board.getBoard();
        this.clientConnection = conn;
        this.currentUsername = user;
        this.guiClient = gui;
    }

    public void setMyTurn(boolean t) { this.myTurn = t; }
    public void setMyColor(String color) { this.myColor = color.toLowerCase(); }

    public void handlesClick(int row, int col) {
        if (!myTurn) return;

        if (selectedRow == -1) {
            if (pieces[row][col] != null) {
                if (pieces[row][col].getColor().name().equalsIgnoreCase(myColor)) {
                    selectedRow = row;
                    selectedCol = col;
                }
            }
        } else {
            if (isValidMove(selectedRow, selectedCol, row, col)) {
                movePiece(selectedRow, selectedCol, row, col);
            }
            selectedRow = -1;
            selectedCol = -1;
        }
    }

    private boolean isValidMove(int fR, int fC, int tR, int tC) {
        if (pieces[tR][tC] != null) return false;
        int rDiff = tR - fR;
        int cDiff = tC - fC;
        boolean isRed = myColor.equals("red");

        // Direction: Red moves UP (-1), Black moves DOWN (+1)
        if (isRed && rDiff == -1 && Math.abs(cDiff) == 1) return true;
        if (!isRed && rDiff == 1 && Math.abs(cDiff) == 1) return true;

        // Jumps
        if (Math.abs(rDiff) == 2 && Math.abs(cDiff) == 2) {
            int mR = (fR + tR) / 2;
            int mC = (fC + tC) / 2;
            CheckersPiece mid = pieces[mR][mC];
            if (mid != null) {
                if (isRed && mid.getColor() == CheckersPiece.Color.BLACK) return true;
                if (!isRed && mid.getColor() == CheckersPiece.Color.RED) return true;
            }
        }
        return false;
    }

    private void applyMoveLocally(int fR, int fC, int tR, int tC) {
        pieces[tR][tC] = pieces[fR][fC];
        pieces[fR][fC] = null;
        if (Math.abs(tR - fR) == 2) {
            pieces[(fR + tR) / 2][(fC + tC) / 2] = null;
        }
        checkersBoard.redrawBoard();
    }

    private void movePiece(int fR, int fC, int tR, int tC) {
        applyMoveLocally(fR, fC, tR, tC);
        Message msg = new Message("move");
        msg.setFromRow(fR); msg.setFromCol(fC);
        msg.setToRow(tR); msg.setToCol(tC);
        msg.setSender(currentUsername);
        clientConnection.send(msg);
    }

    public void applyOpponentMove(int fR, int fC, int tR, int tC) {
        Platform.runLater(() -> applyMoveLocally(fR, fC, tR, tC));
    }
}
