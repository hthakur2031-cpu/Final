import java.util.*;

public class CardUpgradeTree {
    private final Map<Integer, Integer> nextUpgrade = new HashMap<>();

    public CardUpgradeTree() {
        // Basics -> T2
        nextUpgrade.put(1, 101);  // Fireball -> Mega Fireball
        nextUpgrade.put(2, 102);  // Heal -> Greater Heal
        nextUpgrade.put(3, 103);  // Shield -> Tower Shield
        nextUpgrade.put(5, 105);  // Ice Shard -> Frostbite
        nextUpgrade.put(6, 106);  // Life Drain -> Vampiric Touch
        nextUpgrade.put(8, 108);  // Stance -> Wall
        nextUpgrade.put(9, 109);  // Quick Jab -> Double Jab
        nextUpgrade.put(10, 110); // Holy Light -> Divine Protection
        nextUpgrade.put(4, 104);  // Lightning -> Storm Strike
        nextUpgrade.put(300, 101); // Combust -> Mega Fireball (funneled path)

        // T2 -> T3
        nextUpgrade.put(101, 201);
        nextUpgrade.put(102, 202);
        nextUpgrade.put(103, 203);
        nextUpgrade.put(104, 204);
        nextUpgrade.put(105, 205);
        nextUpgrade.put(106, 206);
        nextUpgrade.put(107, 207);
        nextUpgrade.put(108, 208);
        nextUpgrade.put(109, 209);
        nextUpgrade.put(110, 210);

        // Traps/Environment/One-time usually don't upgrade, but you could map them if you want.
    }

    public List<Card> getPossibleUpgrades(Card currentCard) {
        List<Card> upgrades = new ArrayList<>();
        Integer next = nextUpgrade.get(currentCard.getId());
        if (next != null) {
            Card up = CardDatabase.getCardById(next);
            if (up != null) upgrades.add(up);
        }
        return upgrades;
    }
}
