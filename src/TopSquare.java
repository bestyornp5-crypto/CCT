// Programmer: Arav
// TopSquare class: step 6, the top of a colour's ladder, where a horse finishes.
// Child of LadderSquare. It's different from the other steps because every one of
// a player's horses has to finish here, so it holds more than 1 horse.

public class TopSquare extends LadderSquare{

  // DEVELOPED BY: ARAV
  /* Creates the top square of a colour's ladder.
   * The top is always step 6, so it passes 6 up to LadderSquare.
   * @param colour - whose ladder this top square is on. */
  public TopSquare(String colour){
    super(colour, Board.LADDER_STEPS);
  }

  // DEVELOPED BY: ARAV
  /* Checks if a horse can climb onto the top with this roll.
   * Same climbing rule as the other steps (only from step 5, with a total of 6
   * or any double), but there's no 1-horse limit, because all 4 horses need to
   * finish here.
   * @param h - the horse trying to climb here.
   * @param dice - the dice that were rolled.
   * @return - true if the horse can climb onto the top, false if not. */
  public boolean CanEnter(Horse h, Dice dice){
    // only this colour's horses can use this ladder
    if(!h.GetColour().equals(GetColour())){
      return false;
    }
    // a distance of 57 means the horse is on step 5, right below the top
    if(h.GetDistance() != Board.FULL_LAP + Board.LADDER_STEPS - 1){
      return false;
    }
    return dice.GetTotal() == Board.LADDER_STEPS || dice.IsDouble();
  }
}
