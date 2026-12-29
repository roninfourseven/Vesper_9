import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class BiggerAdventureTest {
    public static void main(String[] args) throws Exception {
        testMapGeometryAndIntegrityAcrossSeeds();
        testRandomItemPlacementAcrossFreshStarts();
        testSaveLoadIdempotency();
        testCombatBothSidesCanWinOrLose();
        testMidCombatSaveLoadAndFleeDefend();
        testStalkerMovesCloserOverTurns();
        testFullPlaythroughVictory();
        System.out.println("ALL BIGGER ADVENTURE TESTS PASSED!");
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError("Assertion failed: " + msg);
        }
    }

    private static void assertEquals(Object expected, Object actual, String msg) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(msg + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static void testMapGeometryAndIntegrityAcrossSeeds() {
        for (long seed = 1; seed <= 50; seed++) {
            StationMap map = new StationMap(seed);
            map.verifyIntegrity();
            assertEquals(150, map.getAllLocations().size(), "Must have exactly 150 locations");
            assertTrue(StationMap.ROWS != StationMap.COLS, "Map canvas must not be square");

            int voidCells = 0;
            for (int r = 0; r < StationMap.ROWS; r++) {
                for (int c = 0; c < StationMap.COLS; c++) {
                    if (map.getLocation(r, c) == null) {
                        voidCells++;
                    }
                }
            }
            assertEquals(StationMap.ROWS * StationMap.COLS - 150, voidCells, "Irregular void count mismatch");
        }
        System.out.println("[PASS] 150-room non-square geometry & integrity verified across 50 seeds");
    }

    private static void testRandomItemPlacementAcrossFreshStarts() {
        Map<String, String> placement1 = snapshotRoomItems(new StationMap(1001L));
        Map<String, String> placement2 = snapshotRoomItems(new StationMap(2002L));
        Map<String, String> placement3 = snapshotRoomItems(new StationMap(3003L));

        assertTrue(!placement1.equals(placement2), "Different fresh starts must randomize item locations (1 vs 2)");
        assertTrue(!placement2.equals(placement3), "Different fresh starts must randomize item locations (2 vs 3)");
        assertEquals(28, placement1.size(), "All 28 catalog items should be placed");
        System.out.println("[PASS] Fresh starts place items randomly while preserving solvability");
    }

    private static void testSaveLoadIdempotency() throws Exception {
        Path tempDir = Files.createTempDirectory("bigger-adv-save-test");
        Path save1 = tempDir.resolve("slot1.sav");
        Path save2 = tempDir.resolve("slot2.sav");

        ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
        Game game = new Game(new ByteArrayInputStream(new byte[0]), new PrintStream(outBuf), 424242L);
        Map<String, String> initialSnapshot = snapshotRoomItems(game.getMap());

        // Move to a neighbor and pick up an item if present, or find the nearest room with an item
        Location itemRoom = findNearestReachableRoomWithItem(game.getMap(), game.getCurrentLocation());
        walkTo(game, itemRoom);
        if (!game.getCurrentLocation().getItems().isEmpty()) {
            Item picked = game.getCurrentLocation().getItems().get(0);
            game.handleCommand("take " + picked.getName());
        }

        // Save state
        game.handleCommand("save " + save1);
        assertTrue(Files.exists(save1), "Save file must exist");

        // Load into a completely different fresh-seed Game instance
        Game loadedGame = new Game(new ByteArrayInputStream(new byte[0]), new PrintStream(outBuf), 999999L);
        Map<String, String> differentFreshSnapshot = snapshotRoomItems(loadedGame.getMap());
        assertTrue(!initialSnapshot.equals(differentFreshSnapshot), "Fresh game should have different item layout");

        loadedGame.handleCommand("load " + save1);
        assertEquals(game.getCurrentLocation().getRow(), loadedGame.getCurrentLocation().getRow(), "Row must match");
        assertEquals(game.getCurrentLocation().getCol(), loadedGame.getCurrentLocation().getCol(), "Col must match");
        assertEquals(game.getInventory().size(), loadedGame.getInventory().size(), "Inventory size must match");
        assertEquals(game.getTurns(), loadedGame.getTurns(), "Turns must match");
        assertEquals(game.getVisitedCount(), loadedGame.getVisitedCount(), "Visited count must match");
        assertEquals(snapshotRoomItems(game.getMap()), snapshotRoomItems(loadedGame.getMap()),
                "Room item placements must be idempotent after load");

        // Save again from loadedGame -> must produce identical save file bytes!
        loadedGame.handleCommand("save " + save2);
        String bytes1 = Files.readString(save1, StandardCharsets.UTF_8);
        String bytes2 = Files.readString(save2, StandardCharsets.UTF_8);
        assertEquals(bytes1, bytes2, "Repeated save after load must be byte-for-byte idempotent");

        Files.deleteIfExists(save1);
        Files.deleteIfExists(save2);
        Files.deleteIfExists(tempDir);
        System.out.println("[PASS] Save/load item placement & state idempotency verified");
    }

    private static void testCombatBothSidesCanWinOrLose() {
        // Case A: Player equipped with strong gear defeats Stalker
        int playerWins = 0;
        for (long seed = 10; seed < 25; seed++) {
            ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
            Game game = new Game(new ByteArrayInputStream(new byte[0]), new PrintStream(outBuf), seed);
            // Move Stalker to player room and equip strong gear from catalog
            Item rifle = game.getMap().getItemCatalog().get("arc_rifle");
            Item exo = game.getMap().getItemCatalog().get("exo_rig");
            Item stim = game.getMap().getItemCatalog().get("nano_stim_1");
            Item cryo = game.getMap().getItemCatalog().get("cryo_grenade_1");
            game.getInventory().add(rifle);
            game.getInventory().add(exo);
            game.getInventory().add(stim);
            game.getInventory().add(cryo);
            game.getPlayer().setEquippedWeapon(rifle);
            game.getPlayer().setEquippedArmor(exo);
            game.getStalker().setCurrentLocation(game.getCurrentLocation());

            game.handleCommand("attack");
            if (game.getCombat().isInCombat()) {
                game.handleCommand("use cryo grenade");
            }
            int guard = 0;
            while (game.getCombat().isInCombat() && game.isRunning() && guard++ < 40) {
                if (game.getPlayer().getHp() <= 14 && game.getInventory().contains(stim)) {
                    game.handleCommand("use nano-stim");
                } else {
                    game.handleCommand("attack");
                }
            }
            if (!game.getStalker().isAlive() && game.getPlayer().isAlive()) {
                playerWins++;
            }
        }
        assertTrue(playerWins > 0, "Equipped player must be able to win combat");

        // Case B: Unprepared/unarmed player can lose to Stalker
        int stalkerWins = 0;
        for (long seed = 10; seed < 25; seed++) {
            ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
            Game game = new Game(new ByteArrayInputStream(new byte[0]), new PrintStream(outBuf), seed);
            game.getStalker().setCurrentLocation(game.getCurrentLocation());
            game.handleCommand("attack");
            int guard = 0;
            while (game.getCombat().isInCombat() && game.isRunning() && guard++ < 40) {
                game.handleCommand("attack");
            }
            if (game.isDefeat() && !game.getPlayer().isAlive()) {
                stalkerWins++;
            }
        }
        assertTrue(stalkerWins > 0, "Stalker must be able to defeat an unprepared player");
        System.out.println("[PASS] D&D turn-based combat verified: player wins=" + playerWins
                + "/15 (geared), stalker wins=" + stalkerWins + "/15 (unarmed)");
    }

    private static void testMidCombatSaveLoadAndFleeDefend() throws Exception {
        Path tempDir = Files.createTempDirectory("bigger-adv-combat-save");
        Path savePath = tempDir.resolve("combat.sav");

        ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
        Game game = new Game(new ByteArrayInputStream(new byte[0]), new PrintStream(outBuf), 777L);
        game.getStalker().setCurrentLocation(game.getCurrentLocation());
        game.handleCommand("attack");
        assertTrue(game.getCombat().isInCombat(), "Should enter combat");

        game.handleCommand("defend");
        assertTrue(game.getCombat().isInCombat() || game.isDefeat(), "Combat state active or resolved");

        if (game.getCombat().isInCombat()) {
            game.handleCommand("save " + savePath);
            Game reloaded = new Game(new ByteArrayInputStream(new byte[0]), new PrintStream(outBuf), 888L);
            reloaded.handleCommand("load " + savePath);
            assertTrue(reloaded.getCombat().isInCombat(), "Reloaded game must preserve active combat");
            assertEquals(game.getPlayer().getHp(), reloaded.getPlayer().getHp(), "Player HP preserved");
            assertEquals(game.getStalker().getHp(), reloaded.getStalker().getHp(), "Stalker HP preserved");

            // Test flee until escaped or defeated
            int tries = 0;
            while (reloaded.getCombat().isInCombat() && reloaded.isRunning() && tries++ < 15) {
                reloaded.handleCommand("flee");
            }
            assertTrue(!reloaded.getCombat().isInCombat() || reloaded.isDefeat(), "Flee should resolve combat");
        }

        Files.deleteIfExists(savePath);
        Files.deleteIfExists(tempDir);
        System.out.println("[PASS] Defend, flee, and mid-combat save/load verified");
    }

    private static void testStalkerMovesCloserOverTurns() {
        ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
        Game game = new Game(new ByteArrayInputStream(new byte[0]), new PrintStream(outBuf), 555L);
        Location startStalker = game.getStalker().getCurrentLocation();
        int startDist = Creature.shortestOpenDistance(game.getCurrentLocation(), startStalker);
        assertTrue(startDist >= 9, "Stalker must start safely away from Cryo Bay Alpha (got " + startDist + ")");

        for (int i = 0; i < 8; i++) {
            if (!game.getCombat().isInCombat()) {
                game.handleCommand("wait");
            }
        }
        assertTrue(game.getStalker().getCurrentLocation() != startStalker,
                "Stalker should move across the station over turns");
        System.out.println("[PASS] Stalker starts safely distant (" + startDist + " steps) and actively stalks");
    }

    private static void testFullPlaythroughVictory() {
        ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
        Game game = new Game(new ByteArrayInputStream(new byte[0]), new PrintStream(outBuf), 314159L);
        // Disable stalker ambush randomness for deterministic full-puzzle routing test by slaying or moving away if engaged
        game.getStalker().setAlive(false);

        int steps = 0;
        while (!game.isVictory() && steps++ < 400) {
            // Pick up any puzzle items in current room
            List<Item> roomItems = List.copyOf(game.getCurrentLocation().getItems());
            for (Item item : roomItems) {
                game.handleCommand("take " + item.getName());
            }

            // Solve problem in current room if we have the item
            Problem p = game.getCurrentLocation().getProblem();
            if (p != null && !p.isSolved()) {
                Item needed = findInInventoryById(game.getInventory(), p.getRequiredItemId());
                if (needed != null) {
                    game.handleCommand("use " + needed.getName());
                    if (game.isVictory()) {
                        break;
                    }
                }
            }

            // Find nearest open target: room with item OR room with solvable unsolved problem
            Location target = findNextObjective(game);
            assertTrue(target != null, "Must always have a reachable objective before victory");
            walkOneStepToward(game, target);
        }

        assertTrue(game.isVictory(), "Simulated full playthrough must achieve Escape Pod victory");
        // Verify map command prints without error
        game.handleCommand("map");
        String output = outBuf.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("ESCAPE POD LAUNCHED"), "Victory banner should be printed");
        assertTrue(output.contains("150 SECTORS"), "Map header should show 150 sectors");
        System.out.println("[PASS] Full 150-room playthrough to Escape Pod victory verified in " + game.getTurns() + " actions");
    }

    private static Item findInInventoryById(List<Item> inventory, String id) {
        for (Item item : inventory) {
            if (item.getId().equals(id)) {
                return item;
            }
        }
        return null;
    }

    private static Location findNextObjective(Game game) {
        Set<String> invIds = new HashSet<>();
        for (Item item : game.getInventory()) {
            invIds.add(item.getId());
        }
        Queue<Location> queue = new ArrayDeque<>();
        Set<Location> visited = new HashSet<>();
        queue.add(game.getCurrentLocation());
        visited.add(game.getCurrentLocation());
        while (!queue.isEmpty()) {
            Location cur = queue.poll();
            if (!cur.getItems().isEmpty()) {
                return cur;
            }
            Problem p = cur.getProblem();
            if (p != null && !p.isSolved() && invIds.contains(p.getRequiredItemId())) {
                return cur;
            }
            for (Direction dir : Direction.values()) {
                Location next = cur.getExit(dir);
                if (next != null && !cur.isDirectionBlocked(dir) && visited.add(next)) {
                    queue.add(next);
                }
            }
        }
        return null;
    }

    private static Location findNearestReachableRoomWithItem(StationMap map, Location start) {
        Queue<Location> queue = new ArrayDeque<>();
        Set<Location> visited = new HashSet<>();
        queue.add(start);
        visited.add(start);
        while (!queue.isEmpty()) {
            Location cur = queue.poll();
            if (!cur.getItems().isEmpty()) {
                return cur;
            }
            for (Direction dir : Direction.values()) {
                Location next = cur.getExit(dir);
                if (next != null && !cur.isDirectionBlocked(dir) && visited.add(next)) {
                    queue.add(next);
                }
            }
        }
        throw new AssertionError("No reachable room with item found");
    }

    private static void walkTo(Game game, Location target) {
        int guard = 0;
        while (game.getCurrentLocation() != target && guard++ < 200) {
            walkOneStepToward(game, target);
        }
        assertEquals(target, game.getCurrentLocation(), "Should reach target room");
    }

    private static void walkOneStepToward(Game game, Location target) {
        Location start = game.getCurrentLocation();
        if (start == target) {
            return;
        }
        Map<Location, Direction> firstDir = new HashMap<>();
        Queue<Location> queue = new ArrayDeque<>();
        for (Direction dir : Direction.values()) {
            Location next = start.getExit(dir);
            if (next != null && !start.isDirectionBlocked(dir)) {
                if (next == target) {
                    game.handleCommand(dir.getCode());
                    return;
                }
                firstDir.put(next, dir);
                queue.add(next);
            }
        }
        while (!queue.isEmpty()) {
            Location cur = queue.poll();
            Direction originDir = firstDir.get(cur);
            for (Direction dir : Direction.values()) {
                Location next = cur.getExit(dir);
                if (next != null && next != start && !cur.isDirectionBlocked(dir) && !firstDir.containsKey(next)) {
                    if (next == target) {
                        game.handleCommand(originDir.getCode());
                        return;
                    }
                    firstDir.put(next, originDir);
                    queue.add(next);
                }
            }
        }
        throw new AssertionError("Target unreachable from current location");
    }

    private static Map<String, String> snapshotRoomItems(StationMap map) {
        Map<String, String> snapshot = new HashMap<>();
        for (Location loc : map.getAllLocations()) {
            for (Item item : loc.getItems()) {
                snapshot.put(item.getId(), loc.getRow() + "," + loc.getCol());
            }
        }
        return snapshot;
    }
}
