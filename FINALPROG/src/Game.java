import java.util.*;

public class Game {
    private Player player1;
    private Player player2;
    private Player currentPlayer;
    private Scanner scanner;
    private CardUpgradeTree upgradeTree;
    private CardSynergyGraph synergyGraph;
    private List<Card> cardsPlayedThisTurn;

    // Played count per player -> cardId -> count (for upgrade gating)
    private Map<Player, Map<Integer, Integer>> cardPlayCount;

    // Track last card id per player (for simple combo like Combust after Ice Shard)
    private Map<Player, Integer> lastCardPlayedId;

    // Simple trap: player -> trap retaliate damage (consumed on trigger)
    private Map<Player, Integer> activeTrapDamage;

    // Simple environment effect: name + remaining turns + damageModifier (could extend later)
    private static class EnvironmentEffect {
        String name;
        int turns;
        int attackModifier; // negative reduces attack damage globally
        EnvironmentEffect(String n, int t, int mod) {
            name = n; turns = t; attackModifier = mod;
        }
    }
    private EnvironmentEffect env = null;

    public Game() {
        scanner = new Scanner(System.in);
        upgradeTree = new CardUpgradeTree();
        synergyGraph = new CardSynergyGraph();
        cardsPlayedThisTurn = new ArrayList<>();
        cardPlayCount = new HashMap<>();
        lastCardPlayedId = new HashMap<>();
        activeTrapDamage = new HashMap<>();
        initializePlayers();
    }

    private void initializePlayers() {
        List<Card> starterDeck = CardDatabase.getStarterDeck();
        player1 = new Player("Player 1", 50, starterDeck);
        player2 = new Player("Player 2", 50, starterDeck);
        currentPlayer = player1;

        cardPlayCount.put(player1, new HashMap<>());
        cardPlayCount.put(player2, new HashMap<>());
        lastCardPlayedId.put(player1, -1);
        lastCardPlayedId.put(player2, -1);
        activeTrapDamage.put(player1, 0);
        activeTrapDamage.put(player2, 0);

        player1.getDeck().drawCards(5);
        player2.getDeck().drawCards(5);
    }

    public void startGame() {
        System.out.println("=== Card Battle Arena ===");
        System.out.println("Traps, Environment, Combos, One-time nukes, and upgrades after playing the same card twice.");

        while (!player1.isDefeated() && !player2.isDefeated()) {
            playTurn();
            switchPlayer();
        }

        endGame();
    }

    private void playTurn() {
        cardsPlayedThisTurn.clear();
        System.out.println("\n=== " + currentPlayer.getName() + "'s Turn ===");
        System.out.println("HP: " + currentPlayer.getHealth() + " | Defense: " + currentPlayer.getDefense());
        if (env != null) {
            System.out.println("Environment active: " + env.name + " (" + env.turns + " turn(s) left).");
        }

        // Environment decays at start of turn after informing
        if (env != null && --env.turns <= 0) {
            System.out.println("The environment effect fades.");
            env = null;
        }

        Deck deck = currentPlayer.getDeck();
        deck.drawCards(1);
        System.out.println("Drew 1 card. Deck: " + deck.getDrawPileSize() + " | Discard: " + deck.getDiscardPileSize());

        List<Card> hand = deck.getHand();
        if (hand.isEmpty()) {
            System.out.println("No cards in hand! Ending turn.");
            return;
        }

        System.out.println("\nYour Hand:");
        for (int i = 0; i < hand.size(); i++) {
            System.out.println((i + 1) + ". " + hand.get(i));
        }
        int choice = getValidIntInput("Choose a card (1-" + hand.size() + ") or 0 to end turn: ", 0, hand.size());
        if (choice == 0) return;

        // Peek choice first so we know whether to discard or exile
        Card chosen = hand.get(choice - 1);
        if (chosen == null) {
            System.out.println("Weird… that card vanished. Skipping.");
            return;
        }

        // one-time/trap/env are exiled (removed from game), others go to discard
        boolean exile = chosen.isOneTime()
                || chosen.getCardType().equalsIgnoreCase("Trap")
                || chosen.getCardType().equalsIgnoreCase("Environment");

        Card playedCard = exile ? deck.exileFromHand(choice - 1)
                : deck.discardFromHand(choice - 1);

        if (playedCard == null) {
            System.out.println("Could not play that card. Try again next turn.");
            return;
        }

        cardsPlayedThisTurn.add(playedCard);
        resolveCard(playedCard);
        lastCardPlayedId.put(currentPlayer, playedCard.getId());

        // Track plays for upgrade gating
        Map<Integer, Integer> playCount = cardPlayCount.get(currentPlayer);
        int count = playCount.getOrDefault(playedCard.getId(), 0) + 1;
        playCount.put(playedCard.getId(), count);
        if (count >= 2) {
            handleUpgrades(playedCard);
            playCount.put(playedCard.getId(), 0); // reset after upgrade flow
        }

        synergyGraph.checkSynergies(cardsPlayedThisTurn);
    }

