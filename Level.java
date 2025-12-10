import java.awt.*;           // For Graphics, Color, Point
import java.io.*;            // For BufferedReader, FileReader, IOException
import java.util.*;          // For Set, HashSet, Random

class Level {
    private Set<Point> rocks;

    public Level() {
        rocks = new HashSet<>();
    }

    public void addRock(int x, int y) {
        rocks.add(new Point(x, y));
    }

    public boolean hasRock(int x, int y) {
        return rocks.contains(new Point(x, y));
    }

    public void draw(Graphics g, int gridSize) {
        g.setColor(new Color(101, 67, 33));
        for (Point rock : rocks) {
            g.fillRect(rock.x * gridSize, rock.y * gridSize,
                    gridSize - 1, gridSize - 1);
            g.setColor(new Color(80, 50, 20));
            g.fillRect(rock.x * gridSize + 2, rock.y * gridSize + 2,
                    gridSize - 6, gridSize - 6);
            g.setColor(new Color(101, 67, 33));
        }
    }

    public static Level loadFromFile(String filename) throws IOException {
        Level level = new Level();
        BufferedReader reader = new BufferedReader(new FileReader(filename));
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] parts = line.split(",");
            if (parts.length == 2) {
                try {
                    int x = Integer.parseInt(parts[0].trim());
                    int y = Integer.parseInt(parts[1].trim());
                    level.addRock(x, y);
                } catch (NumberFormatException e) {
                    System.err.println("Invalid coordinate: " + line);
                }
            }
        }
        reader.close();
        return level;
    }

    public static Level generateLevel(int levelNumber) {
        Level level = new Level();
        Random rand = new Random();
        int gridWidth = 40, gridHeight = 30;
        int numRocks = 5 + levelNumber * 3;

        for (int i = 0; i < numRocks; i++) {
            int x = rand.nextInt(gridWidth);
            int y = rand.nextInt(gridHeight);
            if (Math.abs(x - gridWidth/2) > 3 && Math.abs(y - gridHeight/2) > 3) {
                level.addRock(x, y);
            }
        }

        if (levelNumber > 3) {
            int wallY = rand.nextInt(gridHeight - 10) + 5;
            int wallStartX = rand.nextInt(gridWidth - 15) + 5;
            for (int x = wallStartX; x < wallStartX + 10; x++) {
                if (Math.abs(wallY - gridHeight/2) > 3) {
                    level.addRock(x, wallY);
                }
            }
        }

        if (levelNumber > 6) {
            int wallX = rand.nextInt(gridWidth - 10) + 5;
            int wallStartY = rand.nextInt(gridHeight - 15) + 5;
            for (int y = wallStartY; y < wallStartY + 10; y++) {
                if (Math.abs(wallX - gridWidth/2) > 3) {
                    level.addRock(wallX, y);
                }
            }
        }

        return level;
    }
}
