import java.awt.*;  // For Graphics, Color
class Food {
    private int x, y;

    public Food(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() { return x; }
    public int getY() { return y; }

    public void draw(Graphics g, int gridSize) {
        g.setColor(Color.RED);
        g.fillOval(x * gridSize + 2, y * gridSize + 2, gridSize - 4, gridSize - 4);
        g.setColor(new Color(255, 100, 100));
        g.fillOval(x * gridSize + 4, y * gridSize + 4, 6, 6);
    }
}