// Programmer: Arav
// LadderSquare class: one step (1-5) on a colour's ladder. Only horses of that
// colour can climb it, one step at a time, and only 1 horse fits on each step.
// Ladder squares are safe, so there are no traps or captures here. Child of Square.
// (Step 6, the top, is a TopSquare, which is a child of this class.)

public class LadderSquare extends Square{
  // which colour's ladder this step is on
  private String colour;
  // which step of the ladder this is (1-6)
  private int step;

  // DEVELOPED BY: ARAV
  /* Creates one step of a colour's ladder.
   * The step number is passed up to Square as the square's position.
   * @param colour - whose ladder this step is on.
   * @param step - which step of the ladder it is (1-6). */
  public LadderSquare(String colour, int step){
    super(step);
    this.colour = colour;
    this.step = step;
  }

  // DEVELOPED BY: ARAV
  /* Gives back whose ladder this step is on.
   * @return - the colour of this ladder. */
  public String GetColour(){
    return colour;
  }

  // DEVELOPED BY: ARAV
  /* Gives back which step of the ladder this is.
   * @return - the step number (1-6). */
  public int GetStep(){
    return step;
  }

  // DEVELOPED BY: ARAV
  /* Checks if a horse can climb onto this ladder step with this roll.
   * Only a horse of this ladder's colour can climb it, and only 1 horse fits on
   * each step. Step 1 needs a 1-1. Steps 2-5 can only be reached from the step
   * below, and need a dice total equal to the step number or any double.
   * @param h - the horse trying to climb here.
   * @param dice - the dice that were rolled.
   * @return - true if the horse can climb onto this step, false if not. */
  public boolean CanEnter(Horse h, Dice dice){
    // only this colour's horses can use this ladder
    if(!h.GetColour().equals(colour)){
      return false;
    }
    // only 1 horse fits on each step
    if(GetNumHorses() != 0){
      return false;
    }
    int distance = h.GetDistance();
    // a distance of 52 means the horse is back on its start square, ready for step 1
    if(distance == Board.FULL_LAP && step == 1){
      return dice.GetDie1() == 1 && dice.GetDie2() == 1;
    }
    // already on the ladder, so it can only go up to the next step
    if(distance > Board.FULL_LAP){
      int currentStep = distance - Board.FULL_LAP;
      if(step == currentStep + 1){
        return dice.GetTotal() == step || dice.IsDouble();
      }
    }
    return false;
  }

  // DEVELOPED BY: ARAV
  /* What happens after a horse lands on this ladder step.
   * Ladder squares are safe, so there are no traps or captures, and nothing
   * else happens. Board's MoveHorse() has already put the horse here and
   * updated its square and distance.
   * @param h - the horse that just landed here. */
  public void LandOn(Horse h){
    // nothing happens on a ladder step, it's safe
  }
}
