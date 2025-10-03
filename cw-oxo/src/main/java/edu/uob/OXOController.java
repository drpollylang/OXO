package edu.uob;

import java.io.Serial;
import java.io.Serializable;

import edu.uob.OXOMoveException.*;

public class OXOController implements Serializable {
    @Serial private static final long serialVersionUID = 1;
    OXOModel gameModel;

    public OXOController(OXOModel model) {
        gameModel = model;
    }

    public void handleIncomingCommand(String command) throws OXOMoveException {
        // ignore '+' and '-' as changes in winThreshold are handled separately in OXOGame
        if (command.equals("+") || command.equals("-")) return;
        // Error checking and handling. If command is invalid, throws OXOMoveException
        validateCommand(command);
        // Only react to incoming commands IF the game has not ended in a win or draw.
        // Otherwise, respond only to Esc key resetting game.
        if (!gameModel.isGameDrawn() && (gameModel.getWinner() == null)) {
            // Update board state - current player claims the inputted board position.
            updateBoardWithMove(command);
            // Set current player to the player whose turn it is next
            updateCurrentPlayer();
            // Win detection - if this turn resulted in a win/draw, update board state
            winDetection();
        }
    }

    public void updateBoardWithMove(String command) throws OXOMoveException {
        // Inputted cell position consists of the row letter and column number of the
        // cell a player wishes to claim.
        int rowIndex = command.toLowerCase().charAt(0) - 'a'; // translate character to row/col index
        int columnIndex = command.charAt(1) - '1';
        int currentPlayerNumber = gameModel.getCurrentPlayerNumber();
        OXOPlayer currentPlayer = gameModel.getPlayerByNumber(currentPlayerNumber);
        // update cell owner to player
        gameModel.setCellOwner(rowIndex, columnIndex, currentPlayer);
    }

    public void updateCurrentPlayer() {
        // Set current player to the player whose turn it is next
        int currentPlayerNumber = gameModel.getCurrentPlayerNumber();
        int numberOfPlayers = gameModel.getNumberOfPlayers();
        // If there is no next player in player list, turn cycles back to the first player
        if ((currentPlayerNumber + 1) >= numberOfPlayers) {
            gameModel.setCurrentPlayerNumber(0);
        }
        else {
            gameModel.setCurrentPlayerNumber(currentPlayerNumber + 1);
        }
    }

    public void winDetection() {
        // If there are [winThreshold] player symbols occupying the board
        // horizontally, vertically, or diagonally, that player wins.
        OXOPlayer winner = null;
        winner = gameModel.checkBoardForWinner();

        // If the game is won, update the Model attributes
        if (winner != null) {
            gameModel.setWinner(winner);
        }

        // If all positions on board are occupied, but there is no winner,
        // game is drawn
        if (gameModel.allCellsOccupied() && winner == null) {
           gameModel.setGameDrawn(true);
        }
    }

    public void addRow() {
        gameModel.addRow();
    }
    public void removeRow() {
        gameModel.removeRow();
    }
    public void addColumn() {
        gameModel.addColumn();
    }
    public void removeColumn() {
        gameModel.removeColumn();
    }

    public void increaseWinThreshold() {
        // Only possible to increase win threshold before or during a game (not after)
        if (gameModel.isGameFinished()) return;

        // The maximum win threshold is the smallest dimension of the board
        int maxWinThreshold = Math.min(gameModel.getNumberOfRows(), gameModel.getNumberOfColumns());

        int currentWinThreshold = gameModel.getWinThreshold();
        if (currentWinThreshold < maxWinThreshold) {
            gameModel.setWinThreshold(currentWinThreshold + 1);
        }
    }

    public void decreaseWinThreshold() {
        // Only possible to increase win threshold at the start of the game (not during or after)
        if (!gameModel.isGameStarted()) return;
        // The minimum win threshold is 3
        int minWinThreshold = 3;
        int currentWinThreshold = gameModel.getWinThreshold();
        if (currentWinThreshold > minWinThreshold) {
            gameModel.setWinThreshold(currentWinThreshold - 1);
        }

    }

    public void reset() {
        // Clear the board and re-initialise settings
        gameModel.clearBoard();
        gameModel.setCurrentPlayerNumber(0);
        gameModel.setWinner(null);
        gameModel.setGameDrawn(false);
    }




    // Error checking functions
    public void validateCommand(String command) throws OXOMoveException {
        // Invalid Identifier Length: throw exception if command string length is not the required 
        // 2 characters
        checkIdentifierLength(command);

        // Invalid Identifier Character: throw exception if row character is not alphabetical and/or 
        // column character is not numerical
        checkIdentifierCharacter(command);

        // Outside Range: throw exception if identifiers are valid but outside range of board size
        checkOutsideRange(command);

        // Already Taken: throw exception if specified cell exists, but has already been 
        // claimed by a player
        checkIfCellAlreadyTaken(command);
    }

    public void checkIdentifierLength(String command) throws InvalidIdentifierLengthException {
        if (command.length() != 2) {
            throw new InvalidIdentifierLengthException(command.length());
        }
    }

    public void checkIdentifierCharacter(String command) throws InvalidIdentifierCharacterException {
        char rowIdentifier = command.charAt(0);
        char columnIdentifier = command.charAt(1);

        if (!Character.isLetter(rowIdentifier)){
            throw new InvalidIdentifierCharacterException(RowOrColumn.ROW, rowIdentifier);
        }
        if (!Character.isDigit(columnIdentifier)) {
            throw new InvalidIdentifierCharacterException(RowOrColumn.COLUMN, columnIdentifier);
        }
    }

    public void checkOutsideRange(String command) throws OutsideCellRangeException {
        int numberOfRows = gameModel.getNumberOfRows();
        int numberOfColumns = gameModel.getNumberOfColumns();
        int rowIndex = command.toLowerCase().charAt(0)- 'a';
        int columnIndex = command.charAt(1) - '1';

        if (rowIndex < 0 || rowIndex > numberOfRows-1) {
            throw new OutsideCellRangeException(RowOrColumn.ROW, rowIndex);
        }
        if (columnIndex < 0 || columnIndex > numberOfColumns-1) {
            throw new OutsideCellRangeException(RowOrColumn.COLUMN, columnIndex);
        }
    }

    public void checkIfCellAlreadyTaken(String command) throws CellAlreadyTakenException {
        int rowIndex = command.toLowerCase().charAt(0) - 'a';
        int columnIndex = command.charAt(1) - '1';

        if (gameModel.getCellOwner(rowIndex, columnIndex) != null) {
            throw new CellAlreadyTakenException(rowIndex, columnIndex);
        }
    }

    public void addPlayer(char playerSymbol) {
        gameModel.addPlayer(new OXOPlayer(playerSymbol));
    }
}
