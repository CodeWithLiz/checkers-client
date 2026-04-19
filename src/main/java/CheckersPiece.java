public class CheckersPiece {
    public enum Color { RED, BLACK }
    private Color color;
    private boolean isKing;

    public CheckersPiece(Color color) {
        this.color = color;
        this.isKing = false;
    }

    public Color getColor() { return color; }
    public boolean isKing() { return isKing; }
    public void makeKing() { this.isKing = true; }

}
