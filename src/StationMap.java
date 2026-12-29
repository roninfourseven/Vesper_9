import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

/**
 * Irregular 150-room non-square station layout for Station Vesper-9.
 * Every fresh adventure randomizes item placement within guaranteed-solvable regions,
 * while SaveManager restores exact item placements idempotently.
 */
public class StationMap {
    public static final int ROWS = StationBlueprints.ROWS;
    public static final int COLS = StationBlueprints.COLS;
    public static final int TOTAL_ROOMS = StationBlueprints.TOTAL_ROOMS;

    private final long worldSeed;
    private final Location[][] grid;
    private final List<Location> allLocations;
    private final Location startLocation;
    private final Map<String, Item> itemCatalog;
    private final Map<String, Problem> problemCatalog;

    public StationMap() {
        this(new Random().nextLong(), true);
    }

    public StationMap(long worldSeed) {
        this(worldSeed, true);
    }

    public StationMap(long worldSeed, boolean placeRandomItems) {
        this.worldSeed = worldSeed;
        this.grid = new Location[ROWS][COLS];
        this.allLocations = new ArrayList<>(TOTAL_ROOMS);
        this.itemCatalog = buildItemCatalog();
        this.problemCatalog = new LinkedHashMap<>();

        buildLocations();
        connectLocations();
        placeProblems();

        this.startLocation = grid[0][0];
        if (placeRandomItems) {
            placeItemsRandomly(new Random(worldSeed));
        }
    }

    public long getWorldSeed() {
        return worldSeed;
    }

    public Location getStartLocation() {
        return startLocation;
    }

    public List<Location> getAllLocations() {
        return Collections.unmodifiableList(allLocations);
    }

    public Map<String, Item> getItemCatalog() {
        return Collections.unmodifiableMap(itemCatalog);
    }

    public Map<String, Problem> getProblemCatalog() {
        return Collections.unmodifiableMap(problemCatalog);
    }