    private void resolveCard(Card card) {
        String type = card.getCardType();
        if (type.equalsIgnoreCase("Trap")) {
            // Arms a trap; next time you take damage, retaliate 8 (or based on card damage/heal fields if you want)
            int val = Math.max(8, card.getDamage());
            activeTrapDamage.put(currentPlayer, val);
            System.out.println(currentPlayer.getName() + " arms a trap (" + val + " retaliate). It will trigger when they are next damaged.");
            return;
        }

        if (type.equalsIgnoreCase("Environment")) {
            // Simple Blizzard: 2 turns, -3 attack
            env = new EnvironmentEffect(card.getName(), 2, -3);
            System.out.println("Environment shifts to " + env.name + " for " + env.turns + " turns.");
            return;
        }

        // Decide who is the target
        Player target = type.equalsIgnoreCase("Heal") || type.equalsIgnoreCase("Defense")
                ? currentPlayer
                : (currentPlayer == player1 ? player2 : player1);

        int damage = Math.max(0, card.getDamage());
        int heal   = Math.max(0, card.getHeal());
        int block  = Math.max(0, card.getDefense());

        // Combo example: If last card you played (previous turn) was Ice Shard (5), and now you play Combust (300) -> +10 damage
        Integer lastId = lastCardPlayedId.getOrDefault(currentPlayer, -1);
        if (card.getId() == 300 && lastId == 5) {
            damage += 10;
            System.out.println("Combo! Combust ignites chilled foe for +10 damage.");
        }

        // Environment affects ATTACKS
        if (env != null && damage > 0) {
            damage = Math.max(0, damage + env.attackModifier);
            if (env.attackModifier != 0) {
                System.out.println("Environment (" + env.name + ") modifies attack by " + env.attackModifier + ".");
            }
        }

        // Apply effects
        if (damage > 0) {
            // Trap retaliation check happens when the TARGET takes damage
            int retaliate = activeTrapDamage.getOrDefault(target, 0);
            target.takeDamage(damage);
            if (retaliate > 0) {
                System.out.println(target.getName() + "'s trap springs! It retaliates for " + retaliate + " damage.");
                Player attacker = (target == player1) ? player2 : player1;
                attacker.takeDamage(retaliate);
                activeTrapDamage.put(target, 0); // consume trap
            }
        }
        if (heal > 0) target.heal(heal);
        if (block > 0) target.addDefense(block);
    }

    private void handleUpgrades(Card playedCard) {
        List<Card> ups = upgradeTree.getPossibleUpgrades(playedCard);
        if (ups.isEmpty()) return;

        System.out.println("\nUpgrade unlocked for " + playedCard.getName() + "!");
        for (int i = 0; i < ups.size(); i++) {
            System.out.println((i + 1) + ". " + ups.get(i));
        }

        int pick = getValidIntInput("Choose upgrade (1-" + ups.size() + ") or 0 to skip: ", 0, ups.size());
        if (pick <= 0) return;

        Card newCard = ups.get(pick - 1);
        upgradeCardInDiscard(playedCard, newCard);
    }

    // Upgrades the FIRST matching copy of the just-played card in the current player's discard
    private void upgradeCardInDiscard(Card oldCard, Card newCard) {
        Deck deck = currentPlayer.getDeck();
        Stack<Card> temp = new Stack<>();
        boolean found = false;

        while (!deck.discardPile.isEmpty()) {
            Card top = deck.discardPile.pop();
            if (!found && top != null && top.getId() == oldCard.getId()) {
                temp.push(newCard);
                found = true;
                System.out.println("Upgraded " + oldCard.getName() + " -> " + newCard.getName() + "!");
            } else {
                temp.push(top);
            }
        }
        while (!temp.isEmpty()) deck.discardPile.push(temp.pop());
        if (!found) {
            System.out.println("(No copy in discard to upgrade right now. That's fine—try again next time.)");
        }
    }

    private void switchPlayer() {
        currentPlayer = (currentPlayer == player1) ? player2 : player1;
    }

    private void endGame() {
        Player winner = player1.isDefeated() ? player2 : player1;
        System.out.println("\n=== Game Over ===");
        System.out.println(winner.getName() + " wins the game!");
    }

    private int getValidIntInput(String prompt, int min, int max) {
        int choice = -1;
        while (true) {
            try {
                System.out.print(prompt);
                choice = new Scanner(System.in).nextInt(); // keep it dumb-simple and isolated
                if (choice >= min && choice <= max) {
                    return choice;
                } else {
                    System.out.println("Enter a number between " + min + " and " + max + ".");
                }
            } catch (Exception e) {
                System.out.println("Invalid input! Please enter a whole number.");
            }
        }
    }

    public static void main(String[] args) {
        Game g = new Game();
        g.startGame();
    }
}
