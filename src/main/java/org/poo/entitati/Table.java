package org.poo.entitati;

import java.util.ArrayList;

import lombok.Getter;
import lombok.Setter;
import org.poo.cards.Card;
import org.poo.cards.Hero;
import org.poo.fileio.Coordinates;


public class Table {
    @Setter
    @Getter
    private final ArrayList<ArrayList<Card>> table;
    private final int row = 4;
    private static final int BACK_ROW_PLAYER_2 = 0;
    private static final int FRONT_ROW_PLAYER_2 = 1;
    private static final int FRONT_ROW_PLAYER_1 = 2;
    private static final int BACK_ROW_PLAYER_1 = 3;
    private static final int MAX_HAND_SIZE = 5;
    private static final int MAX_ROW_SIZE = 4;

    public Table() {
        table = new ArrayList<>();
        for (int i = 0; i < row; i++) {
            table.add(new ArrayList<>());
        }

    }

    public Table(final ArrayList<ArrayList<Card>> table) {
        this.table = table;
    }

    /**
     * Places a card on the table for the given player.
     *
     * @param player    The player placing the card.
     * @param cardIdx   The index of the card in the player's hand.
     * @param playerIdx The index of the player's row on the table.
     * @return A message indicating the success or failure of the operation.
     */
    public String placeCard(final Player player, final int cardIdx, final int playerIdx) {
        int pos;
        ArrayList<Card> hand = player.getHand();
        if (hand.isEmpty()) {
            return "nu mai exista carti in mana jucatorului";
        }
        Card card = hand.get(cardIdx);
        if (playerIdx == 1) {
            if (card.isPlacedFront()) {
                pos = FRONT_ROW_PLAYER_1;
            } else {
                pos = BACK_ROW_PLAYER_1;
            }
        } else {
            if (card.isPlacedFront()) {
                pos = 1;
            } else {
                pos = BACK_ROW_PLAYER_2;
            }
        }
        if (card.getMana() > player.getMana()) {
            return "Not enough mana to place card on table.";
        }
        if (table.get(pos).size() == MAX_HAND_SIZE) {
            return "Cannot place card on table since row is full.";
        }

        table.get(pos).add(card);
        player.decreaseMana(hand.get(cardIdx).getMana());
        //trebuie stearsa cartea din hand
        hand.remove(cardIdx);
        hand.trimToSize();
        return "se poate plasa";
    }

    /**
     * Executes an attack from the card at {@code attackCoordinates}
     * on the card at {@code attackedCoordinates}.
     * Validates if the attacking card has already attacked, if it's frozen,
     * or if the attacked card is of the correct type.
     * Applies damage to the attacked card, removing it if health reaches zero.
     * Marks the attacking card as used.
     *
     * @param attackCoordinates   The coordinates of the attacking card.
     * @param attackedCoordinates The coordinates of the attacked card.
     * @return A message indicating the attack result.
     */
    public String cardUsesAttack(final Coordinates attackCoordinates,
                                 final Coordinates attackedCoordinates) {
        // mai trebuie lucrat la partea de atacarea a rundei curente,
        // daca cartea care ataca a atacat sau nu tura curenta
        int rowAttack = attackCoordinates.getX();
        int colAttack = attackCoordinates.getY();
        int rowAttacked = attackedCoordinates.getX();
        int colAttacked = attackedCoordinates.getY();
        Card attack = table.get(rowAttack).get(colAttack);
        Card attacked = table.get(rowAttacked).get(colAttacked);
        if (attack.isUsedCard()) {
            return "Attacker card has already attacked this turn.";
        }
        if (rowAttack <= FRONT_ROW_PLAYER_2 && rowAttacked <= FRONT_ROW_PLAYER_2
                || rowAttack >= FRONT_ROW_PLAYER_1 && rowAttacked >= FRONT_ROW_PLAYER_1) {
            return "Attacked card does not belong to the enemy.";
        } else if (attack.isFrozen()) {
            return "Attacker card is frozen";
        } else if (checkTankPlacement(rowAttacked, attacked)) {
            return "Attacked card is not of type 'Tank'.";
        }
        attacked.takeDamage(attack.getAttackDamage());
        if (attacked.getHealth() <= 0) {
            table.get(rowAttacked).remove(colAttacked);
            table.get(rowAttacked).trimToSize();
        }
        attack.setUsedCard();
        return "takeDamage";
    }

