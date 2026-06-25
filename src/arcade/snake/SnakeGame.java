package arcade.snake;

import arcade.core.GameSession;
import java.util.Random;

public class SnakeGame extends GameSession {

    public static final int GRID_ROWS = 20;
    public static final int GRID_COLS = 20;

    public static final String UP    = "UP";
    public static final String DOWN  = "DOWN";
    public static final String LEFT  = "LEFT";
    public static final String RIGHT = "RIGHT";

    private static final int BASE_DELAY      = 200;
    private static final int MIN_DELAY       = 60;
    private static final int SPEED_STEP      = 10;
    private static final int POINTS_PER_FOOD = 10;

    private SnakeQueue snake;
    private int foodRow;
    private int foodCol;
    private String currentDirection;
    private String pendingDirection;
    private int foodEaten;
    private final Random random;

    public SnakeGame(String playerName) {
        super(playerName);
        random = new Random();
        snake  = new SnakeQueue();
        initGame();
    }

    private void initGame() {
        snake.clear();
        foodEaten = 0;
        int midRow = GRID_ROWS / 2;
        int midCol = GRID_COLS / 2;
        snake.addHead(midRow, midCol - 2);
        snake.addHead(midRow, midCol - 1);
        snake.addHead(midRow, midCol);
        currentDirection = RIGHT;
        pendingDirection  = RIGHT;
        spawnFood();
    }

    private void spawnFood() {
        int row, col;
        do {
            row = random.nextInt(GRID_ROWS);
            col = random.nextInt(GRID_COLS);
        } while (snake.contains(row, col));
        foodRow = row;
        foodCol = col;
    }

    @Override
    public void start() {
        resetSession();
        initGame();
    }

    @Override
    public void makeMove(String direction) {
        if (direction == null || isGameOver()) return;
        direction = direction.toUpperCase();
        if (isOpposite(currentDirection, direction)) return;
        pendingDirection = direction;
    }

    @Override
    public void reset() {
        resetSession();
        initGame();
    }

    public void tick() {
        if (isGameOver()) return;
        currentDirection = pendingDirection;

        SnakeQueue.Segment head = snake.getHead();
        int newRow = head.row;
        int newCol = head.col;

        switch (currentDirection) {
            case UP:    newRow--; break;
            case DOWN:  newRow++; break;
            case LEFT:  newCol--; break;
            case RIGHT: newCol++; break;
        }

        if (newRow < 0 || newRow >= GRID_ROWS || newCol < 0 || newCol >= GRID_COLS) {
            endSession();
            return;
        }

        if (snake.contains(newRow, newCol)) {
            endSession();
            return;
        }

        snake.addHead(newRow, newCol);

        if (newRow == foodRow && newCol == foodCol) {
            foodEaten++;
            addScore(POINTS_PER_FOOD);
            spawnFood();
        } else {
            snake.removeTail();
        }
    }

    public int getCurrentDelay() {
        int delay = BASE_DELAY - (foodEaten * SPEED_STEP);
        return Math.max(delay, MIN_DELAY);
    }

    private boolean isOpposite(String a, String b) {
        if (a == null || b == null) return false;
        return (a.equals(UP)    && b.equals(DOWN))
            || (a.equals(DOWN)  && b.equals(UP))
            || (a.equals(LEFT)  && b.equals(RIGHT))
            || (a.equals(RIGHT) && b.equals(LEFT));
    }

    public java.util.List<SnakeQueue.Segment> getSnakeSegments() {
        return snake.getSegments();
    }

    public SnakeQueue.Segment getSnakeHead() {
        return snake.getHead();
    }

    public int getFoodRow()          { return foodRow; }
    public int getFoodCol()          { return foodCol; }
    public String getCurrentDirection() { return currentDirection; }
    public int getFoodEaten()        { return foodEaten; }
    public int getSnakeLength()      { return snake.size(); }
}