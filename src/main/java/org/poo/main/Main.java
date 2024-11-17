package org.poo.main;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import org.poo.cards.Card;
import org.poo.cards.Hero;

import org.poo.checker.Checker;
import org.poo.checker.CheckerConstants;

import org.poo.entitati.Deck;
import org.poo.entitati.Game;
import org.poo.entitati.Player;
import org.poo.entitati.Table;

import org.poo.fileio.ActionsInput;
import org.poo.fileio.CardInput;
import org.poo.fileio.Coordinates;
import org.poo.fileio.DecksInput;
import org.poo.fileio.GameInput;
import org.poo.fileio.Input;
import org.poo.fileio.StartGameInput;

import org.poo.statistics.Statistics;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Objects;

/**
 * The entry point to this homework. It runs the checker that tests your implentation.
 */
public final class Main {
    /**
     * for coding style
     */
    private Main() {
    }

    /**
     * DO NOT MODIFY MAIN METHOD
     * Call the checker
     *
     * @param args from command line
     * @throws IOException in case of exceptions to reading / writing
     */
    public static void main(final String[] args) throws IOException {
        File directory = new File(CheckerConstants.TESTS_PATH);
        Path path = Paths.get(CheckerConstants.RESULT_PATH);

        if (Files.exists(path)) {
            File resultFile = new File(String.valueOf(path));
            for (File file : Objects.requireNonNull(resultFile.listFiles())) {
                file.delete();
            }
            resultFile.delete();
        }
        Files.createDirectories(path);

        for (File file : Objects.requireNonNull(directory.listFiles())) {
            String filepath = CheckerConstants.OUT_PATH + file.getName();
            File out = new File(filepath);
            boolean isCreated = out.createNewFile();
            if (isCreated) {
                action(file.getName(), filepath);
            }
        }

        Checker.calculateScore();
    }

