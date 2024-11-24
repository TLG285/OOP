package org.poo.action;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.cards.Card;
import org.poo.cards.Hero;
import org.poo.entitati.Deck;
import org.poo.entitati.Game;
import org.poo.entitati.Player;
import org.poo.entitati.Table;
import org.poo.fileio.ActionsInput;
import org.poo.fileio.Coordinates;
import org.poo.fileio.DecksInput;
import org.poo.fileio.GameInput;
import org.poo.fileio.StartGameInput;
import org.poo.fileio.CardInput;
import org.poo.statistics.Statistics;

import java.util.ArrayList;


public class Action {
    private final int rowMax = 4;

    /**
     *
     */
    public final void action(final ObjectMapper objectMapper, final ArrayNode output,
                             final ArrayList<GameInput> games, final DecksInput playerOneDecks,
                             final DecksInput playerTwoDecks, final ArrayList<Deck> decks1,
                             final ArrayList<Deck> decks2) {
        getPlayerDeckFromInput(playerOneDecks, decks1);
        getPlayerDeckFromInput(playerTwoDecks, decks2);
        Statistics gameStatistics = new Statistics();
        for (GameInput gameInput : games) {
            StartGameInput startgame = gameInput.getStartGame();
            ArrayList<ActionsInput> actions = gameInput.getActions();
            CardInput heroInput1 = startgame.getPlayerOneHero();
            CardInput heroInput2 = startgame.getPlayerTwoHero();
            Hero heroP1 = new Hero(heroInput1.getMana(), heroInput1.getHealth(),
                    heroInput1.getAttackDamage(), heroInput1.getDescription(),
                    heroInput1.getColors(), heroInput1.getName());
            Hero heroP2 = new Hero(heroInput2.getMana(), heroInput2.getHealth(),
                    heroInput2.getAttackDamage(), heroInput2.getDescription(),
                    heroInput2.getColors(), heroInput2.getName());
            Player player1 = new Player(decks1, heroP1, startgame.getPlayerOneDeckIdx(), 0);
            Player player2 = new Player(decks2, heroP2, startgame.getPlayerTwoDeckIdx(), 0);
            Table table = new Table();
            Game game = new Game(player1, player2, startgame.getStartingPlayer(),
                    startgame.getShuffleSeed(), 1, table);
            game.startGame();
            game.startRound();
            for (ActionsInput actionsInput : actions) {
                ObjectNode actionNode = objectMapper.createObjectNode();
                switch (actionsInput.getCommand()) {
                    case "getPlayerDeck":
                        handleGetPlayerDeck(actionsInput, actionNode, game, objectMapper, output);
                        break;
                    case "getPlayerHero":
                        handleGetPlayerHero(actionsInput, actionNode, game, objectMapper, output);
                        break;
                    case "getPlayerTurn":
                        actionNode.put("command", "getPlayerTurn");
                        actionNode.put("output", game.calculateCurrentPlayerTurn());
                        output.add(actionNode);
                        break;
                    case "endPlayerTurn":
                        game.endTurn(game, gameStatistics);
                        break;
                    case "placeCard":
                        handlePlaceCard(actionsInput, actionNode, game, output);
                        break;
                    case "getCardsInHand":
                        handleGetCardsInHand(actionsInput, actionNode, game, objectMapper, output);
                        break;
                    case "getCardsOnTable":
                        handleGetCardsOnTable(actionNode, game, objectMapper, output);
                        break;
                    case "getPlayerMana":
                        handleGetPlayerMana(actionsInput, actionNode, game, output);
                        break;
                    case "getCardAtPosition":
                        handleGetCardAtPosition(actionsInput, actionNode, game, output,
                                objectMapper);
                        break;
                    case "cardUsesAttack":
                        handleCardUsesAttack(actionsInput, actionNode, game, output, objectMapper);
                        break;
                    case "cardUsesAbility":
                        handleCardUsesAbility(actionsInput, actionNode, game, output, objectMapper);
                        break;
                    case "useAttackHero":
                        handleUseAttackHero(actionsInput, actionNode, gameStatistics, game, output,
                                objectMapper);
                        break;
                    case "getFrozenCardsOnTable":
                        handleGetFrozenCardsOnTable(actionNode, game, output, objectMapper);
                        break;
                    case "useHeroAbility":
                        handleUseHeroAbility(actionsInput, actionNode, game, output);
                        break;
                    case "getPlayerOneWins":
                        handleGetPlayerOneWins(actionNode, gameStatistics, output);
                        break;
                    case "getPlayerTwoWins":
                        handleGetPlayerTwoWins(actionNode, gameStatistics, output);
                        break;
                    case "getTotalGamesPlayed":
                        handleGetTotalGamesPlayed(actionNode, gameStatistics, output);
                        break;
                    default:
                        System.out.println("Invalid action");
                        break;
                }
            }
        }
    }

