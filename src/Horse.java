// Programmer: Delta
// Horse class: one of a player's 4 horses. Stores its level (1-4), its colour,
// which square it's on (null means it's in base), how far it has travelled from
// its start square, and whether it has placed a trap.

public class Horse {
    // THE FINAL STATIC VARIABLE
    // the 4 horse levels (constants, so they can't be changed)
    public final static int LEV_1 = 1;
    public final static int LEV_2 = 2;
    public final static int LEV_3 = 3;
    public final static int LEV_4 = 4;

    // the horse's level (1-4), which never changes
    private int level;
    // squares travelled from its start square:
    // 0-51 = on the track, 52 = back on its start square after a full lap, 53-58 = ladder steps 1-6
    private int distanceGone;
    // the horse's colour ("Red", "Blue", "Yellow" or "Green")
    private String color;
    // true if this horse has placed a trap
    private boolean hasPlacedTrap;
    // the square the horse is standing on (null means it's in base)
    private Square currentSquare;

    // DEVELOPED BY: DELTA
    /* Creates a horse in base, with no distance travelled and no trap placed.
     * @param color - the horse's colour.
     * @param level - the horse's level (1-4). */
    public Horse(String color, int level ){
        this.level = level;
        this.color = color;
        this.distanceGone = 0;
        this.currentSquare = null;
        this.hasPlacedTrap = false;
    }

    // DEVELOPED BY: DELTA
    /* Checks if this horse has placed a trap.
     * @return - true if it has placed a trap, false if not. */
    public boolean HasPlacedTrap() {
        return this.hasPlacedTrap;
    }

    // DEVELOPED BY: DELTA
    /* Sets whether this horse has placed a trap.
     * @param placedTrap - true if it has placed a trap, false if not. */
    public void SetPlacedTrap(boolean placedTrap) {
        this.hasPlacedTrap = placedTrap;
    }

    // DEVELOPED BY: DELTA
    /* Gives back the horse's level.
     * @return - the level (1-4). */
    public int GetLevel(){
        return this.level;
    }

    // DEVELOPED BY: DELTA
    /* Gives back the horse's colour.
     * @return - the colour of the horse. */
    public String GetColour(){
        return this.color;
    }

    // DEVELOPED BY: DELTA
    /* Gives back how far the horse has travelled from its start square.
     * @return - the distance (0-51 track, 52 back on start, 53-58 ladder steps 1-6). */
    public int GetDistance(){
        return this.distanceGone;
    }

    // DEVELOPED BY: DELTA
    /* Changes how far the horse has travelled from its start square.
     * @param distance - the new distance. */
    public void SetDistance(int distance){
        this.distanceGone = distance;
    }

    // DEVELOPED BY: DELTA
    /* Gives back the square the horse is standing on.
     * @return - the current square, or null if the horse is in base. */
    public Square GetCurrentSquare(){
        return this.currentSquare;
    }

    // DEVELOPED BY: DELTA
    /* Changes which square the horse is standing on.
     * @param square - the square it is now on. */
    public void SetCurrentSquare(Square square){
        this.currentSquare = square;
    }

    // DEVELOPED BY: DELTA
    /* Sends the horse back to base after it gets captured or caught by a trap.
     * It has no square and its distance goes back to 0. */
    public void SendToBase(){
        this.currentSquare = null;
        this.distanceGone = 0;
    }
}
