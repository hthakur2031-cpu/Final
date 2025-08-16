public class Card {
    public enum Rarity { COMMON, RARE, EPIC, LEGENDARY }

    private int id;
    private String name;
    private String description;
    private int damage;
    private int heal;
    private int defense;
    private String cardType;      // "Attack", "Heal", "Defense", "Trap", "Environment", etc.
    private Rarity rarity;
    private boolean oneTime;      // one-and-done cards

    public Card(int id, String name, String description,
                int damage, int heal, int defense,
                String cardType, Rarity rarity, boolean oneTime) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.damage = damage;
        this.heal = heal;
        this.defense = defense;
        this.cardType = cardType;
        this.rarity = rarity;
        this.oneTime = oneTime;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getDamage() { return damage; }
    public int getHeal() { return heal; }
    public int getDefense() { return defense; }
    public String getCardType() { return cardType; }
    public Rarity getRarity() { return rarity; }
    public boolean isOneTime() { return oneTime; }

    @Override
    public String toString() {
        return name + " [" + rarity + "] (" + cardType + "): " + description;
    }
}
