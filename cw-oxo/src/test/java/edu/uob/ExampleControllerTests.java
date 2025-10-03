package edu.uob;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import edu.uob.OXOMoveException.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.Duration;

class ExampleControllerTests {
  private OXOModel model;
  private OXOController controller;

  // Make a new "standard" (3x3) board before running each test case (i.e. this method runs before every `@Test` method)
  // In order to test boards of different sizes, winning thresholds or number of players, create a separate test file (without this method in it !)
  @BeforeEach
  void setup() {
    model = new OXOModel(3, 3, 3);
    model.addPlayer(new OXOPlayer('X'));
    model.addPlayer(new OXOPlayer('O'));
    controller = new OXOController(model);
  }

  // This next method is a utility function that can be used by any of the test methods to _safely_ send a command to the controller
  void sendCommandToController(String command) {
      // Try to send a command to the server - call will timeout if it takes too long (in case the server enters an infinite loop)
      // Note: this is ugly code and includes syntax that you haven't encountered yet
      String timeoutComment = "Controller took too long to respond (probably stuck in an infinite loop)";
      assertTimeoutPreemptively(Duration.ofMillis(1000), ()-> controller.handleIncomingCommand(command), timeoutComment);
  }


  // (My own) utility function that simulates the player pressing the Esc key
  void pressEscKey() {
    String timeoutComment = "Controller took too long to respond (probably stuck in an infinite loop)";
    assertTimeoutPreemptively(Duration.ofMillis(1000), ()-> controller.reset(), timeoutComment);
  }

  // (My own) utility function that simulates the player pressing the '+' or '-' key
  void pressPlusOrMinusKey(String plusOrMinus) {
    if (plusOrMinus.equals("+")) {
      controller.increaseWinThreshold();
    }
    else if (plusOrMinus.equals("-")) {
      controller.decreaseWinThreshold();
    }
  }
  
  // Utility functions to simulate left and right mouseclick (to test dynamic board resizing)
  void leftOrRightClick(String leftOrRightClick, String clickRowOrCol) {
    String timeoutComment = "Controller took too long to respond (probably stuck in an infinite loop)";
    if (leftOrRightClick.equals("left")) {
      if (clickRowOrCol.equals("row")) {
        assertTimeoutPreemptively(Duration.ofMillis(1000), ()-> controller.addRow(), timeoutComment);
      }
      else if (clickRowOrCol.equals("column")) {
        assertTimeoutPreemptively(Duration.ofMillis(1000), ()-> controller.addColumn(), timeoutComment);
      }
    }
    else if (leftOrRightClick.equals("right")) {
      if (clickRowOrCol.equals("row")) {
        assertTimeoutPreemptively(Duration.ofMillis(1000), ()-> controller.removeRow(), timeoutComment);
      }
      else if (clickRowOrCol.equals("column")) {
        assertTimeoutPreemptively(Duration.ofMillis(1000), ()-> controller.removeColumn(), timeoutComment);
      }
    }
  }

  // Test simple move taking and cell claiming functionality
  @Test
  void testBasicMoveTaking() throws OXOMoveException {
    // Find out which player is going to make the first move
    OXOPlayer firstMovingPlayer = model.getPlayerByNumber(model.getCurrentPlayerNumber());
    // Make a move
    sendCommandToController("a1");
    // Check that A1 (cell [0,0] on the board) is now "owned" by the first player
    String failedTestComment = "Cell a1 wasn't claimed by the first player";
    assertEquals(firstMovingPlayer, controller.gameModel.getCellOwner(0, 0), failedTestComment);
  }

