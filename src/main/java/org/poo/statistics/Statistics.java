package org.poo.statistics;

import lombok.Getter;
import lombok.Setter;

/**
 * Statistics class tracks the number of games won by each player.
 */
@Setter
@Getter
public final class Statistics {
    private int playerOneWon;
    private int playerTwoWon;

    /**
     * Creates a new Statistics object with initial values set to zero.
     */
    public Statistics() {
        this.playerTwoWon = 0;
        this.playerOneWon = 0;
    }

    /**
     * Increments the win count for player one.
     */
    public void increasePlayerOneWon() {
        this.playerOneWon++;
    }

    /**
     * Increments the win count for player two.
     */
    public void increasePlayerTwoWon() {
        this.playerTwoWon++;
    }
}
