import java.io.PrintStream;
import java.util.List;

/**
 * Handles D&D-inspired turn-based combat between the player and Specimen X-9 (The Stalker).
 * Either side can win (0 HP drops the losing combatant) or the player can attempt to flee.
 */
public class CombatManager {
    private boolean inCombat;
    private int round;
    private boolean playerTurn;

    public CombatManager() {
        this.inCombat = false;
        this.round = 0;
        this.playerTurn = true;
    }

    public boolean isInCombat() {
        return inCombat;
    }

    public void setInCombat(boolean inCombat) {
        this.inCombat = inCombat;
    }

    public int getRound() {
        return round;
    }

    public void setRound(int round) {
        this.round = round;
    }

    public boolean isPlayerTurn() {
        return playerTurn;
    }

    public void setPlayerTurn(boolean playerTurn) {
        this.playerTurn = playerTurn;
    }

    public void startCombat(
            Player player,
            Creature stalker,
            boolean hasScanner,
            Dice dice,
            PrintStream out) {
        this.inCombat = true;
        this.round = 1;
        player.setDefending(false);

        out.println();
        out.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
        out.println("  AMBUSH! " + stalker.getName().toUpperCase() + " LUNGES FROM THE SHADOWS!");
        out.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
        out.println("Chitinous limbs unfold from the ceiling conduit, blocking the deck.");
        out.println("Rolling D&D Initiative...");

        int playerInitBonus = Player.BASE_INITIATIVE_BONUS + (hasScanner ? 1 : 0);
        int playerRoll = dice.d20();
        int playerInit = playerRoll + playerInitBonus;

        int stalkerRoll = dice.d20();
        int stalkerInit = stalkerRoll + Creature.INITIATIVE_BONUS;

        out.printf("  Your Initiative:    d20(%d) + %d = %d%n", playerRoll, playerInitBonus, playerInit);
        out.printf("  Stalker Initiative: d20(%d) + %d = %d%n", stalkerRoll, Creature.INITIATIVE_BONUS, stalkerInit);

        if (playerInit >= stalkerInit) {
            out.println("  -> You react first!");
            this.playerTurn = true;
            printCombatHud(player, stalker, out);
        } else {
            out.println("  -> The Stalker strikes before you can raise your guard!");
            this.playerTurn = false;
            executeStalkerTurn(player, stalker, dice, out);
            if (player.isAlive() && stalker.isAlive() && inCombat) {
                this.playerTurn = true;
                printCombatHud(player, stalker, out);
            }
        }
    }

    public void printCombatHud(Player player, Creature stalker, PrintStream out) {
        out.println();
        out.printf("--- COMBAT ROUND %d ---%n", round);
        out.printf("  You:     %d/%d HP | AC %d | Weapon: %s%n",
                player.getHp(), player.getMaxHp(), player.getEffectiveArmorClass(), player.getWeaponLabel());
        StringBuilder statusTags = new StringBuilder();
        if (stalker.getStunnedTurns() > 0) {
            statusTags.append(" [STUNNED]");
        }
        if (stalker.getBlindedTurns() > 0) {
            statusTags.append(" [BLINDED]");
        }
        out.printf("  Stalker: %d/%d HP | AC %d%s%n",
                stalker.getHp(), stalker.getMaxHp(), stalker.getArmorClass(), statusTags);
        out.println("Combat actions: attack (a), defend (d), use <item>, flee (f), status, inv, help");
    }

    public void playerAttack(Player player, Creature stalker, Dice dice, PrintStream out) {
        player.setDefending(false);
        int rawD20 = dice.d20();
        int totalAttack = rawD20 + player.getAttackBonus();
        int targetAc = stalker.getArmorClass();

        out.printf("You strike with %s!%n",
                player.getEquippedWeapon() != null ? player.getEquippedWeapon().getName() : "your cryo-pipe");

        if (rawD20 == 1) {
            out.printf("  [Roll: d20(1) + %d = %d vs AC %d -> CRITICAL MISS!]%n",
                    player.getAttackBonus(), totalAttack, targetAc);
            out.println("  Your blow glances harmlessly off armored carapace!");
        } else if (rawD20 == 20 || totalAttack >= targetAc) {
            boolean crit = (rawD20 == 20);
            int diceCount = crit ? player.getDamageDiceCount() * 2 : player.getDamageDiceCount();
            Dice.RollDetail dmg = dice.roll(diceCount, player.getDamageDiceSides(), player.getDamageBonus());
            out.printf("  [Roll: d20(%d) + %d = %d vs AC %d -> %s!]%n",
                    rawD20, player.getAttackBonus(), totalAttack, targetAc, crit ? "CRITICAL HIT" : "HIT");
            out.printf("  [Damage: %s damage!]%n", dmg.describe());
            stalker.takeDamage(dmg.total());
        } else {
            out.printf("  [Roll: d20(%d) + %d = %d vs AC %d -> MISS!]%n",
                    rawD20, player.getAttackBonus(), totalAttack, targetAc);
            out.println("  The Stalker twists aside at the last instant.");
        }

        concludePlayerAction(player, stalker, dice, out);
    }