  // Test out basic win detection
  @Test
  void testBasicWin() throws OXOMoveException {
    // Find out which player is going to make the first move (they should be the eventual winner)
    OXOPlayer firstMovingPlayer = model.getPlayerByNumber(model.getCurrentPlayerNumber());
    // Make a bunch of moves for the two players
    sendCommandToController("a1"); // First player
    sendCommandToController("b1"); // Second player
    sendCommandToController("a2"); // First player
    sendCommandToController("b2"); // Second player
    sendCommandToController("a3"); // First player

    // a1, a2, a3 should be a win for the first player (since players alternate between moves)
    // Let's check to see whether the first moving player is indeed the winner
    String failedTestComment = "Winner was expected to be " + firstMovingPlayer.getPlayingLetter() + " but wasn't";
    assertEquals(firstMovingPlayer, model.getWinner(), failedTestComment);
  }
  
  
  // Test vertical win
  @Test void testVerticalWin() throws OXOMoveException {
    // Find out which player is going to make the first move (they should be the eventual winner)
    OXOPlayer firstMovingPlayer = model.getPlayerByNumber(model.getCurrentPlayerNumber());
    // Moves
    sendCommandToController("a1"); // First player
    sendCommandToController("a2"); // Second player
    sendCommandToController("b1"); // First player
    sendCommandToController("b2"); // Second player
    sendCommandToController("c1"); // First player
    
    // Vertical win in column 0 for first player
    String failedTestComment = "Winner was expected to be " + firstMovingPlayer.getPlayingLetter() + " but wasn't";
    assertEquals(firstMovingPlayer, model.getWinner(), failedTestComment);
  }

  // Test leading diagonal win
  @Test void testLeadingDiagonalWin() throws OXOMoveException {
    // Find out which player is going to make the first move (they should be the eventual winner)
    OXOPlayer firstMovingPlayer = model.getPlayerByNumber(model.getCurrentPlayerNumber());
    // Moves
    sendCommandToController("a1"); // First player
    sendCommandToController("a2"); // Second player
    sendCommandToController("b2"); // First player
    sendCommandToController("a3"); // Second player
    sendCommandToController("c3"); // First player

    // Vertical win in column 0 for first player
    String failedTestComment = "Winner was expected to be " + firstMovingPlayer.getPlayingLetter() + " but wasn't";
    assertEquals(firstMovingPlayer, model.getWinner(), failedTestComment);
  }

  // Test secondary diagonal win
  @Test void testSecondaryDiagonalWin() throws OXOMoveException {
    // Find out which player is going to make the first move (they should be the eventual winner)
    OXOPlayer firstMovingPlayer = model.getPlayerByNumber(model.getCurrentPlayerNumber());
    // Moves
    sendCommandToController("a3"); // First player
    sendCommandToController("a1"); // Second player
    sendCommandToController("c1"); // First player
    sendCommandToController("b3"); // Second player
    sendCommandToController("b2"); // First player

    // Vertical win in column 0 for first player
    String failedTestComment = "Winner was expected to be " + firstMovingPlayer.getPlayingLetter() + " but wasn't";
    assertEquals(firstMovingPlayer, model.getWinner(), failedTestComment);
  }

  // Test wins with asymmetric board (5x4)
  @Test void testLeadingDiagonalWin5by4() throws OXOMoveException {
    // Alter size of board and winThreshold
    model.addRow(); // now 4 rows
    model.addRow(); // now 5 rows
    model.addColumn(); // now 4 cols
    model.setWinThreshold(4);  // win Threshold is 4

    OXOPlayer firstMovingPlayer = model.getPlayerByNumber(model.getCurrentPlayerNumber());
    // Moves
    sendCommandToController("a1"); // First player
    sendCommandToController("a2"); // Second player
    sendCommandToController("b2"); // First player
    sendCommandToController("a3"); // Second player
    sendCommandToController("c3"); // First player
    sendCommandToController("a4"); // Second player
    sendCommandToController("d4"); // First player

    // Vertical win in column 0 for first player
    String failedTestComment = "Winner was expected to be " + firstMovingPlayer.getPlayingLetter() + " but wasn't";
    assertEquals(firstMovingPlayer, model.getWinner(), failedTestComment);
  }

