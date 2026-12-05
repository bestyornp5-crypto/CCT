


/**
 * Player class: represents a participant in the Ludo game, managing
 * their color, collection of horses, ranking, and completion status.
 */
public class Player {
    private String color;
    private Horse[] horse;
    private int numHorse;
    private int rank;
    private boolean hasFinished;

    /**
     * Initializes a player with a designated color and creates an array
     * of 4 horses with levels 1 through 4.
     *
     * @param color the color representing the player (Red, Green, Blue, Yellow)
     */
    public Player(String color) {
        this.numHorse = 4;
        this.color = color;
        this.horse = new Horse[4];
        this.rank = 0;
        this.hasFinished = false;

        for (int i = 0; i < horse.length; i++) {
            horse[i] = new Horse(color, i + 1);
        }
    }

    /**
     * Gets the color of the player.
     *
     * @return the player's color string
     */
    public String GetColour() {
        return this.color;
    }

    /**
     * Gets the array of all horses belonging to this player.
     *
     * @return the array of Horse instances
     */
    public Horse[] GetAllHorse() {
        return this.horse;
    }

    /**
     * Checks if the player has won the game. A player wins when all 4 horses
     * have successfully advanced to ladder steps 3, 4, 5, or 6 (distance >= 55).
     *
     * @return true if all 4 horses have reached the winning ladder threshold, false otherwise
     */
    public boolean UWon() {
        int countValid = 0;
        for (int i = 0; i < horse.length; i++) {
            if (horse[i].GetDistance() == 58) {
                countValid++;
            }
        }
        return countValid == 4;
    }

    /**
     * Gets the finishing rank of the player.
     *
     * @return the rank position
     */
    public int GetRank() {
        return this.rank;
    }

    /**
     * Sets the finishing rank of the player and marks them as finished.
     *
     * @param rank the rank assignment
     */
    public void SetRank(int rank) {
        this.rank = rank;
        this.hasFinished = true;
    }

    /**
     * Checks whether the player has finished the game.
     *
     * @return true if the player has finished, false otherwise
     */
    public boolean HasFinished() {
        return this.hasFinished;
    }
}