    public void playerDefend(Player player, Creature stalker, Dice dice, PrintStream out) {
        player.setDefending(true);
        out.printf("You brace behind cover and raise your guard! (+3 AC -> AC %d, incoming attacks have Disadvantage)%n",
                player.getEffectiveArmorClass());
        concludePlayerAction(player, stalker, dice, out);
    }

    public boolean playerUseCombatItem(
            Item item,
            List<Item> inventory,
            Player player,
            Creature stalker,
            Dice dice,
            PrintStream out) {
        player.setDefending(false);

        switch (item.getType()) {
            case HEAL -> {
                Dice.RollDetail healRoll = dice.roll(item.getDiceCount(), item.getDiceSides(), item.getFlatBonus());
                int healed = player.heal(healRoll.total());
                inventory.remove(item);
                out.printf("You inject the %s! [Heal: %s -> +%d HP (%d/%d HP)]%n",
                        item.getName(), healRoll.describe(), healed, player.getHp(), player.getMaxHp());
                concludePlayerAction(player, stalker, dice, out);
                return true;
            }
            case COMBAT_UTILITY -> {
                inventory.remove(item);
                if (item.getId().startsWith("cryo_grenade")) {
                    Dice.RollDetail dmg = dice.roll(item.getDiceCount(), item.getDiceSides(), item.getFlatBonus());
                    stalker.takeDamage(dmg.total());
                    stalker.setStunnedTurns(1);
                    out.printf("You hurl the %s! Frost detonates across the Stalker!%n", item.getName());
                    out.printf("  [Cold Damage: %s damage! Specimen X-9 is STUNNED for 1 turn!]%n", dmg.describe());
                } else {
                    // EMP flare
                    stalker.setBlindedTurns(2);
                    out.printf("You crack the %s! Blinding white-blue arcs strobe the deck.%n", item.getName());
                    out.println("  [Specimen X-9 is BLINDED for 2 turns — its attacks have Disadvantage!]");
                }
                concludePlayerAction(player, stalker, dice, out);
                return true;
            }
            case WEAPON -> {
                player.setEquippedWeapon(item);
                out.println("You ready your " + item.getName() + " (" + item.getDamageFormula() + ", +" + item.getAttackBonus() + " to hit)!");
                concludePlayerAction(player, stalker, dice, out);
                return true;
            }
            case ARMOR -> {
                player.setEquippedArmor(item);
                out.println("You strap on the " + item.getName() + " (AC " + player.getBaseArmorClass() + ")!");
                concludePlayerAction(player, stalker, dice, out);
                return true;
            }
            default -> {
                out.println("You can't use " + item.getName() + " as a combat action right now!");
                return false;
            }
        }
    }

    /**
     * Attempts a D&D disengage/escape roll (DC 12). On success returns true and moves player to a random open neighbor.
     * On failure, Stalker gets an immediate Attack of Opportunity, then combat continues.
     */
    public Location playerAttemptFlee(
            Location currentLocation,
            Player player,
            Creature stalker,
            Dice dice,
            PrintStream out) {
        player.setDefending(false);
        List<Location> exits = Creature.getOpenNeighbors(currentLocation);
        if (exits.isEmpty()) {
            out.println("There is nowhere open to flee!");
            return null;
        }

        int roll = dice.d20();
        int bonus = 3;
        int total = roll + bonus;
        int dc = 12;
        out.printf("You scramble for an open bulkhead! [Escape Roll: d20(%d) + %d = %d vs DC %d]%n",
                roll, bonus, total, dc);

        if (total >= dc) {
            Location escapeDest = exits.get(dice.nextInt(exits.size()));
            this.inCombat = false;
            this.round = 0;
            out.println("  -> SUCCESS! You slip past its claws into " + escapeDest.getName() + "!");
            return escapeDest;
        }

        out.println("  -> FAILED! The Stalker cuts off your retreat with an Attack of Opportunity!");
        performClawAttack(player, stalker, dice, out, true);
        if (player.isAlive()) {
            concludePlayerAction(player, stalker, dice, out);
        } else {
            this.inCombat = false;
        }
        return null;
    }

    private void concludePlayerAction(Player player, Creature stalker, Dice dice, PrintStream out) {
        if (!stalker.isAlive()) {
            this.inCombat = false;
            out.println();
            out.println("=================================================================");
            out.println("                  SPECIMEN X-9 DEFEATED!");
            out.println("=================================================================");
            out.println("With a final screech of fracturing chitin, the Stalker collapses");
            out.println("onto the deck grating and goes still. Black ichor pools beneath");
            out.println("its claws. The corridors of Vesper-9 are yours once more.");
            out.println("=================================================================");
            return;
        }

        if (!player.isAlive()) {
            this.inCombat = false;
            return;
        }

        this.playerTurn = false;
        executeStalkerTurn(player, stalker, dice, out);

        if (player.isAlive() && stalker.isAlive()) {
            this.round++;
            this.playerTurn = true;
            printCombatHud(player, stalker, out);
        } else {
            this.inCombat = false;
        }
    }