  @Test void testSecondaryDiagonalWin5by4() throws OXOMoveException {
    // Alter size of board and winThreshold
    model.addRow(); // now 4 rows
    model.addRow(); // now 5 rows
    model.addColumn(); // now 4 cols
    model.setWinThreshold(4);  // win Threshold is 4

    OXOPlayer firstMovingPlayer = model.getPlayerByNumber(model.getCurrentPlayerNumber());
    // Moves
    sendCommandToController("b4"); // First player
    sendCommandToController("a1"); // Second player
    sendCommandToController("c3"); // First player
    sendCommandToController("a2"); // Second player
    sendCommandToController("d2"); // First player
    sendCommandToController("a3"); // Second player
    sendCommandToController("e1"); // First player

    // Vertical win in column 0 for first player
    String failedTestComment = "Winner was expected to be " + firstMovingPlayer.getPlayingLetter() + " but wasn't";
    assertEquals(firstMovingPlayer, model.getWinner(), failedTestComment);
  }

  @Test void testVerticalWin5by4() throws OXOMoveException {
    // Alter size of board and winThreshold
    model.addRow(); // now 4 rows
    model.addRow(); // now 5 rows
    model.addColumn(); // now 4 cols
    model.setWinThreshold(4);  // win Threshold is 4

    OXOPlayer firstMovingPlayer = model.getPlayerByNumber(model.getCurrentPlayerNumber());
    // Moves
    sendCommandToController("b1"); // First player
    sendCommandToController("a1"); // Second player
    sendCommandToController("c1"); // First player
    sendCommandToController("b2"); // Second player
    sendCommandToController("d1"); // First player
    sendCommandToController("a3"); // Second player
    sendCommandToController("e1"); // First player

    // Vertical win in column 0 for first player
    String failedTestComment = "Winner was expected to be " + firstMovingPlayer.getPlayingLetter() + " but wasn't";
    assertEquals(firstMovingPlayer, model.getWinner(), failedTestComment);
  }

  @Test void testHorizontalWin5by4() throws OXOMoveException {
    // Alter size of board and winThreshold
    model.addRow(); // now 4 rows
    model.addRow(); // now 5 rows
    model.addColumn(); // now 4 cols
    model.setWinThreshold(4);  // win Threshold is 4

    OXOPlayer firstMovingPlayer = model.getPlayerByNumber(model.getCurrentPlayerNumber());
    // Moves
    sendCommandToController("b1"); // First player
    sendCommandToController("a1"); // Second player
    sendCommandToController("b2"); // First player
    sendCommandToController("a2"); // Second player
    sendCommandToController("b3"); // First player
    sendCommandToController("a3"); // Second player
    sendCommandToController("b4"); // First player

    // Vertical win in column 0 for first player
    String failedTestComment = "Winner was expected to be " + firstMovingPlayer.getPlayingLetter() + " but wasn't";
    assertEquals(firstMovingPlayer, model.getWinner(), failedTestComment);
  }

  // Test draw
  @Test void testDraw() throws OXOMoveException {
    // Moves that result in a draw (all board positions occupied; no winner
    sendCommandToController("b2"); // First player
    sendCommandToController("a1"); // Second player
    sendCommandToController("a3"); // First player
    sendCommandToController("c1"); // Second player
    sendCommandToController("b1"); // First player
    sendCommandToController("b3"); // Second player
    sendCommandToController("c2"); // First player
    sendCommandToController("a2"); // Second player
    sendCommandToController("c3"); // First player

    // Draw
    String failedTestComment = "Game was expected to end in a draw, but didn't";
    assertTrue(model.isGameDrawn(), failedTestComment);
  }


