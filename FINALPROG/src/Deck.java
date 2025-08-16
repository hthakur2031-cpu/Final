import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;

public class Deck {
    public List<Card> drawPile;
    public Stack<Card> discardPile;
    private List<Card> hand;

    public Deck(List<Card> initialCards) {
        this.drawPile = new ArrayList<>(initialCards);
        this.discardPile = new Stack<>();
        this.hand = new ArrayList<>();
        shuffle();
    }

    public void shuffle() {
        Collections.shuffle(drawPile);
    }

    public void drawCards(int numCards) {
        for (int i = 0; i < numCards; i++) {
            if (drawPile.isEmpty()) {
                reshuffleDiscardIntoDraw();
                if (drawPile.isEmpty()) return;
            }
            hand.add(drawPile.remove(0));
        }
    }

    private void reshuffleDiscardIntoDraw() {
        drawPile.addAll(discardPile);
        discardPile.clear();
        shuffle();
    }

    // Old "playCard" split into two flows so we can exile one-time cards
    public Card discardFromHand(int cardIndex) {
        if (cardIndex >= 0 && cardIndex < hand.size()) {
            Card c = hand.remove(cardIndex);
            discardPile.push(c);
            return c;
        }
        return null;
    }

    public Card exileFromHand(int cardIndex) {
        if (cardIndex >= 0 && cardIndex < hand.size()) {
            return hand.remove(cardIndex); // just remove; no discard
        }
        return null;
    }

    public List<Card> getHand() { return new ArrayList<>(hand); }
    public int getDrawPileSize() { return drawPile.size(); }
    public int getDiscardPileSize() { return discardPile.size(); }
}
