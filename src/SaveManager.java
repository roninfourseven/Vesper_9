import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Handles saving and loading STATION VESPER-9: The Slow Fall state to plain-text save files.
 * Guarantees idempotent item preservation across save/load cycles (no re-randomization on load).
 */
public final class SaveManager {
    public static final String DEFAULT_SAVE_FILE = "savegame.sav";
    private static final String HEADER = "VESPER9_SLOW_FALL_SAVE_V1";
    private static final String LEGACY_HEADER = "VESPER9_BIGGER_SAVE_V1";
    private static final String FOOTER = "END_SAVE";

    public record LoadedState(
            StationMap map,
            Location currentLocation,
            List<Item> inventory,
            Player player,
            Creature stalker,
            CombatManager combat,
            int turns,
            int visitedCount,
            boolean victory,
            boolean defeat
    ) {}

    private SaveManager() {}

    public static Path resolveSavePath(String arg) {
        String trimmed = (arg == null) ? "" : arg.trim();
        String target = trimmed.isEmpty() ? DEFAULT_SAVE_FILE : trimmed;
        try {
            return Path.of(target);
        } catch (InvalidPathException e) {
            throw new IllegalArgumentException("Invalid save file path '" + target + "': " + e.getReason(), e);
        }
    }

    public static void save(
            Path path,
            StationMap map,
            Location currentLocation,
            List<Item> inventory,
            Player player,
            Creature stalker,
            CombatManager combat,
            int turns,
            boolean victory,
            boolean defeat) throws IOException {
        List<String> lines = serialize(
                map, currentLocation, inventory, player, stalker, combat, turns, victory, defeat);
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        Path tempFile = Files.createTempFile(parent, ".vesper9-slowfall-save-", ".tmp");
        try {
            Files.write(tempFile, lines, StandardCharsets.UTF_8);
            try {
                Files.move(tempFile, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tempFile, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    public static LoadedState load(Path path) throws IOException {
        if (!Files.exists(path)) {
            throw new IOException("Save file not found: " + path);
        }
        if (Files.isDirectory(path)) {
            throw new IOException("Cannot load from a directory: " + path);
        }

        List<String> rawLines = Files.readAllLines(path, StandardCharsets.UTF_8);
        return deserialize(rawLines);
    }

    private static List<String> serialize(
            StationMap map,
            Location currentLocation,
            List<Item> inventory,
            Player player,
            Creature stalker,
            CombatManager combat,
            int turns,
            boolean victory,
            boolean defeat) {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        lines.add("worldSeed=" + map.getWorldSeed());
        lines.add("current=" + currentLocation.getRow() + "," + currentLocation.getCol());
        lines.add("turns=" + turns);
        lines.add("victory=" + victory);
        lines.add("defeat=" + defeat);

        lines.add("playerHp=" + player.getHp());
        lines.add("playerDefending=" + player.isDefending());
        lines.add("playerBleed=" + player.getBleedTurns());
        lines.add("equippedWeapon=" + (player.getEquippedWeapon() != null ? player.getEquippedWeapon().getId() : ""));
        lines.add("equippedArmor=" + (player.getEquippedArmor() != null ? player.getEquippedArmor().getId() : ""));

        Location stalkerLoc = stalker.getCurrentLocation();
        lines.add("stalkerLocation=" + (stalkerLoc != null ? stalkerLoc.getRow() + "," + stalkerLoc.getCol() : ""));
        lines.add("stalkerHp=" + stalker.getHp());
        lines.add("stalkerAlive=" + stalker.isAlive());
        lines.add("stalkerStunned=" + stalker.getStunnedTurns());
        lines.add("stalkerBlinded=" + stalker.getBlindedTurns());
        lines.add("stalkerPounceCd=" + stalker.getPounceCooldown());
        lines.add("stalkerCounter=" + stalker.getStalkCounter());

        lines.add("inCombat=" + combat.isInCombat());
        lines.add("combatRound=" + combat.getRound());
        lines.add("combatPlayerTurn=" + combat.isPlayerTurn());

        List<String> visitedCoords = new ArrayList<>();
        Set<String> solvedIds = new TreeSet<>();
        List<String> roomLines = new ArrayList<>();

        for (int r = 0; r < StationMap.ROWS; r++) {
            for (int c = 0; c < StationMap.COLS; c++) {
                Location loc = map.getLocation(r, c);
                if (loc == null) {
                    continue;
                }
                if (loc.isVisited()) {
                    visitedCoords.add(r + "," + c);
                }
                Problem problem = loc.getProblem();
                if (problem != null && problem.isSolved()) {
                    solvedIds.add(problem.getId());
                }
                if (!loc.getItems().isEmpty()) {
                    List<String> itemIds = new ArrayList<>();
                    for (Item item : loc.getItems()) {
                        itemIds.add(item.getId());
                    }
                    roomLines.add("room." + r + "." + c + "=" + String.join(",", itemIds));
                }
            }
        }

        List<String> inventoryIds = new ArrayList<>();
        for (Item item : inventory) {
            inventoryIds.add(item.getId());
        }

        lines.add("visited=" + String.join(";", visitedCoords));
        lines.add("inventory=" + String.join(",", inventoryIds));
        lines.add("solved=" + String.join(",", solvedIds));
        lines.addAll(roomLines);
        lines.add(FOOTER);
        return lines;
    }

    private static LoadedState deserialize(List<String> rawLines) throws IOException {
        if (rawLines.size() < 3) {
            throw new IOException("Invalid or truncated save file.");
        }
        String firstLine = rawLines.get(0);
        if (!HEADER.equals(firstLine) && !LEGACY_HEADER.equals(firstLine)) {
            throw new IOException("Unrecognized save file format.");
        }
        if (!FOOTER.equals(rawLines.get(rawLines.size() - 1))) {
            throw new IOException("Truncated or corrupted save file (missing end marker).");
        }

        Map<String, String> entries = new HashMap<>();
        for (int i = 1; i < rawLines.size() - 1; i++) {
            String line = rawLines.get(i);
            if (line.isBlank()) {
                continue;
            }
            int eq = line.indexOf('=');
            if (eq <= 0) {
                throw new IOException("Malformed save entry at line " + (i + 1) + ".");
            }
            String key = line.substring(0, eq).trim();
            String value = line.substring(eq + 1).trim();
            if (entries.put(key, value) != null) {
                throw new IOException("Duplicate save entry '" + key + "'.");
            }
        }

        long worldSeed = parseLong(requireEntry(entries, "worldSeed"), "worldSeed");
        // Build map WITHOUT randomizing items, then restore exact saved item placements idempotently
        StationMap loadedMap = new StationMap(worldSeed, false);

        Map<String, Item> itemsById = loadedMap.getItemCatalog();
        Map<String, Problem> problemsById = loadedMap.getProblemCatalog();

        for (Location loc : loadedMap.getAllLocations()) {
            loc.clearItems();
            loc.setVisited(false);
        }
        for (Problem problem : problemsById.values()) {
            problem.setSolved(false);
        }

        Location currentLocation = parseCoordinate(requireEntry(entries, "current"), loadedMap, "current");
        int turns = parseNonNegativeInt(requireEntry(entries, "turns"), "turns");
        boolean victory = parseStrictBoolean(requireEntry(entries, "victory"), "victory");
        boolean defeat = parseStrictBoolean(requireEntry(entries, "defeat"), "defeat");

        String visitedValue = requireEntry(entries, "visited");
        if (!visitedValue.isEmpty()) {
            for (String coord : visitedValue.split(";")) {
                Location loc = parseCoordinate(coord, loadedMap, "visited");
                loc.setVisited(true);
            }
        }
        if (!currentLocation.isVisited()) {
            throw new IOException("Inconsistent save data: current location is not marked visited.");
        }

        Set<String> assignedItemIds = new HashSet<>();
        List<Item> loadedInventory = new ArrayList<>();
        String inventoryValue = entries.getOrDefault("inventory", "");
        if (!inventoryValue.isEmpty()) {
            for (String itemId : inventoryValue.split(",")) {
                Item item = resolveUniqueItem(itemId, itemsById, assignedItemIds);
                loadedInventory.add(item);
            }
        }

        Player player = new Player();
        player.setHp(parseNonNegativeInt(requireEntry(entries, "playerHp"), "playerHp"));
        player.setDefending(parseStrictBoolean(requireEntry(entries, "playerDefending"), "playerDefending"));
        player.setBleedTurns(parseNonNegativeInt(requireEntry(entries, "playerBleed"), "playerBleed"));

        String weaponId = entries.getOrDefault("equippedWeapon", "");
        if (!weaponId.isEmpty()) {
            Item weapon = findInInventory(loadedInventory, weaponId);
            if (weapon == null || weapon.getType() != Item.ItemType.WEAPON) {
                throw new IOException("Equipped weapon '" + weaponId + "' is not a valid weapon in inventory.");
            }
            player.setEquippedWeapon(weapon);
        }

        String armorId = entries.getOrDefault("equippedArmor", "");
        if (!armorId.isEmpty()) {
            Item armor = findInInventory(loadedInventory, armorId);
            if (armor == null || armor.getType() != Item.ItemType.ARMOR) {
                throw new IOException("Equipped armor '" + armorId + "' is not valid armor in inventory.");
            }
            player.setEquippedArmor(armor);
        }

        String stalkerCoord = entries.getOrDefault("stalkerLocation", "");
        Location stalkerLoc = stalkerCoord.isEmpty()
                ? loadedMap.getStartLocation()
                : parseCoordinate(stalkerCoord, loadedMap, "stalkerLocation");
        Creature stalker = new Creature(stalkerLoc);
        stalker.setAlive(parseStrictBoolean(requireEntry(entries, "stalkerAlive"), "stalkerAlive"));
        if (stalker.isAlive()) {
            stalker.setHp(parseNonNegativeInt(requireEntry(entries, "stalkerHp"), "stalkerHp"));
        }
        stalker.setStunnedTurns(parseNonNegativeInt(requireEntry(entries, "stalkerStunned"), "stalkerStunned"));
        stalker.setBlindedTurns(parseNonNegativeInt(requireEntry(entries, "stalkerBlinded"), "stalkerBlinded"));
        stalker.setPounceCooldown(parseNonNegativeInt(requireEntry(entries, "stalkerPounceCd"), "stalkerPounceCd"));
        stalker.setStalkCounter(parseNonNegativeInt(requireEntry(entries, "stalkerCounter"), "stalkerCounter"));

        CombatManager combat = new CombatManager();
        combat.setInCombat(parseStrictBoolean(requireEntry(entries, "inCombat"), "inCombat"));
        combat.setRound(parseNonNegativeInt(requireEntry(entries, "combatRound"), "combatRound"));
        combat.setPlayerTurn(parseStrictBoolean(requireEntry(entries, "combatPlayerTurn"), "combatPlayerTurn"));

        String solvedValue = entries.getOrDefault("solved", "");
        if (!solvedValue.isEmpty()) {
            for (String problemId : solvedValue.split(",")) {
                String trimmedId = problemId.trim();
                Problem problem = problemsById.get(trimmedId);
                if (problem == null) {
                    throw new IOException("Unknown problem ID in save file: '" + trimmedId + "'.");
                }
                problem.setSolved(true);
            }
        }

        for (Map.Entry<String, String> entry : entries.entrySet()) {
            String key = entry.getKey();
            if (isStandardKey(key)) {
                continue;
            }
            if (!key.startsWith("room.")) {
                throw new IOException("Unknown save entry '" + key + "'.");
            }
            Location room = parseRoomKey(key, loadedMap);
            String value = entry.getValue();
            if (!value.isEmpty()) {
                for (String itemId : value.split(",")) {
                    Item item = resolveUniqueItem(itemId, itemsById, assignedItemIds);
                    room.addItem(item);
                }
            }
        }

        int visitedCount = 0;
        for (Location loc : loadedMap.getAllLocations()) {
            if (loc.isVisited()) {
                visitedCount++;
            }
        }

        return new LoadedState(
                loadedMap, currentLocation, loadedInventory, player, stalker, combat,
                turns, visitedCount, victory, defeat);
    }

    private static boolean isStandardKey(String key) {
        return switch (key) {
            case "worldSeed", "current", "turns", "victory", "defeat",
                    "playerHp", "playerDefending", "playerBleed", "equippedWeapon", "equippedArmor",
                    "stalkerLocation", "stalkerHp", "stalkerAlive", "stalkerStunned", "stalkerBlinded",
                    "stalkerPounceCd", "stalkerCounter",
                    "inCombat", "combatRound", "combatPlayerTurn",
                    "visited", "inventory", "solved" -> true;
            default -> false;
        };
    }

    private static Item findInInventory(List<Item> inventory, String id) {
        for (Item item : inventory) {
            if (item.getId().equals(id)) {
                return item;
            }
        }
        return null;
    }

    private static String requireEntry(Map<String, String> entries, String key) throws IOException {
        String value = entries.get(key);
        if (value == null) {
            throw new IOException("Incomplete save file: missing '" + key + "'.");
        }
        return value;
    }

    private static Location parseCoordinate(String value, StationMap map, String fieldName) throws IOException {
        String[] parts = value.trim().split(",");
        if (parts.length != 2) {
            throw new IOException("Invalid coordinates for '" + fieldName + "': '" + value + "'.");
        }
        int row = parseInt(parts[0].trim(), fieldName);
        int col = parseInt(parts[1].trim(), fieldName);
        Location loc = map.getLocation(row, col);
        if (loc == null) {
            throw new IOException("Out-of-bounds or void coordinates for '" + fieldName + "': '" + value + "'.");
        }
        return loc;
    }

    private static Location parseRoomKey(String key, StationMap map) throws IOException {
        String[] parts = key.split("\\.");
        if (parts.length != 3) {
            throw new IOException("Invalid room key '" + key + "'.");
        }
        int row = parseInt(parts[1], key);
        int col = parseInt(parts[2], key);
        Location loc = map.getLocation(row, col);
        if (loc == null) {
            throw new IOException("Out-of-bounds or void room key '" + key + "'.");
        }
        return loc;
    }

    private static Item resolveUniqueItem(
            String rawId,
            Map<String, Item> itemsById,
            Set<String> assignedItemIds) throws IOException {
        String id = rawId.trim();
        Item item = itemsById.get(id);
        if (item == null) {
            throw new IOException("Unknown item ID in save file: '" + id + "'.");
        }
        if (!assignedItemIds.add(id)) {
            throw new IOException("Duplicate item ID in save file: '" + id + "'.");
        }
        return item;
    }

    private static int parseNonNegativeInt(String value, String fieldName) throws IOException {
        int parsed = parseInt(value, fieldName);
        if (parsed < 0) {
            throw new IOException("Negative value for '" + fieldName + "': " + parsed);
        }
        return parsed;
    }

    private static int parseInt(String value, String fieldName) throws IOException {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IOException("Invalid integer for '" + fieldName + "': '" + value + "'.", e);
        }
    }

    private static long parseLong(String value, String fieldName) throws IOException {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new IOException("Invalid long for '" + fieldName + "': '" + value + "'.", e);
        }
    }

    private static boolean parseStrictBoolean(String value, String fieldName) throws IOException {
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        throw new IOException("Invalid boolean for '" + fieldName + "': '" + value + "'.");
    }
}