  // Test that Esc key resets the board state
  @Test void testResetOnEsc() throws OXOMoveException {
    // Start a game with a few moves. Several moves in, becomes clear that
    // the game will end in a draw. Player decides to reset game by pressing
    // Esc key.
    sendCommandToController("b2"); // First player
    sendCommandToController("a1"); // Second player
    sendCommandToController("a3"); // First player
    sendCommandToController("c1"); // Second player
    sendCommandToController("b1"); // First player
    sendCommandToController("b3"); // Second player

    pressEscKey(); // Player presses Esc key

    // This should result in board resetting: i.e. all cells cleared, Player 0 set as currentPlayer.
    String failedTestComment = "Game was expected to reset, but didn't";
    for (int i = 0; i < model.getNumberOfRows(); i++) {
      for (int j = 0; j < model.getNumberOfColumns(); j++) {
        assertNull(model.getCellOwner(i, j), failedTestComment);
      }
    }
    assertEquals(0, model.getCurrentPlayerNumber(), failedTestComment);
  }


  // Test that Esc key resets the board state after one player has won.
  @Test void testResetAfterWin() throws OXOMoveException {
    // Start a game with a few moves. Several moves in, becomes clear that
    // the game will end in a draw. Player decides to reset game by pressing
    // Esc key.
    OXOPlayer firstMovingPlayer = model.getPlayerByNumber(model.getCurrentPlayerNumber());
    // Moves
    sendCommandToController("a1"); // First player
    sendCommandToController("a2"); // Second player
    sendCommandToController("b1"); // First player
    sendCommandToController("b2"); // Second player
    sendCommandToController("c1"); // First player

    // First player has now won
    assertEquals(firstMovingPlayer, model.getWinner(), "Expected win did not occur");

    // Player presses Esc key to reset game
    pressEscKey();

    // This should result in board resetting: i.e. all cells cleared, Player 0 set as currentPlayer, no winner.
    String failedTestComment = "Game was expected to reset, but didn't";
    for (int i = 0; i < model.getNumberOfRows(); i++) {
      for (int j = 0; j < model.getNumberOfColumns(); j++) {
        assertNull(model.getCellOwner(i, j), failedTestComment);
      }
    }
    assertEquals(0, model.getCurrentPlayerNumber(), failedTestComment);

    String failedTestCommentWinner = "Expected no winner after game reset, but there was a winner.";
    assertNull(model.getWinner(), failedTestCommentWinner);
  }


  // Test if clicking rows and columns with mouse adds/removes a row/column on the game model
  @Test
  void testLeftClickRow() throws OXOMoveException {
    int numberOfRowsStart = model.getNumberOfRows();
    // Player left-clicks a row
    leftOrRightClick("left", "row");

    // This should add a row to game model
    String failedTestComment = "Expected " + (numberOfRowsStart+1) + " rows but actually saw " + (model.getNumberOfRows());
    assertEquals(numberOfRowsStart + 1, model.getNumberOfRows(), failedTestComment);
  }

  @Test
  void testLeftClickColumn() throws OXOMoveException {
    int numberOfColsStart = model.getNumberOfColumns();
    // Player left-clicks a column
    leftOrRightClick("left", "column");

    // This should add a column to game model
    String failedTestComment = "Expected " + (numberOfColsStart+1) + " columns but actually saw " + (model.getNumberOfColumns());
    assertEquals(numberOfColsStart + 1, model.getNumberOfColumns(), failedTestComment);
  }

  @Test
  void testRightClickRow() throws OXOMoveException {
    int numberOfRowsStart = model.getNumberOfRows();
    // Player right-clicks a row
    leftOrRightClick("right", "row");

    // This should remove a row from game model
    String failedTestComment = "Expected " + (numberOfRowsStart-1) + " rows but actually saw " + (model.getNumberOfRows());
    assertEquals(numberOfRowsStart +-1, model.getNumberOfRows(), failedTestComment);
  }

