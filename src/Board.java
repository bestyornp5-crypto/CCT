// Programmer: Arav
// Board class: holds every square in the game, the 52-square track and
// one 6-step ladder for each colour. It works out where a horse would land,
// checks if a move is allowed, and moves horses between squares.

public class Board{
  // how many squares are on the track
  public final static int TRACK_SIZE = 52;
  // how far apart each colour's start square is on the track
  public final static int START_GAP = 13;
  // how many colours (players) there can be
  public final static int NUM_COLOURS = 4;
  // how many steps each ladder has (step 6 is the top)
  public final static int LADDER_STEPS = 6;
  // the distance a horse has travelled when it's back on its start square after a full lap
  public final static int FULL_LAP = 52;

  // the 52 squares of the track, numbered 0 to 51
  private Square[] track;
  // one ladder per colour: ladders[colour][step - 1], steps 1 to 6 (step 6 is the top)
  private Square[][] ladders;

  // DEVELOPED BY: ARAV
  /* Creates the board. Makes the track and ladder arrays,
   * then fills them with squares. */
  public Board(){
    track = new Square[TRACK_SIZE];
    ladders = new Square[NUM_COLOURS][LADDER_STEPS];
    buildTrack();
    buildLadders();
  }

  // DEVELOPED BY: ARAV
  /* Fills the track with 52 squares. Every 13th square (0, 13, 26, 39)
   * is a colour's start square, and the rest are normal squares. */
  private void buildTrack(){
    // the colours in the order of their start squares
    String[] colours = {"Red", "Blue", "Yellow", "Green"};
    for(int i = 0; i < TRACK_SIZE; i++){
      if(i % START_GAP == 0){
        // i / 13 gives 0, 1, 2 or 3, which picks the right colour
        track[i] = new StartSquare(i, colours[i / START_GAP]);
      }
      else{
        track[i] = new NormalSquare(i);
      }
    }
  }

  // DEVELOPED BY: ARAV
  /* Fills each colour's ladder. Steps 1 to 5 are ladder squares
   * and step 6 is the top square, where a horse finishes. */
  private void buildLadders(){
    String[] colours = {"Red", "Blue", "Yellow", "Green"};
    for(int c = 0; c < NUM_COLOURS; c++){
      for(int step = 1; step < LADDER_STEPS; step++){
        // step 1 is stored at index 0, so it's step - 1
        ladders[c][step - 1] = new LadderSquare(colours[c], step);
      }
      ladders[c][LADDER_STEPS - 1] = new TopSquare(colours[c]);
    }
  }

  // DEVELOPED BY: ARAV
  /* Turns a colour into a number so it can be used as an array index.
   * Red = 0, Blue = 1, Yellow = 2, Green = 3.
   * @param colour - the colour to look up.
   * @return - the colour's number, or -1 if it isn't a real colour. */
  private int colourIndex(String colour){
    if(colour.equals("Red")){
      return 0;
    }
    else if(colour.equals("Blue")){
      return 1;
    }
    else if(colour.equals("Yellow")){
      return 2;
    }
    else if(colour.equals("Green")){
      return 3;
    }
    return -1;
  }

  // DEVELOPED BY: ARAV
  /* Gives back one square on the track.
   * @param position - which track square (0 to 51).
   * @return - that square, or null if the position isn't on the track. */
  public Square GetSquare(int position){
    // stays null unless the position is really on the track
    Square result = null;
    if(position >= 0 && position < TRACK_SIZE){
      result = track[position];
    }
    return result;
  }

  // DEVELOPED BY: ARAV
  /* Gives back one step of a colour's ladder.
   * @param colour - whose ladder it is.
   * @param step - which step (1 to 6, 6 is the top).
   * @return - that ladder square, or null if the colour or step isn't real. */
  public Square GetLadderSquare(String colour, int step){
    int c = colourIndex(colour);
    // stays null unless the colour and step are both real
    Square result = null;
    if(c != -1 && step >= 1 && step <= LADDER_STEPS){
      result = ladders[c][step - 1];
    }
    return result;
  }

