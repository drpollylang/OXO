package edu.uob;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;

public class OXOModel implements Serializable {
    @Serial private static final long serialVersionUID = 1;
    private ArrayList<ArrayList<OXOPlayer>> cells;
    private ArrayList<OXOPlayer> players;
    private int currentPlayerNumber;
    private OXOPlayer winner;
    private boolean gameDrawn;
    private int winThreshold;

    public OXOModel(int numberOfRows, int numberOfColumns, int winThresh) {
        winThreshold = winThresh;
        // Initialising the board
        cells = new ArrayList<ArrayList<OXOPlayer>>();
        for (int i = 0; i < numberOfRows; i++) {
            cells.add(i, new ArrayList<OXOPlayer>());
            for (int j = 0; j < numberOfColumns; j++) {
                cells.get(i).add(j, null);
            }
        }
        players = new ArrayList<OXOPlayer>();
        gameDrawn = false;
    }

    public enum Dimension { ROW, COLUMN, LEADING_DIAGONAL, SECONDARY_DIAGONAL }

    public int getNumberOfPlayers() {
        return players.size();
    }

    public void addPlayer(OXOPlayer player) {
        players.add(player);
    }

    public OXOPlayer getPlayerByNumber(int number) {
        return players.get(number);
    }

    public OXOPlayer getWinner() {
        return winner;
    }

    public void setWinner(OXOPlayer player) {
        winner = player;
    }

    public int getCurrentPlayerNumber() {
        return currentPlayerNumber;
    }

    public void setCurrentPlayerNumber(int playerNumber) {
        currentPlayerNumber = playerNumber;
    }

    public int getNumberOfRows() {
        return cells.size();
    }

    public int getNumberOfColumns() {
        return cells.get(0).size();
    }

    public void addRow() {
        int numberOfRows = cells.size();
        int numberOfColumns = cells.get(0).size();

        cells.add(numberOfRows, new ArrayList<OXOPlayer>());

        for (int j = 0; j < numberOfColumns; j++) {
            cells.get(numberOfRows).add(j, null);
        }
    }

    public void addColumn() {
        int numberOfRows = cells.size();
        for (int i = 0; i < numberOfRows; i++) {
            cells.get(i).add(null);
        }
    }

    public void removeRow() {
        int numberOfRows = cells.size();
        cells.remove(numberOfRows - 1);
    }

    public void removeColumn() {
        int numberOfRows = cells.size();
        int numberOfCols = cells.get(0).size();
        for (int i = 0; i < numberOfRows; i++) {
            cells.get(i).remove(numberOfCols - 1);
        }
    }

    public OXOPlayer getCellOwner(int rowNumber, int colNumber) {
        if (rowNumber >= getNumberOfRows() || colNumber >= getNumberOfColumns()) {
            return null;
        }
        return cells.get(rowNumber).get(colNumber);
    }

    public void setCellOwner(int rowNumber, int colNumber, OXOPlayer player) {
        cells.get(rowNumber).set(colNumber, player);
    }

    public void setWinThreshold(int winThresh) {
        winThreshold = winThresh;
    }

    public int getWinThreshold() {
        return winThreshold;
    }

    public void setGameDrawn(boolean isDrawn) {
        gameDrawn = isDrawn;
    }

    public boolean isGameDrawn() {
        return gameDrawn;
    }

    // Given a row or column (dimension[index]), returns whether or not there is a winner in that
    // row/column i.e. if any player owns >= winThreshold cells in that row/column
    private OXOPlayer checkDimensionIndexForWinner(Dimension dimension, int index) {
        int dimensionSize = getDimensionSize(dimension);
        OXOPlayer winner = null; // change this to the winning player if game is won

        // For each player, check the number of cells in the dimension (row or column) they occupy.
        // If it is >= the win threshold, that player has won.
        for (OXOPlayer player : this.players) {
            int cellCount = 0;
            OXOPlayer cellOwner;

            // Check the cell owner of each cell of the given dimension. If the owner of the cell is
            // the player, increase cellCount
            for (int cell = 0; cell < dimensionSize; cell++) {
                if (dimension.equals(Dimension.ROW)) cellOwner = getCellOwner(index, cell);
                else if (dimension.equals(Dimension.COLUMN)) cellOwner = getCellOwner(cell, index);
                else if (dimension.equals(Dimension.LEADING_DIAGONAL)) {
                    cellOwner = getCellOwner(index+cell, cell);
                }
                else if (dimension.equals(Dimension.SECONDARY_DIAGONAL)){
                    cellOwner = getCellOwner(index+cell, this.getNumberOfColumns()-cell-1);
                } else return null;
                if (cellOwner != null && cellOwner.equals(player)) {
                    cellCount++;
                }
            }
            if (cellCount == this.getWinThreshold()) {
                winner = player;
            }
        }
        return winner;
    }

    private OXOPlayer checkDimensionForWinner(Dimension dimension) {
        int maxIndex;
        if (dimension.equals(Dimension.ROW)) maxIndex = this.getNumberOfRows();
        else if (dimension.equals(Dimension.COLUMN)) maxIndex = this.getNumberOfColumns();
        else maxIndex = this.getNumberOfRows() - 1;
        for (int index = 0; index < maxIndex; index++) {
            winner = checkDimensionIndexForWinner(dimension, index);
            if (winner != null) return winner;
        }
        return winner;
    }

    private int getDimensionSize(Dimension dimension) {
        if (dimension.equals(Dimension.COLUMN)) return getNumberOfRows();
        else return getNumberOfColumns();
    }

    // Check each row and column in the board for a winner
    public OXOPlayer checkBoardForWinner() {
        // If one of the players owns > win Threshold of cells in the row/column, 
        // they are the winner
        OXOPlayer winner = null;

        // Check rows
        winner = checkDimensionForWinner(Dimension.ROW);
        if (winner != null) return winner;

        // Check columns
        winner = checkDimensionForWinner(Dimension.COLUMN);
        if (winner != null) return winner;

        // Check diagonals
        winner = checkDimensionForWinner(Dimension.LEADING_DIAGONAL);
        if (winner != null) return winner;
        winner = checkDimensionForWinner(Dimension.SECONDARY_DIAGONAL);
        if (winner != null) return winner;

        return winner;
    }

    public boolean allCellsOccupied() {
        for (ArrayList<OXOPlayer> row : cells) {
            for (OXOPlayer player : row) {
                if (player == null) return false;
            }
        }
        return true;
    }

    public boolean noCellsOccupied() {
        for (ArrayList<OXOPlayer> row : cells) {
            for (OXOPlayer player : row) {
                if (player != null) return false;
            }
        }
        return true;
    }

    // Empty all the cells in the OXOModel object
    public void clearBoard() {
        for (ArrayList<OXOPlayer> row : cells) {
            for (OXOPlayer player : row) {
                row.set(row.indexOf(player), null);
            }
        }
    }

    // Is the game finished?
    public boolean isGameFinished() {
        if (this.isGameDrawn() || this.getWinner() != null) {
            return true;
        }
        return false;
    }

    // Is the game at the beginning? Has it started yet? If no positions are occupied, 
    // game has not started yet.
    public boolean isGameStarted() {
        if (this.noCellsOccupied()) {
            return true;
        }
        return false;
    }

}
