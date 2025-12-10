import java.awt.*;           // For Graphics, Color, Point
import java.util.*;          // For LinkedList, Random

class Snake {
    private LinkedList<Point> body;
    private Direction currentDirection, nextDirection;
    private boolean growing;

    public Snake(int startX, int startY) {
        body = new LinkedList<>();
        body.add(new Point(startX, startY));
        body.add(new Point(startX - 1, startY));
        Direction[] directions = Direction.values();
        currentDirection = directions[new Random().nextInt(directions.length)];
        nextDirection = currentDirection;
        growing = false;
    }

    public Point getHead() { return body.getFirst(); }

    public void move() {
        currentDirection = nextDirection;
        Point head = getHead();
        Point newHead = new Point(head.x + currentDirection.getDx(),
                head.y + currentDirection.getDy());
        body.addFirst(newHead);
        if (!growing) {
            body.removeLast();
        } else {
            growing = false;
        }
    }

    public void setDirection(Direction direction) {
        if (currentDirection == Direction.UP && direction != Direction.DOWN ||
                currentDirection == Direction.DOWN && direction != Direction.UP ||
                currentDirection == Direction.LEFT && direction != Direction.RIGHT ||
                currentDirection == Direction.RIGHT && direction != Direction.LEFT) {
            nextDirection = direction;
        }
    }

    public void grow() { growing = true; }

    public boolean occupies(int x, int y) {
        for (Point segment : body) {
            if (segment.x == x && segment.y == y) return true;
        }
        return false;
    }

    public boolean checkSelfCollision() {
        Point head = getHead();
        for (int i = 1; i < body.size(); i++) {
            Point segment = body.get(i);
            if (head.x == segment.x && head.y == segment.y) return true;
        }
        return false;
    }

    public void draw(Graphics g, int gridSize) {
        for (int i = 0; i < body.size(); i++) {
            Point segment = body.get(i);
            if (i == 0) {
                g.setColor(new Color(0, 150, 0));
                g.fillRect(segment.x * gridSize, segment.y * gridSize,
                        gridSize - 2, gridSize - 2);
                g.setColor(Color.YELLOW);
                int eyeSize = 4, eyeOffset = 5;
                switch (currentDirection) {
                    case UP:
                        g.fillOval(segment.x * gridSize + eyeOffset,
                                segment.y * gridSize + 3, eyeSize, eyeSize);
                        g.fillOval(segment.x * gridSize + gridSize - eyeOffset - eyeSize,
                                segment.y * gridSize + 3, eyeSize, eyeSize);
                        break;
                    case DOWN:
                        g.fillOval(segment.x * gridSize + eyeOffset,
                                segment.y * gridSize + gridSize - 3 - eyeSize,
                                eyeSize, eyeSize);
                        g.fillOval(segment.x * gridSize + gridSize - eyeOffset - eyeSize,
                                segment.y * gridSize + gridSize - 3 - eyeSize,
                                eyeSize, eyeSize);
                        break;
                    case LEFT:
                        g.fillOval(segment.x * gridSize + 3,
                                segment.y * gridSize + eyeOffset, eyeSize, eyeSize);
                        g.fillOval(segment.x * gridSize + 3,
                                segment.y * gridSize + gridSize - eyeOffset - eyeSize,
                                eyeSize, eyeSize);
                        break;
                    case RIGHT:
                        g.fillOval(segment.x * gridSize + gridSize - 3 - eyeSize,
                                segment.y * gridSize + eyeOffset, eyeSize, eyeSize);
                        g.fillOval(segment.x * gridSize + gridSize - 3 - eyeSize,
                                segment.y * gridSize + gridSize - eyeOffset - eyeSize,
                                eyeSize, eyeSize);
                        break;
                }
            } else {
                g.setColor(new Color(0, 200, 0));
                g.fillRect(segment.x * gridSize, segment.y * gridSize,
                        gridSize - 2, gridSize - 2);
                if (i % 2 == 0) {
                    g.setColor(new Color(0, 180, 0));
                    g.fillRect(segment.x * gridSize + 2, segment.y * gridSize + 2,
                            gridSize - 6, gridSize - 6);
                }
            }
        }
    }
}
