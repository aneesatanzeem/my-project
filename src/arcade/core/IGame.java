package arcade.core;

public interface IGame {
    void start();
    void makeMove(String direction);
    boolean isGameOver();
    int getScore();
    void reset();
}