    /**
     * Executes an attack from the card at {@code attackCoordinates} on
     * the card at {@code attackedCoordinates}.
     * Checks for conditions like if the attacking card has already attacked,
     * if the attack is valid, and if the card is frozen.
     * If the attack is successful, it applies damage to the attacked card
     * and removes it if its health reaches zero.
     *
     * @param attackCoordinates   The coordinates of the attacking card.
     * @param attackedCoordinates The coordinates of the attacked card.
     * @return A message indicating the result of the attack:
     * - "Attacker card has already attacked this turn."
     * - "Attacked card does not belong to the enemy."
     * - "Attacker card is frozen."
     * - "Attacked card is not of type 'Tank'."
     * - "takeDamage" if the attack was successful.
     */
    public String cardUsesAbility(final Coordinates attackCoordinates,
                                  final Coordinates attackedCoordinates) {
        int rowAttack = attackCoordinates.getX();
        int colAttack = attackCoordinates.getY();
        int rowAttacked = attackedCoordinates.getX();
        int colAttacked = attackedCoordinates.getY();
        Card attack = table.get(rowAttack).get(colAttack);
        Card attacked = table.get(rowAttacked).get(colAttacked);
        if (attack.isUsedCard()) {
            return "Attacker card has already attacked this turn.";
        } else if (attack.isFrozen()) {
            return "Attacker card is frozen.";
        } else if (attack.isDisciple()) {
            if (!checkBelongToCurrentPlayer(rowAttack, rowAttacked)) {
                return "Attacked card does not belong to the current player.";
            } else {
                //use ability
                attacked.increaseHealth(2);
                attack.setUsedCard();
                return "useAbility";
            }

        } else if (attack.isMiraj()) {
            if (attack.attackedIsEnemyCard(rowAttack, rowAttacked)) {
                return "Attacked card does not belong to the enemy.";
            } else if (checkTankPlacement(rowAttacked, attacked)) {
                return ("Attacked card is not of type 'Tank'.");
            } else {
                //use ability
                int tmp;
                tmp = attacked.getHealth();
                attacked.setHealth(attack.getHealth());
                attack.setHealth(tmp);
                attack.setUsedCard();
                return "useAbility";
            }
        } else if (attack.isTheCursedOne()) {
            if (attack.attackedIsEnemyCard(rowAttack, rowAttacked)) {
                return "Attacked card does not belong to the enemy.";
            } else if (checkTankPlacement(rowAttacked, attacked)) {
                return ("Attacked card is not of type 'Tank'.");
            } else {
                //face schimb intre atacul si viata unui minion inamic
                int tmp;
                tmp = attacked.getHealth();
                attacked.setHealth(attacked.getAttackDamage());
                attacked.setAttackDamage(tmp);
                if (attacked.getHealth() <= 0) {
                    table.get(rowAttacked).remove(colAttacked);
                    table.get(rowAttacked).trimToSize();
                }
                attack.setUsedCard();
                return "useAbility";
            }
        } else if (attack.isTheRipper()) {
            if (attack.attackedIsEnemyCard(rowAttack, rowAttacked)) {
                return "Attacked card does not belong to the enemy";
            } else if (checkTankPlacement(rowAttacked, attacked)) {
                return ("Attacked card is not of type 'Tank'.");
            } else {
                //use ability
                attacked.decreaseAttack(2);
                if (attacked.getAttackDamage() <= 0) {
                    attacked.setAttackDamage(0);
                }
                attack.setUsedCard();
                return "useAbility";
            }

        }
        //mai am de implementat la useCardAbility
        return "Nu s-a folosit nici o abilitate";
    }

