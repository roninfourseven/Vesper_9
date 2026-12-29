import java.util.List;

public class Item {
    public enum ItemType {
        PUZZLE,
        WEAPON,
        ARMOR,
        HEAL,
        COMBAT_UTILITY,
        SCANNER
    }

    private final String id;
    private final String name;
    private final List<String> aliases;
    private final String description;
    private final boolean consumedOnUse;
    private final ItemType type;

    // Optional D&D combat / utility parameters
    private final int attackBonus;
    private final int diceCount;
    private final int diceSides;
    private final int flatBonus;
    private final int armorBonus;

    public Item(String id, String name, List<String> aliases, String description, boolean consumedOnUse) {
        this(id, name, aliases, description, consumedOnUse, ItemType.PUZZLE, 0, 0, 0, 0, 0);
    }

    public static Item weapon(
            String id,
            String name,
            List<String> aliases,
            String description,
            int attackBonus,
            int diceCount,
            int diceSides,
            int damageBonus) {
        return new Item(id, name, aliases, description, false, ItemType.WEAPON,
                attackBonus, diceCount, diceSides, damageBonus, 0);
    }

    public static Item armor(
            String id,
            String name,
            List<String> aliases,
            String description,
            int armorBonus) {
        return new Item(id, name, aliases, description, false, ItemType.ARMOR,
                0, 0, 0, 0, armorBonus);
    }

    public static Item healing(
            String id,
            String name,
            List<String> aliases,
            String description,
            int diceCount,
            int diceSides,
            int healBonus) {
        return new Item(id, name, aliases, description, true, ItemType.HEAL,
                0, diceCount, diceSides, healBonus, 0);
    }

    public static Item combatUtility(
            String id,
            String name,
            List<String> aliases,
            String description,
            int diceCount,
            int diceSides,
            int damageBonus) {
        return new Item(id, name, aliases, description, true, ItemType.COMBAT_UTILITY,
                0, diceCount, diceSides, damageBonus, 0);
    }

    public static Item scanner(
            String id,
            String name,
            List<String> aliases,
            String description) {
        return new Item(id, name, aliases, description, false, ItemType.SCANNER,
                0, 0, 0, 0, 0);
    }

    private Item(
            String id,
            String name,
            List<String> aliases,
            String description,
            boolean consumedOnUse,
            ItemType type,
            int attackBonus,
            int diceCount,
            int diceSides,
            int flatBonus,
            int armorBonus) {
        this.id = id;
        this.name = name;
        this.aliases = aliases;
        this.description = description;
        this.consumedOnUse = consumedOnUse;
        this.type = type;
        this.attackBonus = attackBonus;
        this.diceCount = diceCount;
        this.diceSides = diceSides;
        this.flatBonus = flatBonus;
        this.armorBonus = armorBonus;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isConsumedOnUse() {
        return consumedOnUse;
    }

    public ItemType getType() {
        return type;
    }

    public int getAttackBonus() {
        return attackBonus;
    }

    public int getDiceCount() {
        return diceCount;
    }

    public int getDiceSides() {
        return diceSides;
    }

    public int getFlatBonus() {
        return flatBonus;
    }

    public int getArmorBonus() {
        return armorBonus;
    }

    public String getDamageFormula() {
        if (diceCount <= 0 || diceSides <= 0) {
            return "";
        }
        return diceCount + "d" + diceSides + (flatBonus > 0 ? "+" + flatBonus : "");
    }

    public boolean matches(String query) {
        if (query == null || query.isBlank()) {
            return false;
        }
        String normalized = query.trim().toLowerCase();
        if (name.toLowerCase().equals(normalized) || id.toLowerCase().equals(normalized)) {
            return true;
        }
        for (String alias : aliases) {
            if (alias.toLowerCase().equals(normalized)) {
                return true;
            }
        }
        return name.toLowerCase().contains(normalized);
    }
}