    private void handleGetTotalGamesPlayed(final ObjectNode actionNode,
                                        final Statistics gameStatistics, final ArrayNode output) {
        actionNode.put("command", "getTotalGamesPlayed");
        actionNode.put("output", gameStatistics.getPlayerOneWon()
                + gameStatistics.getPlayerTwoWon());
        output.add(actionNode);
    }

    private void handleGetPlayerTwoWins(final ObjectNode actionNode,
                                        final Statistics gameStatistics, final ArrayNode output) {
        actionNode.put("command", "getPlayerTwoWins");
        actionNode.put("output", gameStatistics.getPlayerTwoWon());
        output.add(actionNode);
    }

    private void handleGetPlayerOneWins(final ObjectNode actionNode,
                                        final Statistics gameStatistics, final ArrayNode output) {
        actionNode.put("command", "getPlayerOneWins");
        actionNode.put("output", gameStatistics.getPlayerOneWon());
        output.add(actionNode);
    }

    private void handleUseHeroAbility(final ActionsInput actionsInput, final ObjectNode actionNode,
                                      final Game game, final ArrayNode output) {
        int row = actionsInput.getAffectedRow();
        String outputString = game.getTable().useHeroAblility(row, game);
        if (!outputString.equals("stillAlive")) {
            actionNode.put("affectedRow", row);
            actionNode.put("command", "useHeroAbility");
            actionNode.put("error", outputString);
            output.add(actionNode);
        }
    }

    private void handleGetFrozenCardsOnTable(final ObjectNode actionNode, final Game game,
                                             final ArrayNode output,
                                             final ObjectMapper objectMapper) {
        actionNode.put("command", "getFrozenCardsOnTable");
        ArrayNode outputArray = objectMapper.createArrayNode();
        for (int x = 0; x < rowMax; x++) {
            ArrayList<Card> rowCards = game.getTable().getTable().get(x);
            for (Card card2 : rowCards) {
                if (card2.isFrozen()) {
                    iterateThroughFrozenCards(objectMapper, outputArray, card2);
                }
            }
        }
        actionNode.set("output", outputArray);
        output.add(actionNode);
    }

    private void handleUseAttackHero(final ActionsInput actionsInput, final ObjectNode actionNode,
                                     final Statistics gameStatistics, final Game game,
                                     final ArrayNode output, final ObjectMapper objectMapper) {
        Coordinates attacker = actionsInput.getCardAttacker();
        String outputString = game.getTable().cardAttacksHero(attacker, game);
        if (!outputString.equals("stillAlive")) {
            if (outputString.equals("Attacker card has already attacked this turn.")
                    || outputString.equals("Attacker card is frozen.")
                    || outputString.equals("Attacked card is not of type 'Tank'.")) {
                actionNode.put("command", "useAttackHero");
                ObjectNode actionNodeArray = objectMapper.createObjectNode();
                actionNodeArray.put("x", attacker.getX());
                actionNodeArray.put("y", attacker.getY());
                actionNode.put("cardAttacker", actionNodeArray);
                actionNode.put("error", outputString);
                output.add(actionNode);
            } else {
                if (outputString.equals("Player one killed the enemy hero.")) {
                    gameStatistics.increasePlayerOneWon();
                    actionNode.put("gameEnded", outputString);
                    output.add(actionNode);
                } else if (outputString.equals("Player two killed the enemy hero.")) {
                    gameStatistics.increasePlayerTwoWon();
                    actionNode.put("gameEnded", outputString);
                    output.add(actionNode);
                }
            }
        }
    }

    private void handleCardUsesAbility(final ActionsInput actionsInput, final ObjectNode actionNode,
                                       final Game game, final ArrayNode output,
                                       final ObjectMapper objectMapper) {
        Coordinates attacker = actionsInput.getCardAttacker();
        Coordinates attacked = actionsInput.getCardAttacked();
        String outputString = game.getTable().cardUsesAbility(attacker, attacked);
        if (!outputString.equals("useAbility")) {
            actionNode.put("command", "cardUsesAbility");
            outCardAttacked(objectMapper, output, actionNode,
                    attacker, attacked, outputString);
        }
    }

