// Programmer: Arav
// StartSquare class: the square each colour's horses come out of base onto
// (Red 0, Blue 13, Yellow 26, Green 39). It's on the track, so it isn't safe.
// Child of Square. Its CanEnter() is different because leaving base needs a double.

public class StartSquare extends Square{
  // which colour this start square belongs to ("Red", "Blue", "Yellow" or "Green")
  private String colour;

  // DEVELOPED BY: ARAV
  /* Creates a start square for one colour.
   * Position is private in Square, so super() passes it up to Square's constructor.
   * @param position - where this square is on the track (0, 13, 26 or 39).
   * @param colour - the colour this start square belongs to. */
  public StartSquare(int position, String colour){
    super(position);
    this.colour = colour;
  }

  // DEVELOPED BY: ARAV
  /* Gives back which colour this start square belongs to.
   * @return - the colour of this start square. */
  public String GetColour(){
    return colour;
  }

  // DEVELOPED BY: ARAV
  /* Checks if a horse can move onto this square.
   * A horse still in base can only come out onto it with a double.
   * A horse already on the track can always land here.
   * @param h - the horse trying to move here.
   * @param dice - the dice that were rolled.
   * @return - true if the horse can move here, false if not. */
  public boolean CanEnter(Horse h, Dice dice){
    // a horse with no current square is still in base
    if(h.GetCurrentSquare() == null){
      return dice.IsDouble();
    }
    return true;
  }

  // DEVELOPED BY: ARAV
  /* What happens after a horse lands here. Start squares aren't safe,
   * so it works like a normal square: check for a trap, then for captures.
   * @param h - the horse that just landed here. */
  public void LandOn(Horse h){
    // if the trap caught the horse it's back in base, so it can't capture anyone
    if(!SpringTrap(h)){
      Capture(h);
    }
  }
}