  // DEVELOPED BY: ARAV
  /* Gives back a colour's start square (Red 0, Blue 13, Yellow 26, Green 39).
   * @param colour - whose start square it is.
   * @return - that start square, or null if the colour isn't real. */
  public Square GetStartSquare(String colour){
    int c = colourIndex(colour);
    // stays null unless the colour is real
    Square result = null;
    if(c != -1){
      // each colour's start square is 13 squares after the last one
      result = track[c * START_GAP];
    }
    return result;
  }

  // DEVELOPED BY: ARAV
  /* Works out which square a horse would land on with this roll.
   * Uses how far the horse has travelled from its start square:
   * 0 to 51 = going round the track, 52 = back on its start square after a full lap,
   * 53 to 58 = on ladder steps 1 to 6.
   * If a roll would take a horse past its start square, it just stops on it.
   * It doesn't check the dice rules for the square, CanEnter() does that.
   * @param h - the horse that would move.
   * @param dice - the dice that were rolled.
   * @return - the square it would land on, or null if it can't go anywhere. */
  public Square FindTarget(Horse h, Dice dice){
    // stays null if the horse can't go anywhere
    Square result = null;
    int c = colourIndex(h.GetColour());
    int distance = h.GetDistance();
    if(h.GetCurrentSquare() == null){
      // a horse with no square is in base, so it would come out onto its start square
      result = GetStartSquare(h.GetColour());
    }
    else if(distance >= FULL_LAP){
      // the lap is done (or it's already on the ladder), so it climbs one step at a time
      int nextStep = distance - FULL_LAP + 1;
      // if nextStep is past 6 it's already at the top, so result stays null
      if(nextStep <= LADDER_STEPS){
        result = ladders[c][nextStep - 1];
      }
    }
    else{
      int newDistance = distance + dice.GetTotal();
      // a roll that goes past the start square just stops on it
      if(newDistance > FULL_LAP){
        newDistance = FULL_LAP;
      }
      // % 52 wraps it back round to 0 after square 51
      int position = (c * START_GAP + newDistance) % TRACK_SIZE;
      result = track[position];
    }
    return result;
  }

  // DEVELOPED BY: ARAV
  /* Checks if a horse is allowed to move with this roll.
   * Finds the square it would land on, then asks that square if it can go there.
   * This is where polymorphism happens: Java runs the CanEnter() of whatever
   * type of square it is (normal, start, ladder or top).
   * @param h - the horse that would move.
   * @param dice - the dice that were rolled.
   * @return - true if the horse can move, false if not. */
  public boolean CanMove(Horse h, Dice dice){
    Square target = FindTarget(h, dice);
    if(target == null){
      return false;
    }
    return target.CanEnter(h, dice);
  }

  // DEVELOPED BY: ARAV
  /* Moves a horse to the square it lands on with this roll.
   * Takes it off its old square, puts it on the new one, updates how far it's
   * travelled, then runs that square's LandOn() for traps, captures or finishing.
   * Does nothing if the move isn't allowed.
   * @param h - the horse being moved.
   * @param dice - the dice that were rolled. */
  public void MoveHorse(Horse h, Dice dice){
    // only move if the move is allowed
    if(CanMove(h, dice)){
      Square target = FindTarget(h, dice);
      Square oldSquare = h.GetCurrentSquare();
      int newDistance;
      if(oldSquare == null){
        // coming out of base onto the start square
        newDistance = 0;
      }
      else{
        // a level 1 horse's own trap disappears when it moves away
        // (checking the colour so it can't wipe out an opponent's trap)
        if(h.GetLevel() == 1 && oldSquare.HasTrap() && oldSquare.GetTrapColour().equals(h.GetColour())){
          oldSquare.ClearTrap();
        }
        oldSquare.RemoveHorse(h);
        if(h.GetDistance() >= FULL_LAP){
          // on the ladder it only goes up one step
          newDistance = h.GetDistance() + 1;
        }
        else{
          newDistance = h.GetDistance() + dice.GetTotal();
          // a roll that goes past the start square just stops on it
          if(newDistance > FULL_LAP){
            newDistance = FULL_LAP;
          }
        }
      }
      target.AddHorse(h);
      h.SetCurrentSquare(target);
      h.SetDistance(newDistance);
      // done last, since landing might send the horse back to base
      target.LandOn(h);
    }
  }
}
