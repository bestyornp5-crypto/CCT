// Programmer: Delta

import java.util.Scanner;

/**
 * LudoSys class: acts as the core game controller managing the main game loop,
 * player input, move routing, persistent owner-coloured trap tracking using plain
 * arrays until stepped on by a higher-level horse, and turn transitions, while
 * delegating all console rendering to Displayer.
 */
public class LudoSys {

    /**
     * Maximum number of active trap records stored in the fixed-size arrays
     * (at most 4 Level 1 horses exist in a 4-player game, so 16 is ample capacity).
     */
    private final int MAX_TRAPS = 16;

    private Player[] players;
    private Board board;
    private Dice dice;
    private Displayer displayer;
    private TurnManager turnManager;
    private Square[] trappedSquares;
    private String[] trapColours;
    private int activeTrapCount;

    /**
     * Initializes the Ludo game system by creating the board, dice, displayer,
     * four players (Red, Green, Blue, Yellow), fixed trap arrays, and the turn manager.
     */
    public LudoSys() {
        board = new Board();
        dice = new Dice();
        displayer = new Displayer();
        trappedSquares = new Square[MAX_TRAPS];
        trapColours = new String[MAX_TRAPS];
        activeTrapCount = 0;

        // Create the 4 players in turn order
        players = new Player[4];
        players[0] = new Player("Red");
        players[1] = new Player("Green");
        players[2] = new Player("Blue");
        players[3] = new Player("Yellow");

        turnManager = new TurnManager(players);
    }

    /**
     * Runs the main Ludo game loop until the game is over:
     * starts each turn, waits for the player to roll, updates board state,
     * checks win conditions, and handles extra turns before delegating game-over
     * and final rankings output to Displayer.
     */
    public void PlayGame() {
        Scanner scanner = new Scanner(System.in);
        displayer.ShowGameStart();

        while (!turnManager.IsGameOver()) {
            // Retrieve the active player for this turn
            Player currentPlayer = turnManager.StartTurn();

            displayer.ShowTurnHeader(currentPlayer);
            displayer.PromptRollDice();
            scanner.nextLine();

            // Roll the dice and register the roll with TurnManager (tracks doubles / extra turns)
            dice.Roll();
            turnManager.RegisterDiceRoll(dice);
            displayer.ShowDiceResult(dice);

            // Render board before move, execute player action, then render updated board
            displayer.ShowBoard(board);
            handlePlayerMove(currentPlayer, scanner);

            displayer.ShowUpdatedBoardHeader();
            displayer.ShowBoard(board);

            // Check if the player just completed all 4 horses to claim a finishing rank
            if (currentPlayer.UWon() && !currentPlayer.HasFinished()) {
                turnManager.DeclareWinner(currentPlayer);
                displayer.ShowWinnerDeclared(currentPlayer);
            }

            // Advance turn or grant an extra turn if eligible and the player has not finished
            if (!turnManager.IsGameOver()) {
                boolean hasExtraTurn = turnManager.HasExtraTurn() && !currentPlayer.HasFinished();
                turnManager.EndTurn();
                if (hasExtraTurn) {
                    displayer.ShowExtraTurn();
                }
            }
        }

        displayer.ShowGameOver();
        turnManager.PrintFinalRankings();
        displayer.ShowFinalRankings(players);
    }

