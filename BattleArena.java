import java.util.Random;
import java.util.Scanner;

/** Anything that can attack and be attacked. */
interface Attackable {
    void attack(Combatant target);
    void takeDamage(int amount);
}

/** Anything that can restore its own health. */
interface Healable {
    void heal();
    boolean canHeal();
}

/** Shared state and behaviour of all fighters. */
abstract class Combatant implements Attackable, Healable {
    protected static final Random RANDOM = new Random();

    private final String name;
    private final int maxHealth;
    private int health;
    private int potions = 3;

    Combatant(String name, int maxHealth) {
        this.name = name;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
    }

    String getName()   { return name; }
    boolean isAlive()  { return health > 0; }

    String status() {
        return String.format("%-13s HP %3d/%d  heals %d", name, health, maxHealth, potions);
    }

    /** Random whole number from min to max, both included. */
    protected int roll(int min, int max) {
        return min + RANDOM.nextInt(max - min + 1);
    }

    @Override
    public void takeDamage(int amount) {
        health = Math.max(0, health - amount);
        System.out.println(name + " takes " + amount + " damage.");
    }

    @Override
    public boolean canHeal() {
        return potions > 0 && health < maxHealth;
    }

    @Override
    public void heal() {
        if (!canHeal()) return;
        int restored = Math.min(healAmount(), maxHealth - health);
        health += restored;
        potions--;
        System.out.println(name + " recovers " + restored + " HP.");
    }

    /** Each class heals by a different amount. */
    protected abstract int healAmount();
}

/** High health, steady damage, blocks part of every hit. */
class Warrior extends Combatant {
    Warrior(String owner) { super(owner + " Warrior", 120); }

    @Override
    public void attack(Combatant target) {
        System.out.println(getName() + " swings a sword!");
        target.takeDamage(roll(14, 20));
    }

    @Override
    public void takeDamage(int amount) {
        super.takeDamage(Math.max(0, amount - 3)); // armour
    }

    @Override
    protected int healAmount() { return 20; }
}

/** Low health, high but unpredictable damage, strong healing. */
class Mage extends Combatant {
    Mage(String owner) { super(owner + " Mage", 90); }

    @Override
    public void attack(Combatant target) {
        System.out.println(getName() + " casts a fireball!");
        target.takeDamage(roll(12, 28));
    }

    @Override
    protected int healAmount() { return 30; }
}

/** Medium health, can land critical hits. */
class Rogue extends Combatant {
    Rogue(String owner) { super(owner + " Rogue", 100); }

    @Override
    public void attack(Combatant target) {
        int damage = roll(12, 18);
        if (RANDOM.nextInt(100) < 25) {
            damage *= 2;
            System.out.println(getName() + " lands a CRITICAL backstab!");
        } else {
            System.out.println(getName() + " strikes with daggers!");
        }
        target.takeDamage(damage);
    }

    @Override
    protected int healAmount() { return 25; }
}

public class BattleArena {
    private static final Scanner INPUT = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== TURN-BASED BATTLE ARENA ===");
        System.out.println("1) Warrior  2) Mage  3) Rogue");

        Combatant player = create(readChoice("Choose your fighter: ", 3), "Your");
        Combatant enemy = create(1 + new Random().nextInt(3), "Enemy");
        System.out.println("Your opponent: " + enemy.getName());

        for (int round = 1; player.isAlive() && enemy.isAlive(); round++) {
            System.out.println("\n--- Round " + round + " ---");
            System.out.println(player.status());
            System.out.println(enemy.status());

            playerTurn(player, enemy);
            if (enemy.isAlive()) {
                enemyTurn(enemy, player);
            }
        }

        System.out.println(player.isAlive() ? "\nYou win!" : "\nYou were defeated.");
    }

    private static Combatant create(int choice, String owner) {
        switch (choice) {
            case 1:  return new Warrior(owner);
            case 2:  return new Mage(owner);
            default: return new Rogue(owner);
        }
    }

    private static void playerTurn(Combatant player, Combatant enemy) {
        while (true) {
            int action = readChoice("1) Attack  2) Heal : ", 2);
            if (action == 1) {
                player.attack(enemy);
                return;
            }
            if (player.canHeal()) {
                player.heal();
                return;
            }
            System.out.println("You can't heal now (full HP or no heals left).");
        }
    }

    private static void enemyTurn(Combatant enemy, Combatant player) {
        // Heal sometimes when hurt, otherwise attack.
        if (enemy.canHeal() && new Random().nextInt(100) < 20) {
            enemy.heal();
        } else {
            enemy.attack(player);
        }
    }

    /** Keeps asking until the user types a number from 1 to max. */
    private static int readChoice(String prompt, int max) {
        while (true) {
            System.out.print(prompt);
            if (!INPUT.hasNextLine()) {
                System.out.println("\nInput closed. Exiting.");
                System.exit(0);
            }
            String line = INPUT.nextLine().trim();
            for (int i = 1; i <= max; i++) {
                if (line.equals(String.valueOf(i))) return i;
            }
            System.out.println("Please enter a number from 1 to " + max + ".");
        }
    }
}