    /**
     * Checks if both the attacking and attacked cards belong to the
     * same player.
     * Cards in rows 0 and 1 belong to player 1, and cards in rows 2
     * and 3 belong to player 2.
     *
     * @param rowAttack   The row of the attacking card.
     * @param rowAttacked The row of the attacked card.
     * @return {@code true} if both cards belong to the same player,
     * {@code false} otherwise.
     */
    public boolean checkBelongToCurrentPlayer(final int rowAttack, final int rowAttacked) {
        return rowAttack <= FRONT_ROW_PLAYER_2 && rowAttacked <= FRONT_ROW_PLAYER_2
                || rowAttack >= FRONT_ROW_PLAYER_1 && rowAttacked >= FRONT_ROW_PLAYER_1;
    }

    /**
     * Checks if the attacked card is of type 'Tank' based on its
     * row placement.
     * Cards in rows 0 and 1 are considered to belong to Player 1,
     * and cards in rows 2 and 3 belong to Player 2.
     *
     * @param rowAttacked The row of the attacked card.
     * @param attacked    The attacked card.
     * @return {@code true} if the attacked card is not a 'Tank'
     * in a row that contains a 'Tank', {@code false} otherwise.
     */
    public boolean checkTankPlacement(final int rowAttacked, final Card attacked) {
        if (rowAttacked == FRONT_ROW_PLAYER_2 || rowAttacked == BACK_ROW_PLAYER_2) {
            if (!table.get(FRONT_ROW_PLAYER_2).isEmpty()) {
                for (int i = 0; i < table.get(FRONT_ROW_PLAYER_2).size(); i++) {
                    if (table.get(FRONT_ROW_PLAYER_2).get(i).isTank()) {
                        if (!attacked.isTank()) {
                            return true;
                        }
                    }
                }
            }
        } else if (rowAttacked == 2 || rowAttacked == BACK_ROW_PLAYER_1) {
            if (!table.get(FRONT_ROW_PLAYER_1).isEmpty()) {
                for (int i = 0; i < table.get(FRONT_ROW_PLAYER_1).size(); i++) {
                    if (table.get(FRONT_ROW_PLAYER_1).get(i).isTank()) {
                        if (!attacked.isTank()) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * @param attackerCoord
     * @param game
     * @return
     */
    public String cardAttacksHero(final Coordinates attackerCoord, final Game game) {
        //trebuie sa ma folosesc de parametrul game pentru a identifica care e playerul curent
        //fac rost de hero
        int attackRow = attackerCoord.getX();
        int attackCol = attackerCoord.getY();
        int currentPlayer = game.calculateCurrentPlayerTurn();
        Hero enemyHero = game.returnEnemyHero(currentPlayer);
        Card attacker = table.get(attackRow).get(attackCol);
        if (attacker.isFrozen()) {
            return ("Attacker card is frozen.");
        }
        if (attacker.isUsedCard()) {
            return "Attacker card has already attacked this turn.";
        }
        //verificam daca exista o carte tank pe randurile adversarului:
        if (currentPlayer == 1) {
            for (Card card : table.get(FRONT_ROW_PLAYER_2)) {
                if (card.isTank()) {
                    if (!attacker.isTank()) {
                        return ("Attacked card is not of type 'Tank'.");
                    }
                }
            }
        } else {
            for (Card card : table.get(FRONT_ROW_PLAYER_1)) {
                if (card.isTank()) {
                    if (!attacker.isTank()) {
                        return ("Attacked card is not of type 'Tank'.");
                    }
                }
            }
        }
        //aici trebuie implementat atacul catre Hero
        enemyHero.takeDamage(attacker.getAttackDamage());
        if (enemyHero.getHealth() <= 0) {
            if (currentPlayer == 1) {
                return "Player one killed the enemy hero.";
            } else {
                return "Player two killed the enemy hero.";
            }
        }
        attacker.setUsedCard();
        return "stillAlive";
    }

    /**
     * @param attackRow
     * @param game
     * @return
     */
    public String useHeroAblility(final int attackRow, final Game game) {
        int currentPlayer = game.calculateCurrentPlayerTurn();
        Hero playerHero = game.returnPlayerHero(currentPlayer);
        Player player = currentPlayer == 1 ? game.getPlayerOne() : game.getPlayerTwo();
        String heroName = playerHero.getName();
        if (player.getMana() < playerHero.getMana()) {
            return "Not enough mana to use hero's ability.";
        } else if (playerHero.isUsedCard()) {
            return "Hero has already attacked this turn.";
        } else if (heroName.equals("Lord Royce") || heroName.equals("Empress Thorina")) {
            //verificam daca randul atacat este al adversrului sau nu
            if (currentPlayer == 1) {
                if (attackRow == FRONT_ROW_PLAYER_1 || attackRow == BACK_ROW_PLAYER_1) {
                    //atacam un card al playerului curent
                    return "Selected row does not belong to the enemy.";
                }
            } else {
                if (attackRow == BACK_ROW_PLAYER_2 || attackRow == FRONT_ROW_PLAYER_2) {
                    //atacam un card al playerului curent
                    return "Selected row does not belong to the enemy.";
                }
            }
        } else if (heroName.equals("General Kocioraw") || heroName.equals("King Mudface")) {
            //verificam daca randul atacat este al adversrului sau nu
            if (currentPlayer == 1) {
                if (attackRow == BACK_ROW_PLAYER_2 || attackRow == 1) {
                    //atacam un card al playerului curent
                    return "Selected row does not belong to the current player.";
                }
            } else {
                if (attackRow == FRONT_ROW_PLAYER_1 || attackRow == BACK_ROW_PLAYER_1) {
                    //atacam un card al playerului curent
                    return "Selected row does not belong to the current player.";
                }
            }
        }
        //se aplica abilitatile
        switch (heroName) {
            case "Lord Royce":
                for (Card card : table.get(attackRow)) {
                    card.setFrozen();
                }
                player.decreaseMana(playerHero.getMana());
                playerHero.setUsedCard();
                break;
            case "Empress Thorina":
                //distruge cartea cu cea mai mare viata de pe rand
                int i = 0;
                int maxCard = 0;
                int maxHealth = -1;
                for (Card card : table.get(attackRow)) {
                    if (maxHealth < card.getHealth()) {
                        maxHealth = card.getHealth();
                        maxCard = i;
                    }
                    i++;
                }
                table.get(attackRow).remove(maxCard);
                table.get(attackRow).trimToSize();
                player.decreaseMana(playerHero.getMana());
                playerHero.setUsedCard();
                break;
            case "General Kocioraw":
                //adauga 1 la attackDamage la toate cartile de pe rand
                for (Card card : table.get(attackRow)) {
                    card.increaseAttackDamage(1);
                }
                player.decreaseMana(playerHero.getMana());
                playerHero.setUsedCard();
                break;
            case "King Mudface":
                //adauga 1 viata la toate cartile de pe rand
                for (Card card : table.get(attackRow)) {
                    card.increaseHealth(1);
                }
                player.decreaseMana(playerHero.getMana());
                playerHero.setUsedCard();
                break;
            default:
                System.out.println("not a Hero");
                break;
        }
        return "stillAlive";
    }

    /**
     *
     */
    public void unUseCards() {
        for (int i = 0; i < MAX_ROW_SIZE; i++) {
            for (Card card : table.get(i)) {
                card.unUseCard();
            }

        }
    }

    /**
     * @param currentPlayer
     */
    public void unFreezeAllCards(final int currentPlayer) {

        if (currentPlayer == 1) {
            for (int i = 2; i < MAX_ROW_SIZE; i++) {
                for (Card card : table.get(i)) {
                    card.unFreeze();
                }

            }
        } else {
            for (int i = 0; i < 2; i++) {
                for (Card card : table.get(i)) {
                    card.unFreeze();
                }

            }
        }

    }
}
