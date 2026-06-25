package arcade.core;

public abstract class GameSession implements IGame {

    private int sessionScore;
    private long sessionStartTime;
    private boolean gameOver;
    private String playerName;

    protected GameSession(String playerName) {
        this.playerName       = playerName;
        this.sessionScore     = 0;
        this.gameOver         = false;
        this.sessionStartTime = System.currentTimeMillis();
    }

    @Override
    public boolean isGameOver() {
        return gameOver;
    }

    @Override
    public int getScore() {
        return sessionScore;
    }

    protected void addScore(int points) {
        if (points > 0) sessionScore += points;
    }

    protected void endSession() {
        this.gameOver = true;
    }

    protected void resetSession() {
        this.sessionScore     = 0;
        this.gameOver         = false;
        this.sessionStartTime = System.currentTimeMillis();
    }

    public long getElapsedTime() {
        return System.currentTimeMillis() - sessionStartTime;
    }

    public String getPlayerName() {
        return playerName;
    }

    protected void setPlayerName(String name) {
        this.playerName = name;
    }
}