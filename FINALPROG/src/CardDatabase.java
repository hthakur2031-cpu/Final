import java.util.*;

public class CardDatabase {
    private static final Map<Integer, Card> cardMap = new HashMap<>();

    // For readability
    private static Card c(int id, String n, String d, int dmg, int heal, int def,
                          String type, Card.Rarity r, boolean once) {
        return new Card(id, n, d, dmg, heal, def, type, r, once);
    }

    static {
        // ===== Basics (Common) =====
        cardMap.put(1,  c(1,  "Fireball", "Deals 10 damage", 10, 0, 0, "Attack", Card.Rarity.COMMON, false));
        cardMap.put(2,  c(2,  "Heal", "Heals 8 HP", 0, 8, 0, "Heal", Card.Rarity.COMMON, false));
        cardMap.put(3,  c(3,  "Shield", "Gains 5 defense", 0, 0, 5, "Defense", Card.Rarity.COMMON, false));
        cardMap.put(4,  c(4,  "Lightning Bolt", "Deals 15 damage (flavor: recoil 3)", 15, 0, 0, "Attack", Card.Rarity.RARE, false));
        cardMap.put(5,  c(5,  "Ice Shard", "Deals 8 damage and chills", 8, 0, -2, "Attack", Card.Rarity.COMMON, false));
        cardMap.put(6,  c(6,  "Life Drain", "Deals 6 damage and heals 6", 6, 6, 0, "Attack", Card.Rarity.RARE, false));
        cardMap.put(7,  c(7,  "Berserk Slash", "Deals 20 damage but risky", 20, 0, 0, "Attack", Card.Rarity.RARE, false));
        cardMap.put(8,  c(8,  "Guardian's Stance", "Gain 8 defense; chip 4 dmg", 4, 0, 8, "Defense", Card.Rarity.COMMON, false));
        cardMap.put(9,  c(9,  "Quick Jab", "Deals 5 damage twice (10 total)", 10, 0, 0, "Attack", Card.Rarity.COMMON, false));
        cardMap.put(10, c(10, "Holy Light", "Heals 6 and adds 4 defense", 0, 6, 4, "Heal", Card.Rarity.COMMON, false));

        // ===== Upgrades T2 (Rare/Epic) =====
        cardMap.put(101, c(101, "Mega Fireball", "Deals 20 damage", 20, 0, 0, "Attack", Card.Rarity.RARE, false));
        cardMap.put(102, c(102, "Greater Heal", "Heals 15 HP", 0, 15, 0, "Heal", Card.Rarity.RARE, false));
        cardMap.put(103, c(103, "Tower Shield", "Gains 10 defense", 0, 0, 10, "Defense", Card.Rarity.RARE, false));
        cardMap.put(104, c(104, "Storm Strike", "Deals 25 damage (flavor: recoil 5)", 25, 0, 0, "Attack", Card.Rarity.EPIC, false));
        cardMap.put(105, c(105, "Frostbite", "Deals 14 damage and -4 defense", 14, 0, -4, "Attack", Card.Rarity.RARE, false));
        cardMap.put(106, c(106, "Vampiric Touch", "Deals 12 damage and heals 12", 12, 12, 0, "Attack", Card.Rarity.EPIC, false));
        cardMap.put(107, c(107, "Blood Frenzy", "Deals 30 damage (risky)", 30, 0, 0, "Attack", Card.Rarity.EPIC, false));
        cardMap.put(108, c(108, "Guardian Wall", "Gain 15 defense; deal 6", 6, 0, 15, "Defense", Card.Rarity.RARE, false));
        cardMap.put(109, c(109, "Double Jab", "Deals 8 damage twice (16 total)", 16, 0, 0, "Attack", Card.Rarity.RARE, false));
        cardMap.put(110, c(110, "Divine Protection", "Heals 12; +8 defense", 0, 12, 8, "Heal", Card.Rarity.RARE, false));

        // ===== Upgrades T3 (Legendary-ish) =====
        cardMap.put(201, c(201, "Inferno", "Deals 35 damage (AOE flavor)", 35, 0, 0, "Attack", Card.Rarity.LEGENDARY, false));
        cardMap.put(202, c(202, "Divine Heal", "Heals 25 HP", 0, 25, 0, "Heal", Card.Rarity.LEGENDARY, false));
        cardMap.put(203, c(203, "Aegis", "Gain 20 defense and 5 HP", 0, 5, 20, "Defense", Card.Rarity.LEGENDARY, false));
        cardMap.put(204, c(204, "Thunderstorm", "Deals 40 damage (flavor: recoil 10)", 40, 0, 0, "Attack", Card.Rarity.LEGENDARY, false));
        cardMap.put(205, c(205, "Glacial Prison", "Deals 25 damage; heavy chill", 25, 0, -6, "Attack", Card.Rarity.LEGENDARY, false));
        cardMap.put(206, c(206, "Soul Harvest", "Deals 20 and heals 20", 20, 20, 0, "Attack", Card.Rarity.LEGENDARY, false));
        cardMap.put(207, c(207, "Rage Unleashed", "Deals 50 damage (very risky)", 50, 0, 0, "Attack", Card.Rarity.LEGENDARY, false));
        cardMap.put(208, c(208, "Guardian's Bastion", "Gain 25 defense; deal 8", 8, 0, 25, "Defense", Card.Rarity.LEGENDARY, false));
        cardMap.put(209, c(209, "Triple Jab", "Deals 10 x3 (30 total)", 30, 0, 0, "Attack", Card.Rarity.LEGENDARY, false));
        cardMap.put(210, c(210, "Heaven's Grace", "Heals 20; +12 defense", 0, 20, 12, "Heal", Card.Rarity.LEGENDARY, false));

        // ===== Special new toys =====
        // Combo finisher: stronger if you played Ice Shard last turn.
        cardMap.put(300, c(300, "Combust", "Deals 12 damage (+10 if after Ice Shard)", 12, 0, 0, "Attack", Card.Rarity.RARE, false));

        // One-time nuke: play once, then it's gone (exiled)
        cardMap.put(301, c(301, "Phoenix Nova", "One-time: deal 28 damage, then vanish", 28, 0, 0, "Attack", Card.Rarity.EPIC, true));

        // Trap: arms a counterstrike; triggers on next time you are damaged
        cardMap.put(302, c(302, "Spike Trap", "Arms a trap: next time you take damage, retaliate 8", 0, 0, 0, "Trap", Card.Rarity.RARE, true));

        // Environment: global 2-turn chill, -3 enemy attack each turn
        cardMap.put(303, c(303, "Blizzard", "Environment: 2 turns of -3 attack to both players", 0, 0, 0, "Environment", Card.Rarity.RARE, true));
    }

    public static Card getCardById(int id) {
        return cardMap.get(id);
    }

    public static List<Card> getStarterDeck() {
        // More variety; two copies each of a mix (simple, readable)
        int[] starterIds = {1,2,3,4,5,6,8,9,10,300,302};
        List<Card> deck = new ArrayList<>();
        for (int id : starterIds) {
            deck.add(getCardById(id));
            deck.add(getCardById(id));
        }
        // one copy of Blizzard + Phoenix Nova as treats
        deck.add(getCardById(303));
        deck.add(getCardById(301));
        return deck;
    }
}
