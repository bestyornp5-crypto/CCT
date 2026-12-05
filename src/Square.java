// Programmer: Arav
// Square class (abstract): the parent of every square on the board.
// Holds what every square has in common: its position, the horses standing on it,
// and whether it has a trap. Each child class writes its own CanEnter() and LandOn() rules.

public abstract class Square{
  // the most horses that can be on one square (every horse in the game)
  private final static int MAX_HORSES = 16;
  // the lowest level a trap can catch (level 1 horses can't be trapped)
  private final static int TRAP_MIN_LEVEL = 2;

  // where this square is (0-51 on the track, or the step number on a ladder)
  private int position;
  // the horses standing on this square (MAX_HORSES slots, so it can never overflow)
  private Horse[] horses;
  // how many horses are on this square, and also the next free slot in horses[]
  private int numHorses;
  // true if a level 1 horse has set a trap on this square
  private boolean trap;
  // the colour of the player who set the trap ("" means no trap)
  private String trapColour;
  
  // DEVELOPED BY: ARAV
  /* Creates a square at the given position with no horses and no trap.
   * @param position - where this square is on the board. */
  public Square(int position){
    this.position = position;
    horses = new Horse[MAX_HORSES];
    numHorses = 0;
    trap = false;
    trapColour = "";
  }
  
  // DEVELOPED BY: ARAV
  /* Gives back where this square is on the board.
   * @return - the position of this square. */
  public int GetPosition(){
    return position;
  }
  
  // DEVELOPED BY: ARAV
  /* Gives back the array of horses on this square.
   * Only the first GetNumHorses() slots are real horses, the rest are null.
   * @return - the horses array. */
  public Horse[] GetHorses(){
    return horses;
  }
  
  // DEVELOPED BY: ARAV
  /* Gives back how many horses are standing on this square.
   * @return - the number of horses on this square. */
  public int GetNumHorses(){
    return numHorses;
  }
  
  // DEVELOPED BY: ARAV
  /* Puts a horse on this square. numHorses is the next free slot,
   * so the horse goes there, then the count goes up by 1.
   * @param h - the horse being added. */
  public void AddHorse(Horse h){
    horses[numHorses] = h;
    numHorses++;
  }
  
  // DEVELOPED BY: ARAV
  /* Takes a horse off this square. Finds it with a linear search (Lesson 22),
   * shifts every horse after it one slot left to close the gap,
   * clears the old last slot and lowers the count.
   * If the horse isn't on this square, nothing happens.
   * @param h - the horse being removed. */
  public void RemoveHorse(Horse h){
    // -1 means the horse hasn't been found yet
    int index = -1;
    // linear search for the horse
    for(int i = 0; i < numHorses; i++){
      if(horses[i] == h){
        index = i;
      }
    }
    // only remove it if it was actually found
    if(index != -1){
      // shift every horse after it one slot to the left
      for(int i = index; i < numHorses-1; i++){
        horses[i] = horses[i + 1];
      }
      // the last horse is now in 2 slots, so clear the extra copy
      horses[numHorses - 1] = null;
      numHorses--;
    }
  }
  
  // DEVELOPED BY: ARAV
  /* Checks if this square has a trap on it.
   * @return - true if there's a trap, false if not. */
  public boolean HasTrap(){
    return trap;
  }
  
  // DEVELOPED BY: ARAV
  /* Puts a trap on this square and remembers who set it,
   * so the trap only catches opponents.
   * @param colour - the colour of the player setting the trap. */
  public void SetTrap(String colour){
    trap = true;
    trapColour = colour;
  }
  
  // DEVELOPED BY: ARAV
  /* Takes the trap off this square (used when the level 1 horse
   * moves away or gets captured). Resets it to how the constructor set it. */
  public void ClearTrap(){
    trap = false;
    trapColour = "";
  }
  
  // DEVELOPED BY: ARAV
  /* Gives back the colour of the player who set the trap on this square.
   * Displayer uses it to show whose trap it is.
   * @return - the trap's colour, or "" if there's no trap. */
  public String GetTrapColour(){
    return trapColour;
  }
  
  // DEVELOPED BY: ARAV
  /* Checks if the horse that just landed gets caught by a trap.
   * It's caught if there's a trap, the horse is an opponent of whoever set it,
   * and the horse is level 2 or higher. A caught horse goes back to base.
   * @param h - the horse that just landed on this square.
   * @return - true if the horse got caught (so LandOn() skips Capture()), false if not. */
  public boolean SpringTrap(Horse h){
    if(HasTrap() && !h.GetColour().equals(trapColour) && h.GetLevel() >= TRAP_MIN_LEVEL){
      // take it off this square first so it isn't still listed here
      RemoveHorse(h);
      h.SendToBase();
      return true;
    }
    return false;
  }
  
  // DEVELOPED BY: ARAV
  /* Checks for captures after a horse lands here. For every opponent on this
   * square, the lower-level horse goes back to base, whichever one moved.
   * Same level means nothing happens. Loops backwards so removing a horse
   * only shifts slots that were already checked.
   * @param h - the horse that just landed on this square. */
  public void Capture(Horse h){
    for(int i = numHorses - 1; i >= 0; i--){
      Horse other = horses[i];
      // skip horses of the same colour (this also skips h itself)
      if(!other.GetColour().equals(h.GetColour())){
        if(other.GetLevel() < h.GetLevel()){
          // the opponent is lower, so it goes back to base
          RemoveHorse(other);
          other.SendToBase();
        }
        else if(h.GetLevel() < other.GetLevel()){
          // the horse that moved is lower, so it goes back to base
          RemoveHorse(h);
          h.SendToBase();
          // h is gone, so stop checking
          break;
        }
      }
    }
  }
  
  // DEVELOPED BY: ARAV
  /* Checks if a horse is allowed to move onto this square with this roll.
   * Abstract because every type of square has different rules,
   * so each child class has to write its own version.
   * @param h - the horse trying to move here.
   * @param dice - the dice that were rolled.
   * @return - true if the horse can move here, false if not. */
  public abstract boolean CanEnter(Horse h, Dice dice);
  
  // DEVELOPED BY: ARAV
  /* What happens after a horse lands on this square (traps, captures, finishing).
   * Abstract because every type of square has different rules.
   * @param h - the horse that just landed here. */
  public abstract void LandOn(Horse h);
}
