# Station Vesper 9: The slow fall

A Java text-based sci-fi survival horror adventure set aboard a dying orbital station sinking into the storms of a gas giant.

---

## About the Adventure

You awaken alone in **Cryo Bay Alpha**, inside the last stasis pod to fail. Red emergency strobes pulse through drifting cryo-mist, hull plates groan under upper-atmosphere drag, and sixteen crew telemetry readouts have already flatlined. The station's long-range comms beacon has been severed, the corridors are scarred by deep claw gouges, and something called **Specimen X-9** is hunting through the dark.

**Station Vesper 9: The slow fall** blends classic room-by-room text exploration with randomized, guaranteed-solvable item placement, a fog-of-war deck map, and d20 turn-based survival combat.

### Highlights
- **150 unique sectors** laid out across an irregular 13×16 station hull spanning **8 regions** (an open central core and 7 gated wings).
- **Randomized runs:** Every fresh game places all 28 items across guaranteed-reachable regions and verifies full solvability at startup.
- **Relentless hunter:** Specimen X-9 (*The Stalker*) actively prowls unlocked corridors using proximity cues, footsteps, and optional **Motion Tracker** signatures.
- **Turn-based d20 combat:** Roll `d20 + bonus` against AC with critical hits, defensive bracing (AC boost + enemy disadvantage), escape checks, weapons, armor, healing injectors, cryo grenades, and arc flash flares.
- **Fog-of-war blueprint map** and **save/load support** so you can track explored sectors and resume anytime.

---

## Basic Plot Outline

1. **Cold Awakening (Cryo Bay Alpha)**  
   You regain consciousness in freezing darkness as Vesper-9's orbit decays toward the ochre storms below. Early exploration across the habitation, medical, comms, and spine decks reveals frantic warnings, ruined terminals, and a sabotaged distress beacon—no rescue is coming.

2. **The Open Core & First Scavenging**  
   Navigating the unsealed heart of the station, you piece together what happened while gathering weapons, armor, medical supplies, and tools—all while listening for heavy claws in adjacent corridors and avoiding or fighting Specimen X-9.

3. **Breaching the Seven Gated Wings**  
   To reach the surviving escape pod, you must break through a chain of environmental hazards and security locks sealing off the station's outer wings:
   - **Armory Wing** — sealed behind a welded blast door requiring a thermal breach.
   - **Hydroponics Wing** — choked with corrosive bio-spores requiring respirator filtration.
   - **Bio-Vault Wing** — locked behind a Level-4 biometric scanner requiring high-level clearance.
   - **Reactor Core Wing** — flooded with lethal Cherenkov radiation requiring lead-lined shielding.
   - **Command Vault & AI Core** — blocked by superheated plasma vapor requiring cryo-quenching.
   - **Shuttle Hangar Wing** — shut behind an unpowered blast gate requiring a fusion cell. Inside, the main evacuation shuttle already lies wrecked from explosive decompression.
   - **Escape Pod Gantry** — deadlocked by a heavy mechanical bulkhead requiring the commander's physical launch key.

4. **Overriding Quarantine & The Final Launch**  
   One intact emergency pod waits in **Launch Tube 1** inside the Escape Pod Bay, but a **Quarantine Lockdown** blocks ejection. With the navigation override chip recovered from the wrecked shuttle's black box, you can override the console and fire the thrusters—leaving Vesper-9 to burn in the gas giant below, whether Specimen X-9 was slain in the dark or goes down with the hull.

---

## Commands

| Command | Action |
| :--- | :--- |
| `N` / `S` / `W` / `E` | Move North, South, West, or East (full names and `go <dir>` also work) |
| `look` (`l`) | Re-describe the current sector, items, hazards, and exits |
| `take <item>` | Pick up an item |
| `use <item>` | Use a key item on a lock/console, heal, or equip |
| `equip <item>` | Equip a weapon or armor from your inventory |
| `heal` | Quickly use a med-gel injector or nano-stim |
| `examine <item>` | Inspect details of an item |
| `inventory` (`i`) | List carried items |
| `status` (`stats`) | Check HP, AC, equipped gear, and Stalker status |
| `scan` | Check Stalker proximity (more precise with the Motion Tracker) |
| `wait` | Hold still for one turn and listen |
| `map` (`m`) | View the fog-of-war station deck blueprint |
| `save [file]` / `load [file]` | Save or restore progress |
| `help` (`?`) / `quit` (`q`) | Show commands or exit |

**In combat:** `attack` (`a`), `defend` (`d`), `use <item>`, `heal`, or `flee` (`f`).

---

## Building & Running

Requires **JDK 17 or newer**.

### Run from source
```sh
javac -d out src/*.java
java -cp out Main
```

### Package standalone executables
- **macOS:** `./build-mac.sh` (outputs an app bundle and `.command` launcher under `dist/mac/`)
- **Windows:** `build-windows.bat` (outputs a console `.exe` under `dist/windows/`)