    private void handleCardUsesAttack(final ActionsInput actionsInput, final ObjectNode actionNode,
                                      final Game game, final ArrayNode output,
                                      final ObjectMapper objectMapper) {
        Coordinates attacker = actionsInput.getCardAttacker();
        Coordinates attacked = actionsInput.getCardAttacked();
        String outputString = game.getTable().cardUsesAttack(attacker, attacked);
        if (!outputString.equals("takeDamage")) {
            actionNode.put("command", "cardUsesAttack");
            outCardAttacked(objectMapper, output, actionNode, attacker,
                    attacked, outputString);
        }
    }

    private void handleGetCardAtPosition(final ActionsInput actionsInput,
                                         final ObjectNode actionNode, final Game game,
                                         final ArrayNode output, final ObjectMapper objectMapper) {
        int x = actionsInput.getX();
        int y = actionsInput.getY();
        Card card = game.getCardAtPosition(x, y);
        actionNode.put("command", "getCardAtPosition");
        if (card != null) {
            ObjectNode cardNode = objectMapper.createObjectNode();
            cardNode.put("mana", card.getMana());
            cardNode.put("attackDamage", card.getAttackDamage());
            cardNode.put("health", card.getHealth());
            cardNode.put("description", card.getDescription());
            // Populate colors array
            ArrayNode colorsArray = objectMapper.createArrayNode();
            for (String color : card.getColors()) {
                colorsArray.add(color);
            }
            cardNode.set("colors", colorsArray);
            cardNode.put("name", card.getName());
            actionNode.put("output", cardNode);
        } else {
            actionNode.put("output", "No card available at that position.");
        }
        actionNode.put("x", x);
        actionNode.put("y", y);
        output.add(actionNode);
    }

    private void handleGetPlayerMana(final ActionsInput actionsInput, final ObjectNode actionNode,
                                     final Game game, final ArrayNode output) {
        actionNode.put("command", "getPlayerMana");
        if (actionsInput.getPlayerIdx() == 1) {
            actionNode.put("output", game.getPlayerOne().getMana());
        } else {
            actionNode.put("output", game.getPlayerTwo().getMana());
        }
        actionNode.put("playerIdx", actionsInput.getPlayerIdx());
        output.add(actionNode);
    }

    private void handleGetCardsOnTable(final ObjectNode actionNode, final Game game,
                                       final ObjectMapper objectMapper, final ArrayNode output) {
        actionNode.put("command", "getCardsOnTable");
        ArrayNode outputArray = objectMapper.createArrayNode();
        for (int x = 0; x < rowMax; x++) {
            ArrayNode rowArray = objectMapper.createArrayNode();
            ArrayList<Card> rowCards = game.getTable().getTable().get(x);
            iterateThroughCards(objectMapper, rowCards, rowArray);
            outputArray.add(rowArray);
        }
        actionNode.set("output", outputArray);
        output.add(actionNode);
    }

    private void handleGetCardsInHand(final ActionsInput actionsInput, final ObjectNode actionNode,
                                      final Game game, final ObjectMapper objectMapper,
                                      final ArrayNode output) {
        actionNode.put("command", "getCardsInHand");
        actionNode.put("playerIdx", actionsInput.getPlayerIdx());
        ArrayList<Card> cards;
        if (actionsInput.getPlayerIdx() == 1) {
            cards = game.getPlayerOne().getHand();
        } else if (actionsInput.getPlayerIdx() == 2) {
            cards = game.getPlayerTwo().getHand();
        } else {
            actionNode.put("error", "Invalid player index.");
            output.add(actionNode);
            return;
        }
        // Check if the hand is null or empty
        ArrayNode cardsArray = objectMapper.createArrayNode();
        if (cards != null) {
            iterateThroughCards(objectMapper, cards, cardsArray);
        }
        // Attach the output to the action node
        actionNode.set("output", cardsArray);
        output.add(actionNode);
    }

    private void handlePlaceCard(final ActionsInput actionsInput, final ObjectNode actionNode,
                                 final Game game, final ArrayNode output) {
        Player player;
        String result;
        if (game.calculateCurrentPlayerTurn() == 1) {
            player = game.getPlayerOne();
            result = game.getTable().placeCard(player,
                    actionsInput.getHandIdx(), 1);
        } else {
            player = game.getPlayerTwo();
            result = game.getTable().placeCard(player,
                    actionsInput.getHandIdx(), 2);
        }
        if (!result.equals("se poate plasa")) {
            actionNode.put("command", "placeCard");
            actionNode.put("error", result);
            actionNode.put("handIdx", actionsInput.getHandIdx());
            output.add(actionNode);
        }
    }


