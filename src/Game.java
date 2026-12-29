import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Game {
    private static final Direction[] DISPLAY_ORDER = {
        Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
    };

    private StationMap map;
    private final List<Item> inventory;
    private Player player;
    private Creature stalker;
    private CombatManager combat;
    private final Dice dice;
    private final Scanner scanner;
    private final PrintStream out;

    private Location currentLocation;
    private int turns;
    private int visitedCount;
    private boolean running;
    private boolean victory;
    private boolean defeat;

    public Game() {
        this(System.in, System.out);
    }

    public Game(InputStream in, PrintStream out) {
        this(in, out, new Random().nextLong());
    }

    public Game(InputStream in, PrintStream out, long seed) {
        this.map = new StationMap(seed);
        this.map.verifyIntegrity();
        this.inventory = new ArrayList<>();
        this.player = new Player();
        this.dice = new Dice(seed ^ 0x5EEDBEEFL);
        this.stalker = new Creature(map.pickInitialStalkerLocation(new Random(seed ^ 0x9E3779B97F4A7C15L)));
        this.combat = new CombatManager();
        this.scanner = new Scanner(in);
        this.out = out;
        this.currentLocation = map.getStartLocation();
        this.currentLocation.markVisited();
        this.visitedCount = 1;
        this.turns = 0;
        this.running = true;
        this.victory = false;
        this.defeat = false;
    }

    public boolean isVictory() {
        return victory;
    }

    public boolean isDefeat() {
        return defeat;
    }

    public boolean isRunning() {
        return running;
    }

    public Location getCurrentLocation() {
        return currentLocation;
    }

    public int getVisitedCount() {
        return visitedCount;
    }

    public int getTurns() {
        return turns;
    }

    public StationMap getMap() {
        return map;
    }

    public List<Item> getInventory() {
        return inventory;
    }

    public Player getPlayer() {
        return player;
    }

    public Creature getStalker() {
        return stalker;
    }

    public CombatManager getCombat() {
        return combat;
    }

    public void start() {
        printIntro();
        describeCurrentLocation();

        while (running) {
            out.print(combat.isInCombat() ? "\n[COMBAT]> " : "\n> ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                continue;
            }
            handleCommand(input);
        }
    }

    public void handleCommand(String rawInput) {
        String trimmed = rawInput.trim();
        String[] rawParts = trimmed.split("\\s+", 2);
        String verb = rawParts[0].toLowerCase();
        String rawArg = rawParts.length > 1 ? rawParts[1].trim() : "";
        String arg = rawArg.toLowerCase();
        String lower = trimmed.toLowerCase();

        // Allow save/load/help/quit/status/inv anytime
        switch (verb) {
            case "save" -> {
                handleSave(rawArg);
                return;
            }
            case "load" -> {
                handleLoad(rawArg);
                return;
            }
            case "help", "?" -> {
                printHelp();
                return;
            }
            case "inventory", "inv", "i" -> {
                handleInventory();
                return;
            }
            case "status", "stats", "hp" -> {
                handleStatus();
                return;
            }
            case "examine", "inspect", "x" -> {
                handleExamine(arg);
                return;
            }
            case "quit", "exit", "q" -> {
                out.println("\nYou power down your suit display and surrender to the dark.");
                running = false;
                return;
            }
            default -> {}
        }

        if (combat.isInCombat()) {
            handleCombatCommand(verb, arg, rawInput);
            return;
        }

        // Allow "go n" / "move east"
        if ((verb.equals("go") || verb.equals("move") || verb.equals("walk")) && !arg.isEmpty()) {
            Direction dir = Direction.fromInput(arg);
            if (dir != null) {
                move(dir);
            } else {
                out.println("Invalid direction. Valid directions are N, S, W, and E.");
            }
            return;
        }

        // Direct N / S / W / E movement
        Direction directDir = Direction.fromInput(lower);
        if (directDir != null) {
            move(directDir);
            return;
        }

        switch (verb) {
            case "look", "l" -> describeCurrentLocation();
            case "take", "get", "grab", "pickup" -> handleTake(arg);
            case "use" -> handleUse(arg);
            case "equip", "wear", "wield" -> handleEquip(arg);
            case "heal" -> handleHealShortcut();
            case "map", "m" -> handleMap();
            case "scan" -> handleScan();
            case "wait", "rest", "listen" -> handleWait();
            case "attack", "a", "fight", "hit", "strike" -> handleEngageStalker();
            case "defend", "d", "dodge", "brace", "flee", "run", "retreat" ->
                    out.println("You are not currently in combat.");
            default -> out.println("Unknown command '" + rawInput + "'. Type 'help' for a list of commands.");
        }
    }

    private void handleCombatCommand(String verb, String arg, String rawInput) {
        switch (verb) {
            case "attack", "a", "fight", "hit", "strike" -> {
                combat.playerAttack(player, stalker, dice, out);
                turns++;
                checkDefeat();
            }
            case "defend", "d", "dodge", "brace" -> {
                combat.playerDefend(player, stalker, dice, out);
                turns++;
                checkDefeat();
            }
            case "use" -> {
                if (arg.isEmpty()) {
                    out.println("Use what in combat? (e.g. med-gel, nano-stim, cryo grenade, arc flash flare)");
                    return;
                }
                Item item = findInventoryItem(arg);
                if (item == null) {
                    out.println("You are not carrying '" + arg + "'.");
                    return;
                }
                if (combat.playerUseCombatItem(item, inventory, player, stalker, dice, out)) {
                    turns++;
                    checkDefeat();
                }
            }
            case "heal" -> {
                Item healer = findFirstHealingItem();
                if (healer == null) {
                    out.println("You have no med-gel or nano-stims left!");
                    return;
                }
                if (combat.playerUseCombatItem(healer, inventory, player, stalker, dice, out)) {
                    turns++;
                    checkDefeat();
                }
            }
            case "equip", "wear", "wield" -> {
                if (arg.isEmpty()) {
                    out.println("Equip what? Specify a weapon or armor from your inventory.");
                    return;
                }
                Item item = findInventoryItem(arg);
                if (item == null) {
                    out.println("You are not carrying '" + arg + "'.");
                    return;
                }
                if (item.getType() != Item.ItemType.WEAPON && item.getType() != Item.ItemType.ARMOR) {
                    out.println(item.getName() + " cannot be equipped.");
                    return;
                }
                if (combat.playerUseCombatItem(item, inventory, player, stalker, dice, out)) {
                    turns++;
                    checkDefeat();
                }
            }
            case "flee", "run", "retreat", "escape" -> {
                Location escapedTo = combat.playerAttemptFlee(currentLocation, player, stalker, dice, out);
                turns++;
                if (escapedTo != null) {
                    currentLocation = escapedTo;
                    if (!currentLocation.isVisited()) {
                        currentLocation.markVisited();
                        visitedCount++;
                    }
                    describeCurrentLocation();
                } else {
                    checkDefeat();
                }
            }
            case "look", "l" -> combat.printCombatHud(player, stalker, out);
            case "n", "north", "s", "south", "e", "east", "w", "west", "go", "move", "walk" ->
                    out.println("Specimen X-9 blocks the deck! Fight ('attack'), 'defend', 'use <item>', or 'flee'!");
            default -> out.println("Unknown combat command '" + rawInput + "'. Actions: attack (a), defend (d), use <item>, flee (f), status, inv.");
        }
    }

    private void printIntro() {
        out.println("=================================================================");
        out.println("                STATION VESPER-9: BIGGER ADVENTURE");
        out.println("=================================================================");
        out.println("You wake gasping in freezing darkness as red emergency strobes");
        out.println("flash across frosted cryo-glass. The deck shudders beneath you.");
        out.println("Orbital alarms whisper through dead vents—Vesper-9 is sinking");
        out.println("into the gas giant below across 150 battered sectors, and");
        out.println("Specimen X-9 is hunting through the dark corridors.");
        out.println("Find the key systems, survive the Stalker, and reach the Escape Pod.");
        out.println();
        out.println("Type 'help' for commands. Valid directions: N, S, W, E.");
        out.println("=================================================================");
    }

    private void move(Direction dir) {
        Location next = currentLocation.getExit(dir);
        if (next == null) {
            out.println("A solid reinforced bulkhead blocks your path to the " + dir.getDisplayName() + ".");
            return;
        }

        if (currentLocation.isDirectionBlocked(dir)) {
            out.println(currentLocation.getProblem().getBlockedMoveMessage());
            return;
        }

        turns++;
        currentLocation = next;
        if (!currentLocation.isVisited()) {
            currentLocation.markVisited();
            visitedCount++;
        }
        describeCurrentLocation();

        if (checkStalkerEncounter()) {
            return;
        }
        advanceWorldTurn();
    }

    private void describeCurrentLocation() {
        out.println();
        out.printf("[%s] (Sector %d-%d) | HP %d/%d | AC %d%n",
                currentLocation.getName().toUpperCase(),
                currentLocation.getRow(),
                currentLocation.getCol(),
                player.getHp(),
                player.getMaxHp(),
                player.getBaseArmorClass());
        out.println(currentLocation.getDescription());

        Problem problem = currentLocation.getProblem();
        if (problem != null && !problem.isSolved()) {
            out.println("HAZARD/LOCK: " + problem.getObstacleNotice());
        }

        if (stalker.isAlive() && stalker.getCurrentLocation() == currentLocation) {
            out.println("DANGER: Specimen X-9 (The Stalker) is right here in this sector!");
        }

        if (!currentLocation.getItems().isEmpty()) {
            out.print("Visible items: ");
            List<Item> roomItems = currentLocation.getItems();
            for (int i = 0; i < roomItems.size(); i++) {
                if (i > 0) {
                    out.print(", ");
                }
                out.print(roomItems.get(i).getName());
            }
            out.println();
        }

        out.print("Exits: ");
        List<String> exitLabels = new ArrayList<>();
        for (Direction dir : DISPLAY_ORDER) {
            if (currentLocation.getExit(dir) != null) {
                if (currentLocation.isDirectionBlocked(dir)) {
                    exitLabels.add(dir.getCode() + " [LOCKED]");
                } else {
                    exitLabels.add(dir.getCode());
                }
            }
        }
        out.println(String.join(", ", exitLabels));
    }

    private void handleTake(String query) {
        List<Item> roomItems = currentLocation.getItems();
        if (roomItems.isEmpty()) {
            out.println("There is nothing useful to take here.");
            return;
        }

        Item target;
        if (query.isEmpty()) {
            if (roomItems.size() == 1) {
                target = roomItems.get(0);
            } else {
                out.println("Take what? Specify an item name.");
                return;
            }
        } else {
            target = currentLocation.findItem(query);
        }

        if (target == null) {
            out.println("You don't see '" + query + "' here.");
            return;
        }

        currentLocation.removeItem(target);
        inventory.add(target);
        turns++;
        out.println("Picked up: " + target.getName() + ".");
        out.println("  " + target.getDescription());

        if (target.getType() == Item.ItemType.WEAPON && player.getEquippedWeapon() == null) {
            player.setEquippedWeapon(target);
            out.println("  (Equipped automatically as your active weapon.)");
        } else if (target.getType() == Item.ItemType.ARMOR && player.getEquippedArmor() == null) {
            player.setEquippedArmor(target);
            out.println("  (Equipped automatically — AC is now " + player.getBaseArmorClass() + ".)");
        }

        advanceWorldTurn();
    }

    private void handleUse(String query) {
        if (inventory.isEmpty()) {
            out.println("Your inventory is empty.");
            return;
        }
        if (query.isEmpty()) {
            out.println("Use what? Specify an item from your inventory (type 'inventory' to check).");
            return;
        }

        Item item = findInventoryItem(query);
        if (item == null) {
            out.println("You are not carrying '" + query + "'.");
            return;
        }

        if (item.getType() == Item.ItemType.HEAL) {
            Dice.RollDetail healRoll = dice.roll(item.getDiceCount(), item.getDiceSides(), item.getFlatBonus());
            int healed = player.heal(healRoll.total());
            inventory.remove(item);
            turns++;
            out.printf("You use the %s! [Heal: %s -> +%d HP (%d/%d HP)]%n",
                    item.getName(), healRoll.describe(), healed, player.getHp(), player.getMaxHp());
            advanceWorldTurn();
            return;
        }

        if (item.getType() == Item.ItemType.WEAPON || item.getType() == Item.ItemType.ARMOR) {
            equipItem(item);
            return;
        }

        if (item.getType() == Item.ItemType.SCANNER) {
            handleScan();
            return;
        }

        if (item.getType() == Item.ItemType.COMBAT_UTILITY) {
            out.println("Save the " + item.getName() + " for combat against Specimen X-9!");
            return;
        }

        Problem problem = currentLocation.getProblem();
        if (problem == null) {
            out.println("There is nothing here to use the " + item.getName() + " on.");
            return;
        }

        if (problem.isSolved()) {
            out.println("That obstacle here has already been resolved.");
            return;
        }

        if (!problem.getRequiredItemId().equals(item.getId())) {
            out.println("The " + item.getName() + " won't solve the problem here.");
            return;
        }

        turns++;
        problem.markSolved();
        if (item.isConsumedOnUse()) {
            inventory.remove(item);
        }

        out.println(problem.getSolvedMessage());

        if (problem.isFinalGoal()) {
            victory = true;
            running = false;
            printVictory();
            return;
        }

        advanceWorldTurn();
    }

    private void handleEquip(String query) {
        if (query.isEmpty()) {
            out.println("Equip what? Specify a weapon or armor from your inventory.");
            return;
        }
        Item item = findInventoryItem(query);
        if (item == null) {
            out.println("You are not carrying '" + query + "'.");
            return;
        }
        equipItem(item);
    }

    private void equipItem(Item item) {
        if (item.getType() == Item.ItemType.WEAPON) {
            player.setEquippedWeapon(item);
            out.println("Equipped weapon: " + player.getWeaponLabel());
        } else if (item.getType() == Item.ItemType.ARMOR) {
            player.setEquippedArmor(item);
            out.println("Equipped armor: " + player.getArmorLabel());
        } else {
            out.println(item.getName() + " cannot be equipped.");
        }
    }

    private void handleHealShortcut() {
        Item healer = findFirstHealingItem();
        if (healer == null) {
            out.println("You have no med-gel or nano-stims in your pack.");
            return;
        }
        handleUse(healer.getName());
    }

    private void handleEngageStalker() {
        if (!stalker.isAlive()) {
            out.println("Specimen X-9 is already dead. Nothing left here to fight.");
            return;
        }
        if (stalker.getCurrentLocation() == currentLocation) {
            combat.startCombat(player, stalker, hasScanner(), dice, out);
            checkDefeat();
        } else {
            out.println("The Stalker is not in this sector. Listen for its movements or use 'scan'.");
        }
    }

    private void handleWait() {
        turns++;
        out.println("You hold still in the dark, regulating your suit breath and listening...");
        advanceWorldTurn();
    }

    private void handleScan() {
        if (!stalker.isAlive()) {
            out.println("Motion Tracker: Zero hostile biosigns remaining aboard Vesper-9.");
            return;
        }
        int openDist = Creature.shortestOpenDistance(currentLocation, stalker.getCurrentLocation());
        int manhattan = Math.abs(currentLocation.getRow() - stalker.getCurrentLocation().getRow())
                + Math.abs(currentLocation.getCol() - stalker.getCurrentLocation().getCol());
        if (hasScanner()) {
            Location sLoc = stalker.getCurrentLocation();
            String ns = sLoc.getRow() < currentLocation.getRow() ? "North"
                    : (sLoc.getRow() > currentLocation.getRow() ? "South" : "");
            String ew = sLoc.getCol() < currentLocation.getCol() ? "West"
                    : (sLoc.getCol() > currentLocation.getCol() ? "East" : "");
            String bearing = (ns + " " + ew).trim();
            if (bearing.isEmpty()) {
                bearing = "HERE";
            }
            out.printf("Motion Tracker Ping: Specimen X-9 at Sector %d-%d (%s), corridor distance: %s (grid %d).%n",
                    sLoc.getRow(), sLoc.getCol(), bearing,
                    openDist >= 0 ? openDist + " steps" : "behind locked bulkhead",
                    manhattan);
        } else {
            out.println("You have no motion tracker. Straining your ears:");
            printProximityCue();
        }
    }

    private void handleStatus() {
        out.println();
        out.println("--- SURVIVOR STATUS ---");
        out.printf("  HP:       %d / %d%n", player.getHp(), player.getMaxHp());
        out.printf("  AC:       %d%n", player.getEffectiveArmorClass());
        out.printf("  Weapon:   %s%n", player.getWeaponLabel());
        out.printf("  Armor:    %s%n", player.getArmorLabel());
        out.printf("  Explored: %d / %d sectors (%d%%)%n",
                visitedCount, StationMap.TOTAL_ROOMS,
                (int) Math.round(visitedCount * 100.0 / StationMap.TOTAL_ROOMS));
        out.printf("  Turns:    %d%n", turns);
        if (stalker.isAlive()) {
            out.printf("  Threat:   %s (%d/%d HP, AC %d)%n",
                    stalker.getName(), stalker.getHp(), stalker.getMaxHp(), stalker.getArmorClass());
        } else {
            out.println("  Threat:   Specimen X-9 SLAIN");
        }
    }

    private void handleExamine(String query) {
        if (query.isEmpty()) {
            describeCurrentLocation();
            return;
        }

        Item invItem = findInventoryItem(query);
        if (invItem != null) {
            out.println(invItem.getName() + ": " + invItem.getDescription());
            return;
        }

        Item roomItem = currentLocation.findItem(query);
        if (roomItem != null) {
            out.println(roomItem.getName() + ": " + roomItem.getDescription());
            return;
        }

        out.println("You don't see '" + query + "' here or in your pack.");
    }

    private void handleInventory() {
        if (inventory.isEmpty()) {
            out.println("You are carrying nothing.");
            return;
        }
        out.println("Inventory (" + inventory.size() + "):");
        for (Item item : inventory) {
            String tag = "";
            if (item == player.getEquippedWeapon() || item == player.getEquippedArmor()) {
                tag = " [EQUIPPED]";
            }
            out.println("  - " + item.getName() + tag + ": " + item.getDescription());
        }
    }

    private void handleMap() {
        boolean showStalker = stalker.isAlive() && hasScanner();
        out.print(map.renderFogOfWarMap(currentLocation, stalker.getCurrentLocation(), showStalker));
        int exploredPercent = (int) Math.round(visitedCount * 100.0 / StationMap.TOTAL_ROOMS);
        out.printf("Explored: %d / %d sectors (%d%%)%n",
                visitedCount, StationMap.TOTAL_ROOMS, exploredPercent);
    }

    private void handleSave(String pathArg) {
        try {
            Path path = SaveManager.resolveSavePath(pathArg);
            SaveManager.save(path, map, currentLocation, inventory, player, stalker, combat, turns, victory, defeat);
            out.println("Game saved to " + path + ".");
        } catch (IllegalArgumentException | IOException e) {
            out.println("Failed to save game: " + e.getMessage());
        }
    }

    private void handleLoad(String pathArg) {
        try {
            Path path = SaveManager.resolveSavePath(pathArg);
            SaveManager.LoadedState loaded = SaveManager.load(path);
            this.map = loaded.map();
            this.currentLocation = loaded.currentLocation();
            this.inventory.clear();
            this.inventory.addAll(loaded.inventory());
            this.player = loaded.player();
            this.stalker = loaded.stalker();
            this.combat = loaded.combat();
            this.turns = loaded.turns();
            this.visitedCount = loaded.visitedCount();
            this.victory = loaded.victory();
            this.defeat = loaded.defeat();

            out.println("Game loaded from " + path + ".");
            if (this.victory) {
                this.running = false;
                printVictory();
            } else if (this.defeat) {
                this.running = false;
                printDefeat();
            } else if (this.combat.isInCombat()) {
                this.running = true;
                combat.printCombatHud(player, stalker, out);
            } else {
                this.running = true;
                describeCurrentLocation();
            }
        } catch (IllegalArgumentException | IOException e) {
            out.println("Failed to load game: " + e.getMessage());
        }
    }

    private void advanceWorldTurn() {
        if (!running || victory || defeat || !stalker.isAlive() || combat.isInCombat()) {
            return;
        }
        stalker.stalkStep(currentLocation, dice);
        if (!checkStalkerEncounter()) {
            printProximityCue();
        }
    }

    private boolean checkStalkerEncounter() {
        if (stalker.isAlive() && stalker.getCurrentLocation() == currentLocation && !combat.isInCombat()) {
            combat.startCombat(player, stalker, hasScanner(), dice, out);
            checkDefeat();
            return true;
        }
        return false;
    }

    private void printProximityCue() {
        if (!stalker.isAlive()) {
            return;
        }
        int dist = Creature.shortestOpenDistance(currentLocation, stalker.getCurrentLocation());
        if (dist == 1) {
            out.println("PROXIMITY ALERT: Heavy claws scrape against the deck just beyond an adjacent doorway!");
        } else if (dist == 2 || dist == 3) {
            out.println("Sound in the dark: Ragged, wet breathing echoes through nearby ventilation ducts.");
        } else if (dist >= 4 && dist <= 5 && hasScanner()) {
            out.println("Motion Tracker: Faint movement ping within " + dist + " sectors.");
        }
    }

    private void checkDefeat() {
        if (!player.isAlive()) {
            defeat = true;
            running = false;
            combat.setInCombat(false);
            printDefeat();
        }
    }

    private void printHelp() {
        out.println();
        out.println("Exploration Commands:");
        out.println("  N / S / W / E     - Move North, South, West, or East (north/south/west/east also work)");
        out.println("  look (l)          - Inspect your current sector and exits");
        out.println("  take <item>       - Pick up an item in the current sector");
        out.println("  use <item>        - Use a carried item on a lock, or heal/equip");
        out.println("  equip <item>      - Equip a weapon or armor from your inventory");
        out.println("  heal              - Quickly inject a med-gel or nano-stim");
        out.println("  examine <item>    - Read details about an item");
        out.println("  inventory (i)     - List carried items");
        out.println("  status (stats)    - Show HP, AC, equipped gear, and Stalker status");
        out.println("  scan              - Check Stalker proximity (precise with Motion Tracker)");
        out.println("  wait              - Hold still for one turn and listen");
        out.println("  map (m)           - Show the 150-sector irregular station map");
        out.println("  save [file]       - Save your current progress (default: " + SaveManager.DEFAULT_SAVE_FILE + ")");
        out.println("  load [file]       - Load a previously saved adventure");
        out.println("  help (?)          - Show this command list");
        out.println("  quit (q)          - Exit the game");
        out.println();
        out.println("Turn-Based Combat Commands:");
        out.println("  attack (a)        - Roll d20 + attack bonus vs Stalker AC (Nat 20 = Crit!)");
        out.println("  defend (d)        - Brace for +3 AC & impose Disadvantage on Stalker attacks");
        out.println("  use <item>        - Inject healing, throw cryo grenade, or pop arc flash flare");
        out.println("  flee (f)          - Roll Escape (DC 12) to slip to an adjacent sector");
    }

    private void printVictory() {
        out.println();
        out.println("=================================================================");
        out.println("                     ESCAPE POD LAUNCHED");
        out.println("=================================================================");
        out.println("Explosive bolts shear away. Thrusters roar to life, throwing");
        out.println("you back into the harness as Vesper-9 shrinks into the fiery");
        out.println("amber haze of the gas giant below.");
        if (stalker.isAlive()) {
            out.println("Somewhere inside those 150 darkening sectors, Specimen X-9");
            out.println("burns with the falling station.");
        } else {
            out.println("With Specimen X-9 already slain in the dark, you leave");
            out.println("nothing alive aboard the dying hull.");
        }
        out.println();
        out.printf("You escaped in %d actions, exploring %d of %d sectors.%n",
                turns, visitedCount, StationMap.TOTAL_ROOMS);
        out.println("=================================================================");
    }

    private void printDefeat() {
        out.println();
        out.println("=================================================================");
        out.println("                  YOU FELL ABOARD VESPER-9");
        out.println("=================================================================");
        out.println("Your suit telemetry flatlines as Specimen X-9 drags you into");
        out.println("the freezing dark. Minutes later, Station Vesper-9 plunges");
        out.println("into the crushing amber clouds below.");
        out.println();
        out.printf("Survived %d actions across %d of %d sectors.%n",
                turns, visitedCount, StationMap.TOTAL_ROOMS);
        out.println("=================================================================");
    }

    private Item findInventoryItem(String query) {
        for (Item item : inventory) {
            if (item.matches(query)) {
                return item;
            }
        }
        return null;
    }

    private Item findFirstHealingItem() {
        for (Item item : inventory) {
            if (item.getType() == Item.ItemType.HEAL) {
                return item;
            }
        }
        return null;
    }

    private boolean hasScanner() {
        for (Item item : inventory) {
            if (item.getType() == Item.ItemType.SCANNER) {
                return true;
            }
        }
        return false;
    }
}