    public Location getLocation(int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) {
            return null;
        }
        return grid[row][col];
    }

    private void buildLocations() {
        List<StationBlueprints.RoomDef> defs = StationBlueprints.buildRoomDefinitions();
        for (StationBlueprints.RoomDef def : defs) {
            if (grid[def.row()][def.col()] != null) {
                throw new IllegalStateException("Duplicate room at (" + def.row() + "," + def.col() + ")");
            }
            Location loc = new Location(def.row(), def.col(), def.name(), def.description());
            loc.setRegionId(def.regionId());
            grid[def.row()][def.col()] = loc;
            allLocations.add(loc);
        }
        if (allLocations.size() != TOTAL_ROOMS) {
            throw new IllegalStateException("Expected " + TOTAL_ROOMS + " rooms, built " + allLocations.size());
        }
    }

    private void connectLocations() {
        // Intentional interior partition bulkheads (keep exploration interesting while preserving full connectivity)
        Set<String> omittedInternalEdges = Set.of(
                edgeKey(0, 1, 1, 1),
                edgeKey(0, 2, 1, 2),
                edgeKey(1, 0, 1, 1),
                edgeKey(1, 3, 2, 3),
                edgeKey(2, 1, 2, 2),
                edgeKey(3, 3, 4, 3),
                edgeKey(3, 6, 4, 6),
                edgeKey(3, 11, 4, 11),
                edgeKey(4, 4, 5, 4),
                edgeKey(4, 9, 5, 9),
                edgeKey(5, 6, 6, 6),
                edgeKey(6, 7, 6, 8),
                edgeKey(7, 6, 8, 6),
                edgeKey(7, 8, 8, 8),
                edgeKey(8, 2, 9, 2),
                edgeKey(8, 12, 9, 12),
                edgeKey(9, 7, 10, 7),
                edgeKey(5, 1, 6, 1),
                edgeKey(5, 13, 6, 13),
                edgeKey(0, 13, 1, 13),
                edgeKey(10, 2, 11, 2),
                edgeKey(10, 12, 11, 12)
        );

        // Link orthogonal neighbors within the exact same region unless intentionally bulkheaded
        for (Location loc : allLocations) {
            int r = loc.getRow();
            int c = loc.getCol();
            Location east = getLocation(r, c + 1);
            if (east != null && east.getRegionId() == loc.getRegionId()
                    && !omittedInternalEdges.contains(edgeKey(r, c, r, c + 1))) {
                link(r, c, Direction.EAST, r, c + 1);
            }
            Location south = getLocation(r + 1, c);
            if (south != null && south.getRegionId() == loc.getRegionId()
                    && !omittedInternalEdges.contains(edgeKey(r, c, r + 1, c))) {
                link(r, c, Direction.SOUTH, r + 1, c);
            }
        }

        // Single-entry gated corridors bridging Region 0 -> 1..7 (zero bypasses)
        link(5, 4, Direction.WEST, 5, 3);     // Region 0 -> Region 1 (Armory Wing)
        link(5, 11, Direction.EAST, 5, 12);   // Region 0 -> Region 2 (Hydroponics Wing)
        link(2, 12, Direction.EAST, 2, 13);   // Region 0 -> Region 3 (Bio-Vault Wing)
        link(9, 4, Direction.SOUTH, 10, 4);   // Region 0 -> Region 4 (Reactor Core Wing)
        link(3, 8, Direction.NORTH, 2, 8);    // Region 0 -> Region 5 (Command Vault & AI Core)
        link(9, 11, Direction.SOUTH, 10, 11); // Region 0 -> Region 6 (Shuttle Hangar Wing)
        link(11, 14, Direction.EAST, 11, 15); // Region 6 -> Region 7 (Escape Pod Gantry)
    }

    private static String edgeKey(int r1, int c1, int r2, int c2) {
        if (r1 < r2 || (r1 == r2 && c1 <= c2)) {
            return r1 + "," + c1 + "-" + r2 + "," + c2;
        }
        return r2 + "," + c2 + "-" + r1 + "," + c1;
    }

    private void link(int r1, int c1, Direction dir, int r2, int c2) {
        Location a = grid[r1][c1];
        Location b = grid[r2][c2];
        if (a == null || b == null) {
            throw new IllegalStateException("Cannot link missing room (" + r1 + "," + c1 + ") -> (" + r2 + "," + c2 + ")");
        }
        if (a.getRow() + dir.getRowDelta() != r2 || a.getCol() + dir.getColDelta() != c2) {
            throw new IllegalStateException("Invalid grid connection direction between ("
                    + r1 + "," + c1 + ") and (" + r2 + "," + c2 + ")");
        }
        a.setExit(dir, b);
        b.setExit(dir.opposite(), a);
    }

    private void placeProblems() {
        registerProblem(5, 4, new Problem(
                "welded_bulkhead",
                "A heavy blast door to the West has been welded shut from this side.",
                "The western bulkhead into the Armory Wing is welded solid. You'll need a thermal cutter to breach it.",
                Direction.WEST,
                "plasma_cutter",
                "You fire up the plasma cutter and slice cleanly through the molten weld seams. The Armory Wing to the West crashes open—its fuel cell spent, the cutter dies in your hands.",
                false));

        registerProblem(5, 11, new Problem(
                "toxic_spores",
                "Dense, corrosive bio-spores billow from the Hydroponics seal to the East.",
                "Choking emerald spore clouds fill the Hydroponics Airlock to the East. Entering without filtration would burn your lungs.",
                Direction.EAST,
                "hazmat_filter",
                "You lock the hazmat respirator filter onto your suit collar and clear the airlock seals. Clean oxygen hisses inside—the Hydroponics Wing to the East is now passable.",
                false));

        registerProblem(2, 12, new Problem(
                "biometric_lock",
                "An armored Bio-Vault door to the East is locked behind a dead-red Level-4 biometric scanner.",
                "The Bio-Vault portal to the East is sealed tight. The scanner flashes: LEVEL-4 CLEARANCE REQUIRED.",
                Direction.EAST,
                "security_keycard",
                "You swipe the security keycard across the reader. Heavy pneumatic bolts retract with a chime—the Bio-Vault Wing to the East slides open.",
                false));

        registerProblem(9, 4, new Problem(
                "radiation_leak",
                "Lethal Cherenkov radiation floods the Reactor Core approach to the South.",
                "Your dosimeter screams as you near the southern doorway. Entering the Reactor Wing without radiation shielding would be fatal.",
                Direction.SOUTH,
                "rad_suit",
                "You seal yourself inside the lead-lined rad-suit and engage its scrubbers. Your visor dims against the blue glare—you can safely enter the Reactor Core Wing to the South.",
                false));

        registerProblem(3, 8, new Problem(
                "thermal_surge",
                "Superheated plasma vapor vents across the Vault Foyer bulkhead to the North.",
                "Blistering steam jets sear the northern archway into the Command Vault. Crossing unprepared would cook you alive.",
                Direction.NORTH,
                "cryo_coolant",
                "You rupture the cryo-coolant canister into the ruptured manifold. Flash-frost crystals seal the breach—the Command Vault & AI Core to the North is now safe to enter.",
                false));

        registerProblem(9, 11, new Problem(
                "unpowered_airlock",
                "The starboard blast door to the South has zero power; an empty fuse housing sits beside the panel.",
                "The heavy blast door to the Shuttle Hangar is locked dead with no power. An empty fuse housing gapes beside it.",
                Direction.SOUTH,
                "fuse_cell",
                "You jam the high-output fuse cell into the dead relay. Relays snap shut down the corridor and the massive Shuttle Hangar blast doors to the South groan open.",
                false));

        registerProblem(11, 14, new Problem(
                "gantry_seal",
                "A heavy armored gantry bulkhead to the East requires a physical flight-launch master key.",
                "The Escape Pod Gantry gate to the East is mechanically deadlocked. You'll need the Captain's launch key.",
                Direction.EAST,
                "launch_key",
                "You insert and turn the titanium launch master key. Green gantry chevrons flare to life—the Escape Pod Gantry to the East is unlocked!",
                false));

        registerProblem(12, 15, new Problem(
                "quarantine_lockdown",
                "The Escape Pod launch console flashes: QUARANTINE PROTOCOL ACTIVE — OVERRIDE CHIP REQUIRED TO LAUNCH.",
                null,
                null,
                "override_chip",
                "You slot the override chip into the launch console. Warning klaxons cut out as green telemetry floods the screen: QUARANTINE OVERRIDDEN — LAUNCH SEQUENCE ARMED.",
                true));
    }

    private void registerProblem(int row, int col, Problem problem) {
        grid[row][col].setProblem(problem);
        problemCatalog.put(problem.getId(), problem);
    }

    private Map<String, Item> buildItemCatalog() {
        Map<String, Item> catalog = new LinkedHashMap<>();

        // 8 Progression items
        addCatalog(catalog, new Item(
                "plasma_cutter", "plasma cutter",
                List.of("cutter", "plasma", "torch"),
                "An industrial thermal plasma cutter with enough charge for one heavy breach.",
                true));
        addCatalog(catalog, new Item(
                "hazmat_filter", "hazmat filter",
                List.of("filter", "respirator", "hazmat", "mask"),
                "A military-grade HEPA spore respirator cartridge compatible with EVA suits.",
                false));
        addCatalog(catalog, new Item(
                "security_keycard", "security keycard",
                List.of("keycard", "card", "key"),
                "A bloodstained Level-4 biometric security keycard belonging to the Chief of Security.",
                false));
        addCatalog(catalog, new Item(
                "rad_suit", "rad-suit",
                List.of("suit", "radsuit", "rad suit", "radiation suit"),
                "A lead-lined EVA radiation suit with sealed helmet and active air scrubbers.",
                false));
        addCatalog(catalog, new Item(
                "cryo_coolant", "cryo-coolant canister",
                List.of("coolant", "cryo canister", "canister"),
                "A pressurized liquid-nitrogen quenching cylinder capable of freezing superheated leaks.",
                true));
        addCatalog(catalog, new Item(
                "fuse_cell", "fuse cell",
                List.of("fuse", "cell", "battery", "power cell"),
                "A heavy-duty backup fusion cell pulsing with stored charge.",
                true));
        addCatalog(catalog, new Item(
                "launch_key", "launch master key",
                List.of("launch key", "master key", "titanium key"),
                "A heavy titanium physical override key assigned to the station commander.",
                true));
        addCatalog(catalog, new Item(
                "override_chip", "override chip",
                List.of("chip", "override", "nav chip", "module"),
                "A flight-deck navigation override chip salvaged from the wrecked shuttle's black box.",
                true));

        // 5 Weapons
        addCatalog(catalog, Item.weapon(
                "plasma_wrench", "heavy plasma wrench",
                List.of("wrench", "heavy wrench"),
                "A weighted engineering torque wrench with a crackling induction head (+4 to hit, 1d6+2 dmg).",
                4, 1, 6, 2));
        addCatalog(catalog, Item.weapon(
                "shock_baton", "security shock baton",
                List.of("baton", "shock baton", "stun baton"),
                "A high-voltage riot baton built for close-quarters suppression (+5 to hit, 1d8+2 dmg).",
                5, 1, 8, 2));
        addCatalog(catalog, Item.weapon(
                "vibro_blade", "combat vibro-blade",
                List.of("blade", "vibro blade", "knife", "sword"),
                "An ultrasonic boarding blade engineered to shear through composite armor (+6 to hit, 1d8+4 dmg).",
                6, 1, 8, 4));
        addCatalog(catalog, Item.weapon(
                "pulse_pistol", "security pulse pistol",
                List.of("pistol", "pulse pistol", "gun"),
                "A compact magnetic slug thrower standard among Vesper-9 officers (+6 to hit, 1d10+3 dmg).",
                6, 1, 10, 3));
        addCatalog(catalog, Item.weapon(
                "arc_rifle", "prototype arc rifle",
                List.of("rifle", "arc rifle", "arc"),
                "An experimental ionized-arc carbine from the inner science vaults (+7 to hit, 2d6+4 dmg).",
                7, 2, 6, 4));

        // 3 Armors
        addCatalog(catalog, Item.armor(
                "security_vest", "security ballistic vest",
                List.of("vest", "ballistic vest"),
                "Ceramic-weave torso plating worn by station patrol guards (+2 AC).",
                2));
        addCatalog(catalog, Item.armor(
                "hull_armor", "composite hull armor",
                List.of("hull armor", "composite armor", "armor"),
                "Rigid EVA reinforcement plates salvaged from heavy repair rigs (+3 AC).",
                3));
        addCatalog(catalog, Item.armor(
                "exo_rig", "tactical exo-rig",
                List.of("exo", "exo-rig", "exorig", "rig"),
                "Powered servo-plated combat harness providing full-body protection (+4 AC).",
                4));

        // 6 Healing items
        for (int i = 1; i <= 4; i++) {
            addCatalog(catalog, Item.healing(
                    "med_gel_" + i, "med-gel injector",
                    List.of("med-gel", "medgel", "gel", "medkit", "med"),
                    "A pressurized coagulant and pain-suppressant auto-injector (restores 2d6+4 HP).",
                    2, 6, 4));
        }
        for (int i = 1; i <= 2; i++) {
            addCatalog(catalog, Item.healing(
                    "nano_stim_" + i, "military nano-stim",
                    List.of("nano-stim", "nanostim", "stim", "stimpack"),
                    "Rapid cellular-repair nanite ampoule for critical trauma (restores 3d6+5 HP).",
                    3, 6, 5));
        }

        // 5 Combat tactical utilities + 1 Motion tracker
        for (int i = 1; i <= 3; i++) {
            addCatalog(catalog, Item.combatUtility(
                    "cryo_grenade_" + i, "cryo grenade",
                    List.of("cryo grenade", "grenade", "cryo"),
                    "Flash-freezing canister dealing 2d8+2 cold damage and stunning the target for 1 turn.",
                    2, 8, 2));
        }
        for (int i = 1; i <= 2; i++) {
            addCatalog(catalog, Item.combatUtility(
                    "emp_flare_" + i, "arc flash flare",
                    List.of("flare", "emp flare", "flash", "flashbang"),
                    "Blinding magnesium-arc flare that imposes Disadvantage on the Stalker for 2 turns.",
                    0, 0, 0));
        }
        addCatalog(catalog, Item.scanner(
                "motion_tracker", "motion tracker",
                List.of("tracker", "scanner", "sensor", "motion"),
                "Short-range acoustic motion sensor that reveals the Stalker's distance, direction, and map signature."));

        return catalog;
    }

    private static void addCatalog(Map<String, Item> catalog, Item item) {
        catalog.put(item.getId(), item);
    }

    private void placeItemsRandomly(Random rand) {
        Map<Integer, List<Location>> regionRooms = new HashMap<>();
        for (Location loc : allLocations) {
            regionRooms.computeIfAbsent(loc.getRegionId(), k -> new ArrayList<>()).add(loc);
        }

        // 1. Place the 8 progression items randomly within their guaranteed-reachable source regions
        placeInRegion(rand, regionRooms.get(0), "plasma_cutter", true);
        placeInRegion(rand, regionRooms.get(0), "hazmat_filter", true);
        placeInRegion(rand, regionRooms.get(1), "security_keycard", false);
        placeInRegion(rand, regionRooms.get(2), "rad_suit", false);
        placeInRegion(rand, regionRooms.get(3), "cryo_coolant", false);
        placeInRegion(rand, regionRooms.get(4), "fuse_cell", false);
        placeInRegion(rand, regionRooms.get(5), "launch_key", false);
        placeInRegion(rand, regionRooms.get(6), "override_chip", false);

        // 2. Place combat gear, healing, and tactical tools randomly across tiered regions
        placeInRegion(rand, regionRooms.get(0), "plasma_wrench", true);
        placeInRegion(rand, regionRooms.get(0), "shock_baton", true);
        placeInRegion(rand, regionRooms.get(0), "security_vest", true);
        placeInRegion(rand, regionRooms.get(0), "motion_tracker", true);
        placeInRegion(rand, regionRooms.get(0), "med_gel_1", true);
        placeInRegion(rand, regionRooms.get(0), "med_gel_2", true);
        placeInRegion(rand, regionRooms.get(0), "cryo_grenade_1", true);
        placeInRegion(rand, regionRooms.get(0), "emp_flare_1", true);

        placeInRegions(rand, regionRooms, List.of(1, 2), "pulse_pistol");
        placeInRegions(rand, regionRooms, List.of(1, 2, 3), "vibro_blade");
        placeInRegions(rand, regionRooms, List.of(2, 3, 4), "hull_armor");
        placeInRegions(rand, regionRooms, List.of(0, 1, 2), "med_gel_3");
        placeInRegions(rand, regionRooms, List.of(3, 4, 5), "med_gel_4");
        placeInRegions(rand, regionRooms, List.of(1, 3, 4), "cryo_grenade_2");
        placeInRegions(rand, regionRooms, List.of(2, 4, 5), "emp_flare_2");
        placeInRegions(rand, regionRooms, List.of(4, 5), "arc_rifle");
        placeInRegions(rand, regionRooms, List.of(4, 5, 6), "exo_rig");
        placeInRegions(rand, regionRooms, List.of(3, 5, 6), "nano_stim_1");
        placeInRegions(rand, regionRooms, List.of(4, 6), "nano_stim_2");
        placeInRegions(rand, regionRooms, List.of(5, 6), "cryo_grenade_3");
    }

    private void placeInRegion(Random rand, List<Location> candidates, String itemId, boolean excludeStart) {
        Item item = itemCatalog.get(itemId);
        List<Location> pool = new ArrayList<>();
        for (Location loc : candidates) {
            if (excludeStart && loc == startLocation) {
                continue;
            }
            pool.add(loc);
        }
        // Prefer rooms with no items yet so items spread organically across the 150 rooms
        List<Location> emptyPool = new ArrayList<>();
        for (Location loc : pool) {
            if (loc.getItems().isEmpty()) {
                emptyPool.add(loc);
            }
        }
        List<Location> chosenPool = emptyPool.isEmpty() ? pool : emptyPool;
        Location chosen = chosenPool.get(rand.nextInt(chosenPool.size()));
        chosen.addItem(item);
    }

    private void placeInRegions(
            Random rand,
            Map<Integer, List<Location>> regionRooms,
            List<Integer> regionIds,
            String itemId) {
        List<Location> combined = new ArrayList<>();
        for (int regionId : regionIds) {
            combined.addAll(regionRooms.get(regionId));
        }
        placeInRegion(rand, combined, itemId, true);
    }

    public Location pickInitialStalkerLocation(Random rand) {
        Map<Location, Integer> dist = new HashMap<>();
        Queue<Location> queue = new ArrayDeque<>();
        dist.put(startLocation, 0);
        queue.add(startLocation);
        while (!queue.isEmpty()) {
            Location cur = queue.poll();
            int d = dist.get(cur);
            for (Location next : Creature.getOpenNeighbors(cur)) {
                if (!dist.containsKey(next)) {
                    dist.put(next, d + 1);
                    queue.add(next);
                }
            }
        }
        List<Location> farRooms = new ArrayList<>();
        for (Map.Entry<Location, Integer> entry : dist.entrySet()) {
            if (entry.getValue() >= 9 && entry.getKey().getRegionId() == 0) {
                farRooms.add(entry.getKey());
            }
        }
        if (farRooms.isEmpty()) {
            return grid[4][10];
        }
        return farRooms.get(rand.nextInt(farRooms.size()));
    }

    public String renderFogOfWarMap(Location current, Location stalkerLoc, boolean showStalker) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n--- STATION VESPER-9 DECK BLUEPRINT (150 SECTORS, IRREGULAR HULL) ---\n");
        sb.append("Legend: [*] You  [·] Visited  [?] Unexplored  [X] Locked  ");
        if (showStalker) {
            sb.append("[!] Stalker  ");
        }
        sb.append("|- Open\n");

        // Column header
        sb.append("    ");
        for (int c = 0; c < COLS; c++) {
            sb.append(String.format("%2d ", c));
            if (c < COLS - 1) {
                sb.append("  ");
            }
        }
        sb.append("\n");

        for (int r = 0; r < ROWS; r++) {
            StringBuilder rowLine = new StringBuilder(String.format("%2d  ", r));
            for (int c = 0; c < COLS; c++) {
                Location loc = grid[r][c];
                if (loc == null) {
                    rowLine.append("   ");
                } else if (loc == current) {
                    rowLine.append("[*]");
                } else if (showStalker && loc == stalkerLoc) {
                    rowLine.append("[!]");
                } else if (loc.isVisited()) {
                    rowLine.append("[·]");
                } else {
                    rowLine.append("[?]");
                }

                if (c < COLS - 1) {
                    Location east = (loc != null) ? loc.getExit(Direction.EAST) : null;
                    if (loc != null && east != null && (loc.isVisited() || east.isVisited())) {
                        if (loc.isDirectionBlocked(Direction.EAST) || east.isDirectionBlocked(Direction.WEST)) {
                            rowLine.append("-X");
                        } else {
                            rowLine.append("--");
                        }
                    } else {
                        rowLine.append("  ");
                    }
                }
            }
            sb.append(rowLine).append("\n");

            if (r < ROWS - 1) {
                StringBuilder vLine = new StringBuilder("    ");
                for (int c = 0; c < COLS; c++) {
                    Location loc = grid[r][c];
                    Location south = (loc != null) ? loc.getExit(Direction.SOUTH) : null;
                    if (loc != null && south != null && (loc.isVisited() || south.isVisited())) {
                        if (loc.isDirectionBlocked(Direction.SOUTH) || south.isDirectionBlocked(Direction.NORTH)) {
                            vLine.append(" X ");
                        } else {
                            vLine.append(" | ");
                        }
                    } else {
                        vLine.append("   ");
                    }
                    if (c < COLS - 1) {
                        vLine.append("  ");
                    }
                }
                sb.append(vLine).append("\n");
            }
        }
        return sb.toString();
    }

    /**
     * Verifies deterministic structural invariants:
     * 1) Exactly 150 non-square rooms
     * 2) Symmetric N/S/E/W exits with every room having >= 1 neighbor
     * 3) All 150 rooms reachable, all 28 items collectible, and all 8 problems solvable from start
     */
    public void verifyIntegrity() {
        if (allLocations.size() != TOTAL_ROOMS) {
            throw new IllegalStateException("Expected " + TOTAL_ROOMS + " locations, got " + allLocations.size());
        }

        Set<String> seenNames = new HashSet<>();
        int placedItemsCount = 0;

        for (Location loc : allLocations) {
            if (!seenNames.add(loc.getName())) {
                throw new IllegalStateException("Duplicate room name: " + loc.getName());
            }
            if (loc.getExits().isEmpty()) {
                throw new IllegalStateException("Isolated location: " + loc.getName());
            }
            for (var entry : loc.getExits().entrySet()) {
                Direction dir = entry.getKey();
                Location neighbor = entry.getValue();
                if (neighbor.getExit(dir.opposite()) != loc) {
                    throw new IllegalStateException("Asymmetric exit from " + loc.getName() + " " + dir);
                }
            }
            placedItemsCount += loc.getItems().size();
        }

        if (placedItemsCount != itemCatalog.size()) {
            throw new IllegalStateException("Expected " + itemCatalog.size() + " placed items, got " + placedItemsCount);
        }

        // Simulate full progression from startLocation
        Set<Location> visited = new HashSet<>();
        Set<String> inventory = new HashSet<>();
        Set<String> solvedProblems = new HashSet<>();

        boolean progress = true;
        while (progress) {
            progress = false;
            Queue<Location> queue = new ArrayDeque<>();
            Set<Location> reachableThisPass = new HashSet<>();
            queue.add(startLocation);
            reachableThisPass.add(startLocation);

            while (!queue.isEmpty()) {
                Location cur = queue.poll();
                visited.add(cur);

                for (Item item : cur.getItems()) {
                    if (inventory.add(item.getId())) {
                        progress = true;
                    }
                }

                Problem p = cur.getProblem();
                if (p != null && !solvedProblems.contains(p.getId()) && inventory.contains(p.getRequiredItemId())) {
                    solvedProblems.add(p.getId());
                    progress = true;
                }

                for (var entry : cur.getExits().entrySet()) {
                    Direction dir = entry.getKey();
                    Location next = entry.getValue();
                    boolean blocked = (p != null
                            && p.getGatedDirection() == dir
                            && !solvedProblems.contains(p.getId()));
                    if (!blocked && reachableThisPass.add(next)) {
                        queue.add(next);
                    }
                }
            }
        }

        if (visited.size() != TOTAL_ROOMS) {
            throw new IllegalStateException("Only " + visited.size() + " of " + TOTAL_ROOMS + " locations are reachable!");
        }
        if (inventory.size() != itemCatalog.size()) {
            throw new IllegalStateException("Only " + inventory.size() + " of " + itemCatalog.size() + " items are collectible!");
        }
        if (solvedProblems.size() != problemCatalog.size()) {
            throw new IllegalStateException("Only " + solvedProblems.size() + " of " + problemCatalog.size() + " problems are solvable!");
        }
    }
}
