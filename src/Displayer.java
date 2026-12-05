// Programmer: Delta

/**
 * Displayer class: responsible for rendering all console output for the Ludo game,
 * including turn banners, dice roll results, action menus, trap prompts, validation
 * messages, winner announcements, final rankings, and the 15x15 board grid with
 * colour-coded trap labels (e.g., [RT], [GT]).
 */
public class Displayer {

    /**
     * Tie-breaker priority order for horse colours when selecting a representative
     * label on a square occupied by multiple horses (Red > Blue > Green > Yellow).
     */
    private final String[] COLOUR_PRIORITY = {"Red", "Blue", "Green", "Yellow"};

    /**
     * Fallback priority rank assigned to null or unrecognized horse colours
     * so they rank below all valid colours (0..3).
     */
    private final int LOWEST_PRIORITY = COLOUR_PRIORITY.length;

    /**
     * Constructs a Displayer object.
     */
    public Displayer() {
    }

    /**
     * Displays the game start banner when a new Ludo match begins.
     */
    public void ShowGameStart() {
        System.out.println("========== LUDO GAME ==========");
    }

    /**
     * Displays the turn header showing which player's turn is currently active.
     *
     * @param currentPlayer the player whose turn has just started
     */
    public void ShowTurnHeader(Player currentPlayer) {
        System.out.println("\n================================");
        System.out.println("PLAYER: " + currentPlayer.GetColour());
        System.out.println("================================");
    }

    /**
     * Prompts the current player to press ENTER to roll the dice.
     */
    public void PromptRollDice() {
        System.out.println("Press ENTER to roll the dice...");
    }

    /**
     * Displays the values of both dice, their sum, and a bonus notification
     * if the player rolled a double.
     *
     * @param dice the Dice object containing the latest roll values
     */
    public void ShowDiceResult(Dice dice) {
        System.out.println("\nYour dice result:");
        System.out.println("Die 1: " + dice.GetDie1());
        System.out.println("Die 2: " + dice.GetDie2());
        System.out.println("Total: " + dice.GetTotal());
        if (dice.IsDouble()) {
            System.out.println("DOUBLE! Extra turn granted.");
        }
    }

    /**
     * Displays the section header before printing the updated board state.
     */
    public void ShowUpdatedBoardHeader() {
        System.out.println("\nUpdated board:");
    }

    /**
     * Notifies the player that they have earned an extra consecutive turn.
     */
    public void ShowExtraTurn() {
        System.out.println("You have another turn!");
    }

    /**
     * Announces a player who has finished all their horses and received a rank.
     *
     * @param player the player who completed their horses
     */
    public void ShowWinnerDeclared(Player player) {
        if (player != null) {
            System.out.println("\n*** CONGRATULATIONS! Player " + player.GetColour()
                    + " has finished in Rank " + player.GetRank() + "! ***\n");
        }
    }

    /**
     * Displays the final standings from rank 1 through 4, followed by any
     * remaining players who had not finished when the game ended.
     *
     * @param players the array of players in the game
     */
    public void ShowFinalRankings(Player[] players) {
        System.out.println("\n========== FINAL RANKINGS ==========");
        if (players == null) {
            return;
        }

        // Print players who finished in order of assigned rank (1..N)
        int highestAssignedRank = 0;
        for (int r = 1; r <= players.length; r++) {
            for (Player p : players) {
                if (p != null && p.GetRank() == r) {
                    System.out.println("Rank " + r + ": Player " + p.GetColour());
                    if (r > highestAssignedRank) {
                        highestAssignedRank = r;
                    }
                }
            }
        }

        // Display any remaining unfinished players after the ranked finishers
        int nextRank = highestAssignedRank + 1;
        for (Player p : players) {
            if (p != null && !p.HasFinished()) {
                System.out.println("Rank " + nextRank + ": Player " + p.GetColour() + " (Unfinished)");
                nextRank++;
            }
        }
    }

    /**
     * Displays the game-over banner once all active play has concluded.
     */
    public void ShowGameOver() {
        System.out.println("========== GAME OVER ==========");
    }

    /**
     * Informs the player that no valid moves are available for the current roll
     * and that their turn will be skipped.
     */
    public void ShowNoAvailableMoves() {
        System.out.println("You have no available moves. Turn skipped.");
    }

    /**
     * Displays the action selection menu when a player can either release a horse
     * from base or move an existing horse on the board.
     */
    public void ShowActionMenu() {
        System.out.println("\nChoose your action:");
        System.out.println("1. Release a horse from base: ");
        System.out.println("2. Move a horse on the board: ");
    }

