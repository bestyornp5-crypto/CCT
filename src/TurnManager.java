// Programmer: Delta

/**
 * Manages turn order, extra turns, win conditions, and final player rankings
 * for a multiplayer board game without handling console output directly.
 */
public class TurnManager {
    private Player[] players;
    private int currentPlayerIndex;
    private boolean extraTurn;
    private int rankCounter;

    /**
     * Constructs a new {@code TurnManager} for the given array of players.
     *
     * @param players the array of participating players in turn order
     */
    public TurnManager(Player[] players) {
        this.players = players;
        this.currentPlayerIndex = 0;
        this.extraTurn = false;
        this.rankCounter = 1;
    }

    /**
     * Returns the player whose turn is currently active.
     *
     * @return the current active {@link Player}
     */
    public Player StartTurn() {
        return players[currentPlayerIndex];
    }

    /**
     * Evaluates a dice roll to determine whether the current player earns an extra turn.
     * @param dice the {@link Dice} result to inspect for an extra-turn condition
     */
    public void RegisterDiceRoll(Dice dice) {
        // Check if the dice roll grants an extra turn (e.g., doubles or a 1-6 combination)
        if (dice.GivesExtraTurn()) {
            this.extraTurn = true;
        } else {
            this.extraTurn = false;
        }
    }

    /**
     * Indicates whether the current player has an extra turn pending.
     * @return - true if an extra turn is active; {@code false} otherwise
     */
    public boolean HasExtraTurn() {
        return this.extraTurn;
    }

    /**
     * Ends the current turn, advancing to the next unfinished player unless an extra
     * turn was granted (in which case the turn stays with the current player and the
     * extra-turn flag is reset).
     */
    public void EndTurn() {
        if (!extraTurn) {
            // Move to the next active player who has not yet finished
            do {
                currentPlayerIndex = (currentPlayerIndex + 1) % players.length;
            } while (players[currentPlayerIndex].HasFinished() && !IsGameOver());
        } else {
            // Keep the current player's turn, but reset the flag for the next roll
            this.extraTurn = false;
        }
    }

    /**
     * Checks whether the game has reached its end condition.
     *
     * @return {@code true} if at least three players have finished (leaving at most one
     *         player still active); {@code false} otherwise
     */
    public boolean IsGameOver() {
        int finishedCount = 0;
        for (Player p : players) {
            if (p.HasFinished()) {
                finishedCount++;
            }
        }
        // The game ends once at least 3 players have finished (or only 1 remains unfinished)
        return finishedCount >= 3;
    }

    /**
     * Assigns the next available rank to a player who has just finished.
     *
     * @param player the {@link Player} who completed the game
     */
    public void DeclareWinner(Player player) {
        if (!player.HasFinished()) {
            player.SetRank(rankCounter);
            rankCounter++;
        }
    }

    /**
     * Finalizes rank assignments for any remaining unfinished players when the game ends.
     */
    public void PrintFinalRankings() {
        // Assign subsequent ranks to any players who have not finished when the game ends
        for (Player p : players) {
            if (!p.HasFinished()) {
                p.SetRank(rankCounter);
                rankCounter++;
            }
        }
    }
}