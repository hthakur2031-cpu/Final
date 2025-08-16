import java.util.List;

public class Player {
    private String name;
    private int health;
    private int defense;
    private Deck deck;

    public Player(String name, int health, List<Card> startingDeck) {
        this.name = name;
        this.health = health;
        this.defense = 0;
        this.deck = new Deck(startingDeck);
    }

    public void takeDamage(int amount) {
        int actualDamage = Math.max(0, amount - defense);
        health -= actualDamage;
        defense = Math.max(0, defense - amount);
        if (actualDamage > 0) {
            System.out.println(name + " takes " + actualDamage + " damage!");
        } else {
            System.out.println(name + " shrugs it off!");
        }
    }

    public void heal(int amount) {
        if (amount <= 0) return;
        health += amount;
        System.out.println(name + " heals " + amount + " HP!");
    }

    public void addDefense(int amount) {
        if (amount <= 0) return;
        defense += amount;
        System.out.println(name + " gains " + amount + " defense!");
    }

    public String getName() { return name; }
    public int getHealth() { return health; }
    public int getDefense() { return defense; }
    public Deck getDeck() { return deck; }

    public boolean isDefeated() {
        return health <= 0;
    }
}