  @Test
  void testRightClickColumn() throws OXOMoveException {
    int numberOfColsStart = model.getNumberOfColumns();
    // Player right-clicks a column
    leftOrRightClick("right", "column");

    // This should remove a column from game model
    String failedTestComment = "Expected " + (numberOfColsStart-1) + " columns but actually saw " + (model.getNumberOfColumns());
    assertEquals(numberOfColsStart - 1, model.getNumberOfColumns(), failedTestComment);
  }


  // Example of how to test for the throwing of exceptions
  @Test
  void testInvalidIdentifierException() throws OXOMoveException {
    // Check that the controller throws a suitable exception when it gets an invalid command
    String failedTestComment = "Controller failed to throw an InvalidIdentifierLengthException for command `abc123`";
    // The next line is a bit ugly, but it is the easiest way to test exceptions (soz)
    assertThrows(InvalidIdentifierLengthException.class, ()-> sendCommandToController("abc123"), failedTestComment);
  }

  // Test increasing and decreasing win Threshold using the '+' and '-' keys
  @Test
  void testIncreasingWinThreshold() throws OXOMoveException {
    // Test that the winThreshold cannot be increased above the maximum (smallest board dimension)
    int startingWinThreshold = model.getWinThreshold();
    assertEquals(startingWinThreshold, model.getNumberOfRows());
    assertEquals(startingWinThreshold, model.getNumberOfColumns());
    String failedTestComment = "Controller increased winThreshold above the maximum.";
    pressPlusOrMinusKey("+");
    assertEquals(startingWinThreshold, model.getWinThreshold(), failedTestComment);

    // Test that the win threshold CAN be increased at the beginning of the game if it is < smallest dimension.
    failedTestComment = "Controller failed to increase winThreshold at start of game.";
    leftOrRightClick("left", "row");
    leftOrRightClick("left", "column"); // increase dimensions of board by 1
    pressPlusOrMinusKey("+"); // increase winThreshold to 4
    assertEquals(startingWinThreshold+1, model.getWinThreshold(), failedTestComment);

    // Reset winThreshold to starting value
    pressPlusOrMinusKey("-"); // decrease winThreshold to 3
    assertEquals(startingWinThreshold, model.getWinThreshold());

    // Test that the winThreshold can be increased during the game
    failedTestComment = "Controller failed to increase winThreshold during the game.";
    sendCommandToController("a1"); // game has begun.
    pressPlusOrMinusKey("+"); // increase winThreshold to 4
    assertEquals(startingWinThreshold+1, model.getWinThreshold(), failedTestComment);

    // Test that the winThreshold cannot be increased AFTER the game has finished
    failedTestComment = "Controller increased winThreshold after the game has been won (forbidden).";
    leftOrRightClick("left", "row");
    leftOrRightClick("left", "column"); // increase dimensions of board by 1
    sendCommandToController("b1"); // player O
    sendCommandToController("a2"); // player X
    sendCommandToController("b2"); // player O
    sendCommandToController("a3"); // player X
    sendCommandToController("b3"); // player O
    sendCommandToController("a4"); // player X has won. Game is finished.

    pressPlusOrMinusKey("+");
    assertEquals(startingWinThreshold+1, model.getWinThreshold(), failedTestComment); // Game should NOT decrease winThreshold
  }

