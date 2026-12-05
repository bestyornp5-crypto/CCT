// Programmer: Arav
// NormalSquare class: a plain square on the 52-square track.
// Any horse can move onto it, and when a horse lands here it can spring a trap
// or capture another horse. Child of Square.

public class NormalSquare extends Square{

  // DEVELOPED BY: ARAV
  /* Creates a normal square at the given spot on the track.
   * Position is private in Square, so super() passes it up to Square's constructor.
   * @param position - where this square is on the track (0-51). */
  public NormalSquare(int position){
    super(position);
  }

  // DEVELOPED BY: ARAV
  /* Checks if a horse can move onto this square.
   * A normal square has no special rule, so any horse can move here.
   * (Board already checks the roll distance in FindTarget().)
   * @param h - the horse trying to move here.
   * @param dice - the dice that were rolled.
   * @return - always true. */
  public boolean CanEnter(Horse h, Dice dice){
    return true;
  }

  // DEVELOPED BY: ARAV
  /* What happens after a horse lands here. Checks for a trap first.
   * If the trap didn't catch the horse, it then checks for captures.
   * @param h - the horse that just landed here. */
  public void LandOn(Horse h){
    // if the trap caught the horse it's back in base, so it can't capture anyone
    if(!SpringTrap(h)){
      Capture(h);
    }
  }
}