    /**
     * Executes a horse movement via Board and preserves owner-coloured traps when
     * a Level 1 horse leaves its trapped square, while removing traps when a
     * higher-level opponent horse (level > 1) steps on them.
     *
     * @param horse the horse being moved
     */
    private void executeMoveWithTrapPersistence(Horse horse) {
        board.MoveHorse(horse, dice);

        // Rebuild active traps using plain arrays without Java collection classes or nested classes
        Square[] nextSquares = new Square[MAX_TRAPS];
        String[] nextColours = new String[MAX_TRAPS];
        int nextCount = 0;

        for (int idx = 0; idx < activeTrapCount; idx++) {
            Square sq = trappedSquares[idx];
            String ownerColour = trapColours[idx];
            if (sq == null || ownerColour == null) {
                continue;
            }

            boolean steppedByHigherLevelOpponent = false;

            // Check if any horse currently standing on sq is an opponent with level > 1
            Horse[] sqHorses = sq.GetHorses();
            int numSqHorses = sq.GetNumHorses();
            for (int i = 0; i < numSqHorses && i < sqHorses.length; i++) {
                Horse h = sqHorses[i];
                if (h != null && !h.GetColour().equals(ownerColour) && h.GetLevel() > 1) {
                    steppedByHigherLevelOpponent = true;
                    break;
                }
            }

            // Also treat the trap as consumed if the moved horse itself is a higher-level
            // opponent that landed on sq and triggered/cleared the trap
            if (!steppedByHigherLevelOpponent
                    && horse != null
                    && !horse.GetColour().equals(ownerColour)
                    && horse.GetLevel() > 1
                    && horse.GetCurrentSquare() == sq) {
                steppedByHigherLevelOpponent = true;
            }

            if (steppedByHigherLevelOpponent) {
                // A higher-level opponent stepped on the trap: let it disappear
                sq.ClearTrap();
            } else {
                // Re-apply the trap with its owner colour if Board cleared it upon departure
                if (!sq.HasTrap()) {
                    sq.SetTrap(ownerColour);
                }
                if (nextCount < MAX_TRAPS) {
                    nextSquares[nextCount] = sq;
                    nextColours[nextCount] = ownerColour;
                    nextCount++;
                }
            }
        }

        trappedSquares = nextSquares;
        trapColours = nextColours;
        activeTrapCount = nextCount;
    }

    /**
     * Evaluates all legal moves for the active player (releasing from base vs. moving
     * on the track/ladder) and routes to the appropriate selection workflow.
     *
     * @param player  the player whose turn is being processed
     * @param scanner the Scanner used to read console input
     */
    private void handlePlayerMove(Player player, Scanner scanner) {
        Horse[] horses = player.GetAllHorse();
        boolean[] baseHorses = new boolean[horses.length];
        boolean[] movableHorses = new boolean[horses.length];
        int baseCount = 0;
        int movableCount = 0;

        // Partition player's horses into releasable base horses and movable board horses
        for (int i = 0; i < horses.length; i++) {
            Horse horse = horses[i];
            if (horse.GetCurrentSquare() == null) {
                // Horse is currently in base; check if dice roll allows deployment
                if (board.CanMove(horse, dice)) {
                    baseHorses[i] = true;
                    baseCount++;
                }
            } else {
                // Horse is already on the track or ladder; check if target square permits entry
                if (board.CanMove(horse, dice)) {
                    movableHorses[i] = true;
                    movableCount++;
                }
            }
        }

        // No legal moves available -> notify player via Displayer and skip turn
        if (baseCount == 0 && movableCount == 0) {
            displayer.ShowNoAvailableMoves();
            return;
        }

        // Route based on whether player has both options or only one category of move
        if (baseCount > 0 && movableCount > 0) {
            displayer.ShowActionMenu();

            int choice = readChoice(scanner, 1, 2);
            if (choice == 1) {
                selectHorseFromBase(horses, baseHorses, baseCount, scanner);
            } else {
                selectHorseToMove(horses, movableHorses, movableCount, scanner);
            }
        } else if (baseCount > 0) {
            displayer.ShowCanReleaseFromBase();
            selectHorseFromBase(horses, baseHorses, baseCount, scanner);
        } else {
            displayer.ShowMustMoveExistingHorse();
            selectHorseToMove(horses, movableHorses, movableCount, scanner);
        }
    }

    /**
     * Prompts the player to choose an available horse from base, moves it onto its
     * starting square, and checks whether a Level 1 trap can be placed.
     *
     * @param horses    the array of all horses belonging to the player
     * @param available boolean array indicating which horses can leave base
     * @param count     the total number of releasable horses in base
     * @param scanner   the Scanner used to read console input
     */
    private void selectHorseFromBase(Horse[] horses, boolean[] available, int count, Scanner scanner) {
        displayer.ShowBaseHorses(horses, available);
        int choice = readAvailableHorse(scanner, available, "Choose a horse to release: ");
        Horse selectedHorse = horses[choice];

        // Deploy horse to StartSquare and apply trap persistence rules
        executeMoveWithTrapPersistence(selectedHorse);
        displayer.ShowHorseReleased(selectedHorse);
        checkAndHandleTrap(selectedHorse, scanner);
    }

