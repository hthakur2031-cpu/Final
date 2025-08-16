import java.util.*;

public class CardSynergyGraph {
    private Map<Card, List<Card>> adjacencyList = new HashMap<>();

    public CardSynergyGraph() {
        initializeSynergies();
    }

    private void initializeSynergies() {
        // Fire + Ice synergy example
        Card fireball = CardDatabase.getCardById(1);
        Card iceShard = CardDatabase.getCardById(5);
        if (fireball != null && iceShard != null) {
            addSynergy(fireball, iceShard);
        }
    }

    public void addSynergy(Card card1, Card card2) {
        adjacencyList.putIfAbsent(card1, new ArrayList<>());
        adjacencyList.putIfAbsent(card2, new ArrayList<>());
        adjacencyList.get(card1).add(card2);
        adjacencyList.get(card2).add(card1);
    }

    public void checkSynergies(List<Card> playedCards) {
        for (int i = 0; i < playedCards.size(); i++) {
            for (int j = i + 1; j < playedCards.size(); j++) {
                Card a = playedCards.get(i);
                Card b = playedCards.get(j);
                if (adjacencyList.containsKey(a) && adjacencyList.get(a).contains(b)) {
                    System.out.println("Synergy activated between " +
                            a.getName() + " and " + b.getName() + "!");
                }
            }
        }
    }
}
