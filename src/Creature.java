import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/**
 * Specimen X-9 ("The Stalker"): a relentless containment horror stalking the player across Vesper-9.
 */
public class Creature {
    public static final String DEFAULT_NAME = "Specimen X-9 (The Stalker)";
    public static final int DEFAULT_MAX_HP = 52;
    public static final int DEFAULT_AC = 14;
    public static final int DEFAULT_ATTACK_BONUS = 5;
    public static final int INITIATIVE_BONUS = 3;

    private final String name;
    private final int maxHp;
    private final int armorClass;
    private final int attackBonus;

    private int hp;
    private boolean alive;
    private Location currentLocation;
    private int stunnedTurns;
    private int blindedTurns;
    private int pounceCooldown;
    private int stalkCounter;

    public Creature(Location startLocation) {
        this.name = DEFAULT_NAME;
        this.maxHp = DEFAULT_MAX_HP;
        this.armorClass = DEFAULT_AC;
        this.attackBonus = DEFAULT_ATTACK_BONUS;
        this.hp = DEFAULT_MAX_HP;
        this.alive = true;
        this.currentLocation = startLocation;
        this.stunnedTurns = 0;
        this.blindedTurns = 0;
        this.pounceCooldown = 1;
        this.stalkCounter = 0;
    }

    public String getName() {
        return name;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = Math.max(0, Math.min(maxHp, hp));
        if (this.hp == 0) {
            this.alive = false;
        }
    }

    public int getArmorClass() {
        return armorClass;
    }

    public int getAttackBonus() {
        return attackBonus;
    }

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
        if (!alive) {
            this.hp = 0;
        }
    }

    public void takeDamage(int amount) {
        if (amount > 0) {
            hp = Math.max(0, hp - amount);
            if (hp == 0) {
                alive = false;
            }
        }
    }

    public Location getCurrentLocation() {
        return currentLocation;
    }

    public void setCurrentLocation(Location location) {
        this.currentLocation = location;
    }

    public int getStunnedTurns() {
        return stunnedTurns;
    }

    public void setStunnedTurns(int stunnedTurns) {
        this.stunnedTurns = Math.max(0, stunnedTurns);
    }

    public int getBlindedTurns() {
        return blindedTurns;
    }

    public void setBlindedTurns(int blindedTurns) {
        this.blindedTurns = Math.max(0, blindedTurns);
    }

    public int getPounceCooldown() {
        return pounceCooldown;
    }

    public void setPounceCooldown(int pounceCooldown) {
        this.pounceCooldown = Math.max(0, pounceCooldown);
    }

    public int getStalkCounter() {
        return stalkCounter;
    }

    public void setStalkCounter(int stalkCounter) {
        this.stalkCounter = Math.max(0, stalkCounter);
    }

    /**
     * Advances the Stalker one step toward or around the player using open (non-locked) exits.
     * Paces movement based on distance so the creature feels menacing without teleporting.
     */
    public void stalkStep(Location playerLocation, Dice dice) {
        if (!alive || currentLocation == null || playerLocation == null || currentLocation == playerLocation) {
            return;
        }

        stalkCounter++;
        int dist = shortestOpenDistance(currentLocation, playerLocation);

        // If far (> 6 steps) or unreachable behind a locked door, move every 2nd turn
        if (dist < 0 || dist > 6) {
            if (stalkCounter % 2 != 0) {
                return;
            }
        }

        List<Location> openNeighbors = getOpenNeighbors(currentLocation);
        if (openNeighbors.isEmpty()) {
            return;
        }

        // When unreachable or with a 25% prowl chance at medium distance, pick a random open neighbor
        if (dist < 0 || (dist > 2 && dice.nextInt(100) < 25)) {
            currentLocation = openNeighbors.get(dice.nextInt(openNeighbors.size()));
            return;
        }

        Location nextStep = findNextStepTowards(currentLocation, playerLocation);
        if (nextStep != null) {
            currentLocation = nextStep;
        }
    }

    public static List<Location> getOpenNeighbors(Location loc) {
        List<Location> neighbors = new ArrayList<>();
        for (Direction dir : Direction.values()) {
            Location next = loc.getExit(dir);
            if (next != null && !loc.isDirectionBlocked(dir)) {
                neighbors.add(next);
            }
        }
        return neighbors;
    }

    /**
     * Returns shortest distance along currently unlocked exits, or -1 if separated by a locked gate.
     */
    public static int shortestOpenDistance(Location from, Location to) {
        if (from == null || to == null) {
            return -1;
        }
        if (from == to) {
            return 0;
        }
        Map<Location, Integer> dist = new HashMap<>();
        Queue<Location> queue = new ArrayDeque<>();
        dist.put(from, 0);
        queue.add(from);
        while (!queue.isEmpty()) {
            Location cur = queue.poll();
            int d = dist.get(cur);
            for (Location next : getOpenNeighbors(cur)) {
                if (!dist.containsKey(next)) {
                    if (next == to) {
                        return d + 1;
                    }
                    dist.put(next, d + 1);
                    queue.add(next);
                }
            }
        }
        return -1;
    }

    private Location findNextStepTowards(Location from, Location target) {
        Map<Location, Location> firstStep = new HashMap<>();
        Queue<Location> queue = new ArrayDeque<>();
        for (Location neighbor : getOpenNeighbors(from)) {
            if (neighbor == target) {
                return neighbor;
            }
            firstStep.put(neighbor, neighbor);
            queue.add(neighbor);
        }
        while (!queue.isEmpty()) {
            Location cur = queue.poll();
            Location originStep = firstStep.get(cur);
            for (Location next : getOpenNeighbors(cur)) {
                if (next != from && !firstStep.containsKey(next)) {
                    if (next == target) {
                        return originStep;
                    }
                    firstStep.put(next, originStep);
                    queue.add(next);
                }
            }
        }
        return null;
    }
}