    private void handleGetPlayerTurn(final ObjectNode actionNode, final Game game,
                                     final ArrayNode output) {
        actionNode.put("command", "getPlayerTurn");
        actionNode.put("output", game.calculateCurrentPlayerTurn());
        output.add(actionNode);
    }

    private void handleGetPlayerHero(final ActionsInput actionsInput, final ObjectNode actionNode,
                                     final Game game, final ObjectMapper objectMapper,
                                     final ArrayNode output) {
        Player player1 = game.getPlayerOne();
        Player player2 = game.getPlayerTwo();
        Hero hero = actionsInput.getPlayerIdx() == 1
                ? player1.getHero() : player2.getHero();
        actionNode.put("command", "getPlayerHero");
        actionNode.put("playerIdx", actionsInput.getPlayerIdx());

        ObjectNode heroNode = objectMapper.createObjectNode();
        heroNode.put("mana", hero.getMana());
        heroNode.put("description", hero.getDescription());

        ArrayNode heroColors = objectMapper.createArrayNode();
        for (String color : hero.getColors()) {
            heroColors.add(color);
        }
        heroNode.set("colors", heroColors);
        heroNode.put("name", hero.getName());
        heroNode.put("health", hero.getHealth());
        actionNode.set("output", heroNode);
        output.add(actionNode);
    }

    private void handleGetPlayerDeck(final ActionsInput actionsInput, final ObjectNode actionNode,
                                     final Game game, final ObjectMapper objectMapper,
                                     final ArrayNode output) {
        Deck playerDeck = actionsInput.getPlayerIdx() == 1
                ? game.getPlayerOne().getCurrentdeck()
                : game.getPlayerTwo().getCurrentdeck();
        actionNode.put("command", "getPlayerDeck");
        actionNode.put("playerIdx", actionsInput.getPlayerIdx());
        ArrayNode deckArray = objectMapper.createArrayNode();
        for (Card card : playerDeck.getCards()) {
            iterateThroughFrozenCards(objectMapper, deckArray, card);
        }
        actionNode.set("output", deckArray);
        output.add(actionNode);
    }

    private static void outCardAttacked(final ObjectMapper objectMapper, final ArrayNode output,
                                        final ObjectNode actionNode, final Coordinates attacker,
                                        final Coordinates attacked, final String outputString) {
        ObjectNode actionNodeArray = objectMapper.createObjectNode();
        actionNodeArray.put("x", attacker.getX());
        actionNodeArray.put("y", attacker.getY());
        actionNode.put("cardAttacker", actionNodeArray);
        ObjectNode actionNodeArray2 = objectMapper.createObjectNode();
        actionNodeArray2.put("x", attacked.getX());
        actionNodeArray2.put("y", attacked.getY());
        actionNode.put("cardAttacked", actionNodeArray2);
        actionNode.put("error", outputString);
        output.add(actionNode);
    }

    private static void iterateThroughFrozenCards(final ObjectMapper objectMapper,
                                                  final ArrayNode deckArray, final Card card) {
        ObjectNode cardNode = objectMapper.createObjectNode();
        cardNode.put("mana", card.getMana());
        cardNode.put("attackDamage", card.getAttackDamage());
        cardNode.put("health", card.getHealth());
        cardNode.put("description", card.getDescription());
        ArrayNode colorsArray = objectMapper.createArrayNode();
        for (String color : card.getColors()) {
            colorsArray.add(color);
        }
        cardNode.set("colors", colorsArray);
        cardNode.put("name", card.getName());
        deckArray.add(cardNode);
    }

    private static void iterateThroughCards(final ObjectMapper objectMapper,
                                        final ArrayList<Card> cards, final ArrayNode cardsArray) {
        for (Card card : cards) {
            iterateThroughFrozenCards(objectMapper, cardsArray, card);
        }
    }

    private static void getPlayerDeckFromInput(final DecksInput playerOneDecks,
                                               final ArrayList<Deck> decks1) {
        for (int i = 0; i < playerOneDecks.getNrDecks(); i++) {
            ArrayList<Card> cards1 = new ArrayList<>();
            for (int j = 0; j < playerOneDecks.getNrCardsInDeck(); j++) {
                CardInput cardInput = playerOneDecks.getDecks().get(i).get(j);
                cards1.add(new Card(cardInput.getMana(), cardInput.getHealth(),
                        cardInput.getAttackDamage(), cardInput.getDescription(),
                        cardInput.getColors(), cardInput.getName()));
            }
            Deck deck = new Deck();
            deck.setInitialCards(cards1);
            decks1.add(deck);
        }
    }
}