    /**
     * Prompts the player to choose an available horse on the board, advances the
     * chosen horse along the track or ladder, and checks for trap placement on the
     * main track.
     *
     * @param horses    the array of all horses belonging to the player
     * @param available boolean array indicating which deployed horses can move
     * @param count     the total number of movable deployed horses
     * @param scanner   the Scanner used to read console input
     */
    private void selectHorseToMove(Horse[] horses, boolean[] available, int count, Scanner scanner) {
        displayer.ShowMovableHorses(horses, available);
        int choice = readAvailableHorse(scanner, available, "Choose a horse to move: ");
        Horse selectedHorse = horses[choice];

        // Advance horse along the track or up its ladder with trap persistence
        executeMoveWithTrapPersistence(selectedHorse);
        displayer.ShowHorseMoved(selectedHorse);

        // Traps can only be placed on main track squares (distance <= 52), not on ladders
        if (selectedHorse.GetDistance() <= 52) {
            checkAndHandleTrap(selectedHorse, scanner);
        }
    }

    /**
     * Checks if a Level 1 horse is eligible to place its single trap on its current
     * square and prompts the player to confirm placement.
     *
     * @param horse   the horse that just completed a move or left base
     * @param scanner the Scanner used to read console input
     */
    private void checkAndHandleTrap(Horse horse, Scanner scanner) {
        // Only Level 1 horses that are on the board and haven't used their trap can set one
        if (horse.GetLevel() == 1 && horse.GetCurrentSquare() != null && !horse.HasPlacedTrap()) {
            Square currentSq = horse.GetCurrentSquare();
            if (!currentSq.HasTrap()) {
                displayer.PromptTrapPlacement();
                int choice = readChoice(scanner, 0, 1);

                if (choice == 1) {
                    currentSq.SetTrap(horse.GetColour());
                    horse.SetPlacedTrap(true);
                    // Record trap in fixed-size arrays so it stays active after horse departs
                    if (activeTrapCount < MAX_TRAPS) {
                        trappedSquares[activeTrapCount] = currentSq;
                        trapColours[activeTrapCount] = horse.GetColour();
                        activeTrapCount++;
                    }
                    displayer.ShowTrapSet();
                }
            }
        }
    }

    /**
     * Repeatedly prompts the user until a valid integer within [min, max] is entered.
     *
     * @param scanner the Scanner used to read console input
     * @param min     the minimum accepted integer value (inclusive)
     * @param max     the maximum accepted integer value (inclusive)
     * @return the validated integer choice
     */
    private int readChoice(Scanner scanner, int min, int max) {
        while (true) {
            displayer.PromptChoice();
            String input = scanner.nextLine();
            try {
                int choice = Integer.parseInt(input);
                if (choice >= min && choice <= max) {
                    return choice;
                }
            } catch (NumberFormatException e) {
                // Non-numeric input falls through to ShowInvalidChoice()
            }
            displayer.ShowInvalidChoice();
        }
    }

    /**
     * Repeatedly prompts the user until they enter the 1-based number of an available horse.
     *
     * @param scanner   the Scanner used to read console input
     * @param available boolean array marking valid horse indices
     * @param message   the prompt message passed to Displayer
     * @return the validated 0-based array index of the chosen horse
     */
    private int readAvailableHorse(Scanner scanner, boolean[] available, String message) {
        while (true) {
            displayer.PromptHorseSelection(message);
            String input = scanner.nextLine();
            try {
                // Convert 1-based menu selection into 0-based array index
                int choice = Integer.parseInt(input) - 1;
                if (choice >= 0 && choice < available.length && available[choice]) {
                    return choice;
                }
            } catch (NumberFormatException e) {
                // Non-numeric input falls through to ShowUnavailableHorse()
            }
            displayer.ShowUnavailableHorse();
        }
    }

    /**
     * Gets the game board instance.
     *
     * @return the Board object
     */
    public Board GetBoard() { return board; }

    /**
     * Gets the dice instance used in the game.
     *
     * @return the Dice object
     */
    public Dice GetDice() { return dice; }

    /**
     * Gets the array of four players participating in the game.
     *
     * @return the array of Player objects
     */
    public Player[] GetPlayers() { return players; }

    /**
     * Gets the turn manager controlling turn progression and rankings.
     *
     * @return the TurnManager object
     */
    public TurnManager GetTurnManager() { return turnManager; }
}