    /**
     * Notifies the player that releasing a horse from base is their only available action.
     */
    public void ShowCanReleaseFromBase() {
        System.out.println("\nYou can release a horse from base.");
    }

    /**
     * Notifies the player that moving an already deployed horse is their only available action.
     */
    public void ShowMustMoveExistingHorse() {
        System.out.println("\nYou must move an existing horse.");
    }

    /**
     * Lists all horses in the player's base that are eligible to be released onto the track.
     *
     * @param horses    the array of all horses belonging to the player
     * @param available boolean array where true indicates the corresponding horse can leave base
     */
    public void ShowBaseHorses(Horse[] horses, boolean[] available) {
        System.out.println("\nHorses available in base:");
        for (int i = 0; i < horses.length; i++) {
            if (available[i]) {
                // Display 1-based menu index to match user input expectations
                System.out.println((i + 1) + ". Horse Level " + horses[i].GetLevel());
            }
        }
    }

    /**
     * Confirms that the chosen horse has left its base and entered its starting square.
     *
     * @param horse the horse that was just released
     */
    public void ShowHorseReleased(Horse horse) {
        System.out.println("Horse Level " + horse.GetLevel() + " has left the base!");
    }

    /**
     * Lists all deployed horses eligible to move along with their current distance
     * and ladder status.
     *
     * @param horses    the array of all horses belonging to the player
     * @param available boolean array where true indicates the corresponding horse can move
     */
    public void ShowMovableHorses(Horse[] horses, boolean[] available) {
        System.out.println("\nHorses available to move:");
        for (int i = 0; i < horses.length; i++) {
            if (available[i]) {
                String status = "";
                // Distance 52 means a full lap is complete and the horse is ready for ladder step 1
                if (horses[i].GetDistance() == 52) {
                    status = " [At StartSquare -> Ready for Ladder 1]";
                } else if (horses[i].GetDistance() > 52) {
                    // Distances 53..58 correspond to ladder steps 1..6
                    status = " [On Ladder Step " + (horses[i].GetDistance() - 52) + "]";
                }
                System.out.println((i + 1) + ". Horse Level " + horses[i].GetLevel()
                        + " | Distance: " + horses[i].GetDistance() + status);
            }
        }
    }

    /**
     * Confirms that the selected horse on the board has completed its move.
     *
     * @param horse the horse that just moved
     */
    public void ShowHorseMoved(Horse horse) {
        System.out.println("Horse Level " + horse.GetLevel() + " moved successfully!");
    }

    /**
     * Prompts a player whose Level 1 horse landed on an untrapped square whether
     * they want to place its one-time trap.
     */
    public void PromptTrapPlacement() {
        System.out.println("\n[TRAP SYSTEM] This horse is Level 1 and has not placed a trap yet.");
        System.out.print("Do you want to set a trap on this square? (1: Yes, 0: No): ");
    }

    /**
     * Confirms that a trap has been placed on the horse's current square and will
     * remain active until a higher-level opponent steps on it.
     */
    public void ShowTrapSet() {
        System.out.println("Trap set! This horse cannot place another trap.");
    }

    /**
     * Displays the generic input prompt for a numeric menu choice.
     */
    public void PromptChoice() {
        System.out.print("Your choice: ");
    }

    /**
     * Displays an error message when the user enters an out-of-range or non-numeric menu choice.
     */
    public void ShowInvalidChoice() {
        System.out.println("Invalid choice. Try again.");
    }

    /**
     * Displays the prompt asking the player to pick one of their available horses.
     *
     * @param message the prompt text to display
     */
    public void PromptHorseSelection(String message) {
        System.out.print(message);
    }

    /**
     * Displays an error message when the selected horse index is invalid or cannot move.
     */
    public void ShowUnavailableHorse() {
        System.out.println("This horse is not available. Try again.");
    }