    private void executeStalkerTurn(Player player, Creature stalker, Dice dice, PrintStream out) {
        out.println();
        if (stalker.getStunnedTurns() > 0) {
            stalker.setStunnedTurns(stalker.getStunnedTurns() - 1);
            out.println("Specimen X-9 thrashes in frozen agony—it is STUNNED and loses its turn!");
        } else if (stalker.getPounceCooldown() <= 0) {
            performVenomPounce(player, stalker, dice, out);
            stalker.setPounceCooldown(3);
        } else {
            stalker.setPounceCooldown(stalker.getPounceCooldown() - 1);
            performClawAttack(player, stalker, dice, out, false);
        }

        if (stalker.getBlindedTurns() > 0) {
            stalker.setBlindedTurns(stalker.getBlindedTurns() - 1);
        }

        if (player.isAlive() && player.getBleedTurns() > 0) {
            player.setBleedTurns(player.getBleedTurns() - 1);
            player.takeDamage(2);
            out.printf("  [Bleeding: You lose 2 HP from open lacerations (%d/%d HP)]%n",
                    player.getHp(), player.getMaxHp());
        }
    }

    private void performClawAttack(
            Player player,
            Creature stalker,
            Dice dice,
            PrintStream out,
            boolean opportunityAttack) {
        boolean disadvantage = player.isDefending() || stalker.getBlindedTurns() > 0;
        int d20A = dice.d20();
        int d20B = disadvantage ? dice.d20() : d20A;
        int rawD20 = disadvantage ? Math.min(d20A, d20B) : d20A;
        int total = rawD20 + stalker.getAttackBonus();
        int playerAc = player.getEffectiveArmorClass();

        String attackLabel = opportunityAttack
                ? "The Stalker slashes wildly as you turn to run!"
                : "The Stalker lunges with razor-sharp rending claws!";
        out.println(attackLabel);

        String rollDesc = disadvantage
                ? String.format("2d20(%d,%d -> %d)", d20A, d20B, rawD20)
                : String.format("d20(%d)", rawD20);

        if (rawD20 == 1) {
            out.printf("  [Roll: %s + %d = %d vs AC %d -> CRITICAL MISS!]%n",
                    rollDesc, stalker.getAttackBonus(), total, playerAc);
            out.println("  Its talons screech harmlessly across the bulkhead!");
        } else if (rawD20 == 20 || total >= playerAc) {
            boolean crit = (rawD20 == 20);
            int diceCount = crit ? 2 : 1;
            Dice.RollDetail dmg = dice.roll(diceCount, 8, 3);
            out.printf("  [Roll: %s + %d = %d vs AC %d -> %s!]%n",
                    rollDesc, stalker.getAttackBonus(), total, playerAc, crit ? "CRITICAL HIT" : "HIT");
            out.printf("  [Damage: %s damage!]%n", dmg.describe());
            player.takeDamage(dmg.total());
        } else {
            out.printf("  [Roll: %s + %d = %d vs AC %d -> MISS!]%n",
                    rollDesc, stalker.getAttackBonus(), total, playerAc);
            out.println("  You twist away from the sweeping claws!");
        }
    }

    private void performVenomPounce(Player player, Creature stalker, Dice dice, PrintStream out) {
        out.println("Specimen X-9 coils and unleashes a SAVAGE POUNCE! Make a Dexterity Saving Throw (DC 13)!");
        int saveRoll = dice.d20();
        int saveBonus = 2 + (player.isDefending() ? 2 : 0);
        int saveTotal = saveRoll + saveBonus;
        Dice.RollDetail pounceDmg = dice.roll(2, 6, 2);

        if (saveTotal >= 13) {
            int halfDmg = Math.max(1, pounceDmg.total() / 2);
            out.printf("  [DEX Save: d20(%d) + %d = %d vs DC 13 -> SAVED!]%n", saveRoll, saveBonus, saveTotal);
            out.printf("  You dive clear of the worst of it, taking half damage: %d HP (%s / 2).%n",
                    halfDmg, pounceDmg.describe());
            player.takeDamage(halfDmg);
        } else {
            out.printf("  [DEX Save: d20(%d) + %d = %d vs DC 13 -> FAILED!]%n", saveRoll, saveBonus, saveTotal);
            out.printf("  The horror pins you briefly, dealing %s damage and inflicting BLEEDING (2 turns)!%n",
                    pounceDmg.describe());
            player.takeDamage(pounceDmg.total());
            player.setBleedTurns(2);
        }
    }
}
