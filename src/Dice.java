import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * D&D-style polyhedral dice roller with support for deterministic seeding in tests.
 */
public class Dice {
    public record RollDetail(int count, int sides, int bonus, List<Integer> rolls, int total) {
        public String describe() {
            StringBuilder sb = new StringBuilder();
            sb.append(count).append("d").append(sides);
            if (rolls.size() == 1) {
                sb.append("(").append(rolls.get(0)).append(")");
            } else {
                sb.append(rolls);
            }
            if (bonus > 0) {
                sb.append(" + ").append(bonus);
            } else if (bonus < 0) {
                sb.append(" - ").append(-bonus);
            }
            if (bonus != 0 || rolls.size() > 1) {
                sb.append(" = ").append(total);
            }
            return sb.toString();
        }
    }

    private final Random random;

    public Dice() {
        this.random = new Random();
    }

    public Dice(long seed) {
        this.random = new Random(seed);
    }

    public int d20() {
        return random.nextInt(20) + 1;
    }

    public int d20Disadvantage() {
        return Math.min(d20(), d20());
    }

    public int d20Advantage() {
        return Math.max(d20(), d20());
    }

    public RollDetail roll(int count, int sides, int bonus) {
        List<Integer> rolls = new ArrayList<>(count);
        int sum = 0;
        for (int i = 0; i < count; i++) {
            int r = random.nextInt(sides) + 1;
            rolls.add(r);
            sum += r;
        }
        return new RollDetail(count, sides, bonus, rolls, sum + bonus);
    }

    public int nextInt(int bound) {
        return random.nextInt(bound);
    }
}