    /**
     * Builds and prints the entire 15x15 Ludo board in the console, including
     * the four home bases, coloured ladders, main 52-square track, colour-coded traps,
     * and horses.
     *
     * @param board the game board to display
     */
    public void ShowBoard(Board board) {
        int size = 15;
        String[][] matrix = new String[size][size];

        // Initialize every cell with an empty placeholder
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                matrix[i][j] = "[ . ]";
            }
        }

        // Fill the four 6x6 corner home bases
        fillArea(matrix, 0, 0, 6, 6, "[StB]");
        fillArea(matrix, 0, 9, 6, 15, "[StR]");
        fillArea(matrix, 9, 0, 15, 6, "[StY]");
        fillArea(matrix, 9, 9, 15, 15, "[StG]");

        // Draw default empty ladder cells for each colour before placing horses on them
        for (int i = 1; i <= 6; i++) {
            matrix[i][7] = "[ B ]";
        }
        for (int j = 8; j <= 13; j++) {
            matrix[7][j] = "[ R ]";
        }
        for (int i = 8; i <= 13; i++) {
            matrix[i][7] = "[ G ]";
        }
        for (int j = 1; j <= 6; j++) {
            matrix[7][j] = "[ Y ]";
        }

        // Overlay active track squares and ladder squares onto the 15x15 grid
        mapTrackToMatrix(board, matrix);
        mapLaddersToMatrix(board, matrix);

        System.out.println("\n          =================== LUDO BOARD 15x15 ===================");
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                System.out.print(matrix[i][j]);
            }
            System.out.println();
        }
        System.out.println("          =========================================================\n");
    }

    /**
     * Fills a rectangular region of the 15x15 display matrix with a fixed cell label.
     *
     * @param board    the 15x15 string matrix
     * @param startRow starting row index (inclusive)
     * @param startCol starting column index (inclusive)
     * @param endRow   ending row index (exclusive)
     * @param endCol   ending column index (exclusive)
     * @param label    5-character cell string used to fill the area
     */
    private void fillArea(String[][] board, int startRow, int startCol,
                          int endRow, int endCol, String label) {
        for (int i = startRow; i < endRow; i++) {
            for (int j = startCol; j < endCol; j++) {
                board[i][j] = label;
            }
        }
    }

    /**
     * Formats a single horse as a board token combining its colour initial
     * and level (e.g., "[R1]", "[B3]").
     *
     * @param horse the horse to format
     * @return formatted cell label for the horse
     */
    private String formatHorseLabel(Horse horse) {
        return "[" + horse.GetColour().charAt(0) + horse.GetLevel() + "]";
    }

    /**
     * Formats a trap token using the first letter of the trap owner's colour followed
     * by 'T' (e.g., Red -> "[RT]", Green -> "[GT]", Blue -> "[BT]", Yellow -> "[YT]").
     *
     * @param trapColour the colour of the player who set the trap
     * @return formatted trap label for the board
     */
    private String formatTrapLabel(String trapColour) {
        if (trapColour != null && !trapColour.isEmpty()) {
            // Use the first character of the colour name (R, G, B, Y) + 'T'
            char initial = Character.toUpperCase(trapColour.charAt(0));
            return "[" + initial + "T]";
        }
        return "[TR]";
    }

    /**
     * Returns the display priority rank of a horse's colour (Red = 0, Blue = 1,
     * Green = 2, Yellow = 3).
     *
     * @param horse the horse whose colour priority is checked
     * @return integer priority rank (lower values take precedence), or LOWEST_PRIORITY if unknown
     */
    private int getColourPriority(Horse horse) {
        if (horse == null || horse.GetColour() == null) {
            return LOWEST_PRIORITY;
        }
        for (int i = 0; i < COLOUR_PRIORITY.length; i++) {
            if (COLOUR_PRIORITY[i].equals(horse.GetColour())) {
                return i;
            }
        }
        return LOWEST_PRIORITY;
    }

    /**
     * Determines the display token for horses occupying a given square:
     * - If 2 horses of the same level share the square, displays "[2H ]".
     * - If 1 horse remains (e.g., after the other was captured/trapped and sent back to base),
     *   displays that surviving horse's colour initial and level (e.g., "[B1]").
     * - If multiple horses exist in other cases, selects the highest-priority colour
     *   according to Red > Blue > Green > Yellow.
     *
     * @param square the square whose occupying horses are being formatted
     * @return the formatted cell token, or null if no horses are on the square
     */
    private String formatSquareHorses(Square square) {
        int count = square.GetNumHorses();
        Horse[] horses = square.GetHorses();
        if (count <= 0 || horses == null) {
            return null;
        }

        // Two horses of the same level standing together are rendered as "[2H ]"
        if (count == 2 && horses[0] != null && horses[1] != null
                && horses[0].GetLevel() == horses[1].GetLevel()) {
            return "[2H ]";
        }

        // Pick the sole remaining horse, or resolve ties via Red > Blue > Green > Yellow
        Horse chosen = horses[0];
        for (int i = 1; i < count && i < horses.length; i++) {
            Horse candidate = horses[i];
            if (candidate != null && (chosen == null
                    || getColourPriority(candidate) < getColourPriority(chosen))) {
                chosen = candidate;
            }
        }

        return chosen != null ? formatHorseLabel(chosen) : null;
    }

    /**
     * Maps all 52 main track squares onto the 15x15 matrix, rendering occupying
     * horses first and falling back to "[<ColourInitial>T]" (e.g., "[RT]", "[GT]")
     * when an active trap is present on an unoccupied square.
     *
     * @param board  the game board containing the track squares
     * @param matrix the 15x15 matrix being populated
     */
    private void mapTrackToMatrix(Board board, String[][] matrix) {
        for (int i = 0; i < 52; i++) {
            Square square = board.GetSquare(i);

            if (square != null) {
                int[] coords = getCoordinatesForSquare(i);

                if (coords != null) {
                    String occupant = formatSquareHorses(square);
                    if (occupant != null) {
                        matrix[coords[0]][coords[1]] = occupant;
                    } else if (square.HasTrap()) {
                        // Show owner initial + 'T' (e.g., [RT] for Red, [GT] for Green)
                        matrix[coords[0]][coords[1]] = formatTrapLabel(square.GetTrapColour());
                    }
                }
            }
        }
    }

    /**
     * Maps all 6 ladder steps for each of the four colours onto their respective
     * inner lanes on the 15x15 board matrix whenever a horse occupies a step.
     *
     * @param board  the game board containing the ladders
     * @param matrix the 15x15 matrix being populated
     */
    private void mapLaddersToMatrix(Board board, String[][] matrix) {
        // Red ladder runs horizontally from right (col 13) toward center (col 8) on row 7
        for (int step = 1; step <= 6; step++) {
            Square sq = board.GetLadderSquare("Red", step);
            if (sq != null) {
                String occupant = formatSquareHorses(sq);
                if (occupant != null) {
                    matrix[7][14 - step] = occupant;
                }
            }
        }

        // Blue ladder runs vertically downward from row 1 to row 6 on col 7
        for (int step = 1; step <= 6; step++) {
            Square sq = board.GetLadderSquare("Blue", step);
            if (sq != null) {
                String occupant = formatSquareHorses(sq);
                if (occupant != null) {
                    matrix[step][7] = occupant;
                }
            }
        }

        // Yellow ladder runs horizontally from left (col 1) toward center (col 6) on row 7
        for (int step = 1; step <= 6; step++) {
            Square sq = board.GetLadderSquare("Yellow", step);
            if (sq != null) {
                String occupant = formatSquareHorses(sq);
                if (occupant != null) {
                    matrix[7][step] = occupant;
                }
            }
        }

        // Green ladder runs vertically upward from row 13 to row 8 on col 7
        for (int step = 1; step <= 6; step++) {
            Square sq = board.GetLadderSquare("Green", step);
            if (sq != null) {
                String occupant = formatSquareHorses(sq);
                if (occupant != null) {
                    matrix[14 - step][7] = occupant;
                }
            }
        }
    }

    /**
     * Converts a 0-based main track index (0 to 51) into its corresponding
     * {row, col} coordinates in the 15x15 display matrix.
     *
     * @param index the track square index (0-51)
     * @return a 2-element {row, col} array, or null if the index is out of bounds
     */
    private int[] getCoordinatesForSquare(int index) {
        int[][] trackCoords = {
                {7, 14}, {7, 13}, {7, 12}, {7, 11}, {7, 10}, {7, 9}, {7, 8},
                {6, 8}, {5, 8}, {4, 8}, {3, 8}, {2, 8}, {1, 8},
                {0, 7}, {0, 6}, {1, 6}, {2, 6}, {3, 6}, {4, 6}, {5, 6}, {6, 6},
                {6, 5}, {6, 4}, {6, 3}, {6, 2}, {6, 1},
                {7, 0}, {8, 1}, {8, 2}, {8, 3}, {8, 4}, {8, 5}, {8, 6},
                {9, 6}, {10, 6}, {11, 6}, {12, 6}, {13, 6}, {14, 6},
                {14, 7}, {14, 8}, {13, 8}, {12, 8}, {11, 8}, {10, 8},
                {9, 8}, {8, 8}, {8, 9}, {8, 10}, {8, 11}, {8, 12}, {8, 13}
        };

        if (index >= 0 && index < trackCoords.length) {
            return trackCoords[index];
        }

        return null;
    }
}
