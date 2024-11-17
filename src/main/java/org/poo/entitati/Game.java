package org.poo.entitati;

import lombok.Getter;
import lombok.Setter;
import org.poo.cards.Card;
import org.poo.cards.Hero;
import org.poo.statistics.Statistics;

public class Game {
    @Setter
    @Getter
    private Player playerOne;
    @Setter
    @Getter
    private Player playerTwo;
    @Setter
    @Getter
    private int currentTurn;
    private int currentRound;
    private final int seed;
    private final int startingplayer;
    @Setter
    @Getter
    private Table table;

    public Game(final Player playerOne, final Player playerTwo, final int startingplayer,
                final int seed, final int currentTurn, final Table table) {
        this.playerOne = playerOne;
        this.playerTwo = playerTwo;
        this.seed = seed;
        this.startingplayer = startingplayer;
        this.currentTurn = currentTurn;
        this.table = table;
    }

    /**
     * Initializes the game by resetting players' hands and decks, and shuffling their cards.
     */
    public void startGame() {
        playerOne.resetHand();
        playerTwo.resetHand();
        playerOne.getCurrentdeck().setCards(playerOne.getCurrentdeck().getInitialCards());
        playerTwo.getCurrentdeck().setCards(playerTwo.getCurrentdeck().getInitialCards());
        playerOne.getCurrentdeck().shuffleDeck(seed);
        playerTwo.getCurrentdeck().shuffleDeck(seed);
        playerOne.getHero().setHealth();
        playerTwo.getHero().setHealth();
    }

    /**
     * Resets the game state at the end of the game.
     */
    public void endGame() {
        playerOne.getHero().setHealth();
        playerTwo.getHero().setHealth();
    }

    /**
     * Starts a new round, increasing mana and preparing the table for the players.
     */
    public void startRound() {
        this.currentRound++;
        playerOne.increaseMana(currentRound);
        playerTwo.increaseMana(currentRound);
        playerOne.takeCard();
        playerTwo.takeCard();
        playerOne.getHand().trimToSize();
        playerTwo.getHand().trimToSize();
        table.unUseCards();
        playerOne.getHero().unUseCard();
        playerTwo.getHero().unUseCard();
    }

    /**
     * Ends the current turn and performs related updates.
     *
     * @param game  the current game instance.
     * @param stats the game statistics.
     */
    public void endTurn(final Game game, final Statistics stats) {
        table.unFreezeAllCards(calculateCurrentPlayerTurn());
        if (currentTurn % 2 == 0) {
            game.startRound();
        }
        if (game.getPlayerOne().getHero().getHealth() <= 0) {
            stats.increasePlayerOneWon();
            game.endGame();
        }
        if (game.getPlayerTwo().getHero().getHealth() <= 0) {
            stats.increasePlayerTwoWon();
            game.endGame();
        }
        currentTurn++;
    }

    /**
     * Calculates the current player's turn based on the starting player and turn number.
     *
     * @return the current player's number (1 or 2).
     */
    public int calculateCurrentPlayerTurn() {
        if (startingplayer == 1 && currentTurn % 2 == 1) {
            return 1;
        } else if (startingplayer == 2 && currentTurn % 2 == 1) {
            return 2;
        } else if (startingplayer == 1 && currentTurn % 2 == 0) {
            return 2;
        } else {
            return 1;
        }
    }

    /**
     * Returns the enemy hero based on the current player's turn.
     *
     * @param currentPlayer the current player's number.
     * @return the enemy hero.
     */
    public Hero returnEnemyHero(final int currentPlayer) {
        if (currentPlayer == 1) {
            return playerTwo.getHero();
        } else {
            return playerOne.getHero();
        }
    }

    /**
     * Returns the player's hero based on the current player's turn.
     *
     * @param currentPlayer the current player's number.
     * @return the player's hero.
     */
    public Hero returnPlayerHero(final int currentPlayer) {
        if (currentPlayer == 1) {
            return playerOne.getHero();
        } else {
            return playerTwo.getHero();
        }
    }

    /**
     * Retrieves the card at a specified position on the table.
     *
     * @param x the row index.
     * @param y the column index.
     * @return the card at the specified position, or null if no card exists.
     */
    public Card getCardAtPosition(final int x, final int y) {
        if (table.getTable().get(x) != null) {
            if (table.getTable().get(x).size() >= y + 1) {
                return table.getTable().get(x).get(y);
            }
        }
        return null;
    }
}