    /**
     * @param filePath1 for input file
     * @param filePath2 for output file
     * @throws IOException in case of exceptions to reading / writing
     */
    public static void action(final String filePath1,
                              final String filePath2) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        Input inputData = objectMapper.readValue(new File(CheckerConstants.TESTS_PATH + filePath1),
                Input.class);
        ArrayNode output = objectMapper.createArrayNode();
        /*
         * TODO Implement your function here
         *
         * How to add output to the output array?
         * There are multiple ways to do this, here is one example:
         *
         * ObjectMapper mapper = new ObjectMapper();
         *
         * ObjectNode objectNode = mapper.createObjectNode();
         * objectNode.put("field_name", "field_value");
         *
         * ArrayNode arrayNode = mapper.createArrayNode();
         * arrayNode.add(objectNode);
         *
         * output.add(arrayNode);
         * output.add(objectNode);
         *
         */
        ArrayList<GameInput> games = inputData.getGames();
        DecksInput playerOneDecks = inputData.getPlayerOneDecks();
        DecksInput playerTwoDecks = inputData.getPlayerTwoDecks();
        ArrayList<Deck> decks1 = new ArrayList<>(playerOneDecks.getNrDecks());
        ArrayList<Deck> decks2 = new ArrayList<>();
        getPlayerDeckFromInput(playerOneDecks, decks1);
        getPlayerDeckFromInput(playerTwoDecks, decks2);
        Statistics gameStatistics = new Statistics();
        for (int i = 0; i < games.size(); i++) {
            StartGameInput startgame = games.get(i).getStartGame();
            ArrayList<ActionsInput> actions = games.get(i).getActions();
            CardInput heroInput1 = startgame.getPlayerOneHero();
            CardInput heroInput2 = startgame.getPlayerTwoHero();
            Hero heroP1 = new Hero(heroInput1.getMana(),
                    heroInput1.getHealth(), heroInput1.getAttackDamage(),
                    heroInput1.getDescription(), heroInput1.getColors(), heroInput1.getName());
            Hero heroP2 = new Hero(heroInput2.getMana(), heroInput2.getHealth(),
                    heroInput2.getAttackDamage(),
                    heroInput2.getDescription(), heroInput2.getColors(), heroInput2.getName());
            Player player1 = new Player(decks1, heroP1, startgame.getPlayerOneDeckIdx(), 0);
            Player player2 = new Player(decks2, heroP2, startgame.getPlayerTwoDeckIdx(), 0);
            Table table = new Table();
            Game game = new Game(player1, player2, startgame.getStartingPlayer(),
                    startgame.getShuffleSeed(),
                    1, table);
            game.startGame();
            game.startRound();
            for (int j = 0; j < actions.size(); j++) {
                ObjectNode actionNode = objectMapper.createObjectNode();
                ActionsInput action = actions.get(j);
                switch (action.getCommand()) {
                    case "getPlayerDeck":
                        Deck playerDeck = action.getPlayerIdx() == 1
                            ? game.getPlayerOne().getCurrentdeck()
                               : game.getPlayerTwo().getCurrentdeck();
                        actionNode.put("command", "getPlayerDeck");
                        actionNode.put("playerIdx", action.getPlayerIdx());
                        ArrayNode deckArray = objectMapper.createArrayNode();
                        for (Card card : playerDeck.getCards()) {
                            iterateThroughFrozenCards(objectMapper, deckArray, card);
                        }
                        actionNode.set("output", deckArray);
                        output.add(actionNode);
                        break;

                    case "getPlayerHero":
                        Hero hero = action.getPlayerIdx() == 1
                                ? player1.getHero() : player2.getHero();
                        actionNode.put("command", "getPlayerHero");
                        actionNode.put("playerIdx", action.getPlayerIdx());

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
                        break;

                    case "getPlayerTurn":
                        int currentTurn = game.calculateCurrentPlayerTurn();
                        actionNode.put("command", "getPlayerTurn");
                        actionNode.put("output", game.calculateCurrentPlayerTurn());
                        output.add(actionNode);
                        break;
                    case "endPlayerTurn":
                        //nu trebuie sa afiseze nimics
                        game.endTurn(game, gameStatistics);
                        break;

                    case "placeCard":
                        Player player;
                        String result;
                        if (game.calculateCurrentPlayerTurn() == 1) {
                            player = game.getPlayerOne();
                            result = game.getTable().placeCard(player, action.getHandIdx(), 1);
                        } else {
                            player = game.getPlayerTwo();
                            result = game.getTable().placeCard(player, action.getHandIdx(), 2);
                        }
                        if (!result.equals("se poate plasa")) {
                            actionNode.put("command", "placeCard");
                            actionNode.put("error", result);
                            actionNode.put("handIdx", action.getHandIdx());
                            output.add(actionNode);
                        }


                        break;
                    case "getCardsInHand":
                        actionNode.put("command", "getCardsInHand");
                        actionNode.put("playerIdx", action.getPlayerIdx());
                        ArrayList<Card> cards;
                        if (action.getPlayerIdx() == 1) {
                            cards = game.getPlayerOne().getHand();
                        } else if (action.getPlayerIdx() == 2) {
                            cards = game.getPlayerTwo().getHand();
                        } else {
                            actionNode.put("error", "Invalid player index.");
                            output.add(actionNode);
                            break;
                        }
                        // Check if the hand is null or empty
                        ArrayNode cardsArray = objectMapper.createArrayNode();
                        if (cards != null) {
                            iterateThroughCards(objectMapper, cards, cardsArray);
                        }
                        // Attach the output to the action node
                        actionNode.set("output", cardsArray);
                        output.add(actionNode);
                        break;
                    case "getCardsOnTable":
                        actionNode.put("command", "getCardsOnTable");
                        ArrayNode outputArray = objectMapper.createArrayNode();
                        for (int x = 0; x < 4; x++) {
                            ArrayNode rowArray = objectMapper.createArrayNode();
                            ArrayList<Card> rowCards = game.getTable().getTable().get(x);
                            iterateThroughCards(objectMapper, rowCards, rowArray);

                            outputArray.add(rowArray);
                        }

                        actionNode.set("output", outputArray);
                        output.add(actionNode);
                        break;
                    case "getPlayerMana":
                        actionNode.put("command", "getPlayerMana");
                        if (action.getPlayerIdx() == 1) {
                            actionNode.put("output", game.getPlayerOne().getMana());

                        } else {
                            actionNode.put("output", game.getPlayerTwo().getMana());

                        }
                        actionNode.put("playerIdx", action.getPlayerIdx());
                        output.add(actionNode);
                        break;
                    case "getCardAtPosition":
                        int x = action.getX();
                        int y = action.getY();
                        Card card = game.getCardAtPosition(x, y);
                        if (card != null) {
                            actionNode.put("command", "getCardAtPosition");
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
                            actionNode.put("x", x);
                            actionNode.put("y", y);
                            output.add(actionNode);
                        } else {
                            actionNode.put("command", "getCardAtPosition");
                            actionNode.put("output", "No card available at that position.");
                            actionNode.put("x", x);
                            actionNode.put("y", y);
                            output.add(actionNode);
                        }
                        break;

                    case "cardUsesAttack":
                        Coordinates attacker = action.getCardAttacker();
                        Coordinates attacked = action.getCardAttacked();
                        String outputString = game.getTable().cardUsesAttack(attacker, attacked);
                        if (!outputString.equals("takeDamage")) {
                            actionNode.put("command", "cardUsesAttack");
                            outCardAttacked(objectMapper, output, actionNode, attacker,
                                    attacked, outputString);
                        }
                        break;
                    case "cardUsesAbility":
                        attacker = action.getCardAttacker();
                        attacked = action.getCardAttacked();
                        outputString = game.getTable().cardUsesAbility(attacker, attacked);
                        if (!outputString.equals("useAbility")) {
                            actionNode.put("command", "cardUsesAbility");
                            outCardAttacked(objectMapper, output, actionNode,
                                    attacker, attacked, outputString);
                        }
                        break;
                    case "useAttackHero":
                        attacker = action.getCardAttacker();
                        outputString = game.getTable().cardAttacksHero(attacker, game);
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
                                } else if (outputString.equals(
                                        "Player two killed the enemy hero.")) {
                                    gameStatistics.increasePlayerTwoWon();
                                    actionNode.put("gameEnded", outputString);
                                    output.add(actionNode);
                                }

                            }

                        }
                        break;
                    case "getFrozenCardsOnTable":
                        actionNode.put("command", "getFrozenCardsOnTable");
                        outputArray = objectMapper.createArrayNode();
                        for (x = 0; x < 4; x++) {
                            ArrayList<Card> rowCards = game.getTable().getTable().get(x);
                            for (Card card2 : rowCards) {
                                if (card2.isFrozen()) {
                                    iterateThroughFrozenCards(objectMapper, outputArray, card2);
                                }

                            }

                        }
                        actionNode.set("output", outputArray);
                        output.add(actionNode);
                        break;
                    case "useHeroAbility":
                        int row = action.getAffectedRow();
                        outputString = game.getTable().useHeroAblility(row, game);
                        if (!outputString.equals("stillAlive")) {
                            actionNode.put("affectedRow", row);
                            actionNode.put("command", "useHeroAbility");
                            actionNode.put("error", outputString);
                            output.add(actionNode);
                        }
                        break;
                    case "getPlayerOneWins":
                        actionNode.put("command", "getPlayerOneWins");
                        actionNode.put("output", gameStatistics.getPlayerOneWon());
                        output.add(actionNode);
                        break;
                    case "getPlayerTwoWins":
                        actionNode.put("command", "getPlayerTwoWins");
                        actionNode.put("output", gameStatistics.getPlayerTwoWon());
                        output.add(actionNode);
                        break;
                    case "getTotalGamesPlayed":
                        actionNode.put("command", "getTotalGamesPlayed");
                        actionNode.put("output", gameStatistics.getPlayerOneWon()
                                + gameStatistics.getPlayerTwoWon());
                        output.add(actionNode);
                        break;
                    default:
                        System.out.println("Invalid action");
                        break;
                }
            }

        }

        ObjectWriter objectWriter = objectMapper.writerWithDefaultPrettyPrinter();
        objectWriter.writeValue(new

                File(filePath2), output);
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