  @Test
  void testDecreasingWinThreshold() throws OXOMoveException {
    int startingWinThreshold = model.getWinThreshold();

    assertEquals(3, startingWinThreshold, "Starting winThreshold is not 3 as expected.");

    // Test that the winThreshold cannot be decreased below the minimum of 3
    String failedTestComment = "Controller decreased winThreshold below the minimum of 3.";
    pressPlusOrMinusKey("-");
    assertEquals(startingWinThreshold, model.getWinThreshold(), failedTestComment);

    // Test that the win threshold CAN be decreased at the beginning of the game if it is > 3.
    failedTestComment = "Controller failed to decrease winThreshold from 4 to 3 at start of game";
    leftOrRightClick("left", "row");
    leftOrRightClick("left", "column"); // increase dimensions of board by 1
    pressPlusOrMinusKey("+"); // increase winThreshold to 4
    assertEquals(startingWinThreshold+1, model.getWinThreshold());
    pressPlusOrMinusKey("-"); // decrease winThreshold to 3
    assertEquals(startingWinThreshold, model.getWinThreshold(), failedTestComment);

    // Test that the winThreshold cannot be decreased during the game
    failedTestComment = "Controller decreased winThreshold during the game (forbidden).";
    pressPlusOrMinusKey("+"); // increase winThreshold to 4
    assertEquals(startingWinThreshold+1, model.getWinThreshold());
    sendCommandToController("a1"); // game has begun.
    pressPlusOrMinusKey("-");
    assertEquals(startingWinThreshold+1, model.getWinThreshold(), failedTestComment); // Game should NOT decrease winThreshold

    // Test that the winThreshold cannot be decreased AFTER the game has finished
    failedTestComment = "Controller decreased winThreshold after the game has been won (forbidden).";
    sendCommandToController("b1"); // player O
    sendCommandToController("a2"); // player X
    sendCommandToController("b2"); // player O
    sendCommandToController("a3"); // player X
    sendCommandToController("b3"); // player O
    sendCommandToController("a4"); // player X has won. Game is finished.

    pressPlusOrMinusKey("-");
    assertEquals(startingWinThreshold+1, model.getWinThreshold(), failedTestComment); // Game should NOT decrease winThreshold
  }

  @Test
  void multiplayer3Players() throws OXOMoveException {
    model.addPlayer(new OXOPlayer('Y'));

    OXOPlayer firstMovingPlayer = model.getPlayerByNumber(model.getCurrentPlayerNumber());
    String failedTestComment = "Win detection failed on 3-player multiplayer test. Expected player " + firstMovingPlayer + " to win but didn't.";

    // Moves. winThreshold still set to 3
    sendCommandToController("a1"); // player X
    sendCommandToController("a2"); // player O
    sendCommandToController("a3"); // player Y
    sendCommandToController("b1"); // player X
    sendCommandToController("b2"); // player O
    sendCommandToController("b3"); // player Y
    sendCommandToController("c1"); // player X has won. Game is finished.

    assertEquals(firstMovingPlayer, model.getWinner(), failedTestComment);
  }

  @Test
  void multiplayer5Players() throws OXOMoveException {
    model.addPlayer(new OXOPlayer('Y'));
    model.addPlayer(new OXOPlayer('Z'));
    model.addPlayer(new OXOPlayer('W'));

    OXOPlayer firstMovingPlayer = model.getPlayerByNumber(model.getCurrentPlayerNumber());
    String failedTestComment = "Win detection failed on 5-player multiplayer test. Expected player " + firstMovingPlayer + " to win but didn't.";

    // Increase board to 5x5
    model.addRow();
    model.addRow();
    model.addColumn();
    model.addColumn();

    // Set win threshold to 2
    model.setWinThreshold(2);

    // Moves. winThreshold still set to 3
    sendCommandToController("a1"); // player X
    sendCommandToController("a2"); // player O
    sendCommandToController("c1"); // player Y
    sendCommandToController("d1"); // player Z
    sendCommandToController("e1"); // player W
    sendCommandToController("b2"); // player X wins on leading diagonal. Game is finished.

    assertEquals(firstMovingPlayer, model.getWinner(), failedTestComment);
  }
}


/* Tests:
- Commands sent to controller updates Game Model state
- Win detection works for horizontal, vertical and (leading and secondary) diagonal wins
- Game correctly detects draws and halts
- Esc key resets board state (mid-game and after win).
- Left-clicking on row/column adds another row/column to model. Right-clicking removes a row/column
- Increasing/decreasing the win threshold by pressing '-' and '+' buttons works.
- Win detection works regardless of winThreshold
- number of players can be altered and everything still works
 */
