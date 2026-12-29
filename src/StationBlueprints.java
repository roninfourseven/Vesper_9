import java.util.List;

/**
 * Defines the 150 non-square rooms of Station Vesper-9 across a 13x16 blueprint grid,
 * organized into 8 regions (Region 0 open core + 7 gated wings) plus the item catalog.
 */
public final class StationBlueprints {
    public static final int ROWS = 13;
    public static final int COLS = 16;
    public static final int TOTAL_ROOMS = 150;

    public record RoomDef(int row, int col, int regionId, String name, String description) {}

    private StationBlueprints() {}

    public static List<RoomDef> buildRoomDefinitions() {
        return List.of(
                // === ROW 0 (8 rooms: Cryo Pier 0,0..0,3 [R0], Bio-Vault Pier 0,12..0,15 [R3]) ===
                r(0, 0, 0, "Cryo Bay Alpha", "Frosted stasis pods line the curved bulkhead like upright coffins, most with shattered viewports and dark, empty interiors. Yours was the last to fail; red emergency strobes pulse through drifting cryo-mist while the deck shudders from upper-atmosphere drag."),
                r(0, 1, 0, "Decontamination Chamber", "Overhead scrub-nozzles hiss faintly with stale, dry air that smells of ozone and antiseptic. Deep parallel claw gouges score the inner alloy door, as though someone—or something—ripped their way out in seconds."),
                r(0, 2, 0, "Cryo Prep Alcove", "Shattered silver thermal blankets and cracked biometric slates litter the frost-rimed deck plating. A wall-mounted vitals board still displays flatlined telemetry for sixteen crew members who never woke up."),
                r(0, 3, 0, "Forward Stasis Annex", "Rows of dark cryogenic manifolds hum irregularly beneath flickering amber strip lights. Ice crystals flake off ruptured coolant lines with every deep groan of the station's forward hull."),
                r(0, 12, 3, "Bio-Vault Airlock", "Heavy pneumatic seals hiss softly under uneven pressure while yellow quarantine chevrons frame the recessed portal. Someone welded an emergency padlock bar across the outer frame, only for it to be snapped clean in half."),
                r(0, 13, 3, "Specimen Cold Store", "Frost-coated containment cylinders stand blown open from the inside out, dripping dark amber preservative across the grating. Shattered sensor tags blink helplessly in the pooling fluid."),
                r(0, 14, 3, "Pathogen Containment", "Reinforced laminated glass partitions lie splintered across a sterile stainless floor, trailing frost toward the vents. A muted klaxon pulses behind a scratched warning placard: LEVEL-4 BIOLOGICAL ISOLATION."),
                r(0, 15, 3, "Bio-Vault Inner Sanctum", "Pale violet UV decontamination lamps bathe the chamber in eerie cold light. At the far corner, an untouched armored emergency locker stands bolted beneath a cracked genetic-containment console."),

                // === ROW 1 (14 rooms: R0 1,0..1,4 | R5 1,6..1,9 | R3 1,11..1,15) ===
                r(1, 0, 0, "Crew Quarters North", "Narrow steel bunks sit unmade with personal blankets stiffened by the biting cold. Family holograms lie face-down beside dead tablets, abandoned mid-sentence during the first evacuation siren."),
                r(1, 1, 0, "Crew Washroom", "Spiderwebbed mirrors reflect pulsing red strobe light across frost-slicked ceramic tiles. A slow drip from an overhead shower head echoes like a metronome in the dead silence."),
                r(1, 2, 0, "Medical Triage Ward", "Overturned surgical trays and scattered bandages litter the blood-smeared deck plating. A cracked diagnostic monitor loops a faint, rhythmic flatline tone in the shadows beside an empty gurney."),
                r(1, 3, 0, "Trauma Operating Bay", "Articulated robotic suture arms hang frozen like metal spiders above a stained operating table. Overhead surgical floodlights buzz faintly, casting harsh shadows across discarded bone saws."),
                r(1, 4, 0, "Pharmacy Dispensary", "Shattered safety-glass cabinets spill empty auto-injector casings and crushed pill vials across the grated floor. Someone ransacked the stimulant shelves in a desperate hurry, leaving only broken lockboxes."),
                r(1, 6, 5, "AI Server Gallery", "Towering optical server blades blink with frantic crimson diagnostic LEDs down two narrow aisles. Cooling fans whine unevenly, drowning out the faint metallic click of failing relays."),
                r(1, 7, 5, "Quantum Core Node", "Sub-zero helium pipes wrap around a suspended crystalline processor column glowing pale cyan. Frost feathers the catwalk railing where stray static arcs snap against your boots."),
                r(1, 8, 5, "Bridge Vault Archive", "Encrypted titanium black-box drives line recessed fireproof shelves behind heat-blistered glass. A half-erased terminal log warns: TELEMETRY CORRUPTED — DO NOT VENT CORE."),
                r(1, 9, 5, "Captain's Ready Room", "A heavy oak-veneer command desk lies split cleanly down the middle, scattering star charts and brass insignia across the floor. A framed photograph of Station Vesper-9 hangs crooked beside a shattered coffee mug."),
                r(1, 11, 3, "Quarantine Observation", "Tinted observation windows overlook empty stainless restraint tables and snapped leather-weave harnesses. Deep fingernail scratches scar the sill on this side of the glass."),
                r(1, 12, 3, "Virology Wet Lab", "Broken centrifuges and spilled agar dishes crunch softly beneath your boots in the dim amber glow. Dark tendrils of dried bio-sludge stain the sink drains and fume hoods."),
                r(1, 13, 3, "Cryo-Tissue Bank", "Wraithlike plumes of liquid nitrogen vapor spill lazily from ruptured stainless storage dewars. Frozen sample racks rattle lightly whenever the station lists deeper into the gravity well."),
                r(1, 14, 3, "Xeno-Autopsy Suite", "Suspended halogen lamps sway like pendulums above deep, jagged talon gouges carved straight through an alloy dissection slab. Whatever they brought aboard did not stay dead on the table."),
                r(1, 15, 3, "Incinerator Chute", "Charred bio-hazard bags and melted sample canisters choke the mouth of a blackened thermal disposal shaft. The faint stench of burnt chitin and scorched insulation lingers in the stagnant air."),

                // === ROW 2 (15 rooms: R0 2,0..2,5 | R5 2,6..2,9 | R0 2,10..2,12 | R3 2,13..2,14) ===
                r(2, 0, 0, "Crew Quarters South", "Toppled storage trunks block half the narrow aisle between cold steel bunks. Faint metallic scraping echoes somewhere inside the ventilation shafts right above your head."),
                r(2, 1, 0, "Rec Lounge", "Uprooted synth-leather booths surround a frozen holo-chess table whose pieces still hover in mid-game. A cracked wall screen loops a silent corporate safety video beneath drifting dust."),
                r(2, 2, 0, "Mess Hall", "Half-eaten ration trays sit petrified in sub-zero silence along bolted steel tables. Across the far bulkhead, someone smeared a desperate warning in thick hydraulic oil: DON'T TRUST THE DARK."),
                r(2, 3, 0, "Galley Kitchen", "Hanging steel ladles and heavy skillets clink softly together with each shudder of the station's decaying orbit. Freezer doors hang wide open, leaking grey frost across the greasy tile floor."),
                r(2, 4, 0, "Food Cold Locker", "Thick rime ice coats steel wire racks packed with vacuum-sealed ration bricks and burst synth-milk cartons. Your breath plumes white under the single dying bulb above the door."),
                r(2, 5, 0, "North Atrium", "A high-ceilinged vaulted junction linking the habitation decks to the inner science corridors. Shattered acoustic ceiling tiles litter the floor beneath a bent directional signpost."),
                r(2, 6, 5, "Tactical Holo-Room", "A cracked circular projection table flickers with a glitching amber wireframe of Station Vesper-9. Red hull-breach markers blink steadily across the outer piers as orbit continues to decay."),
                r(2, 7, 5, "Command Nexus", "The bridge lies in ruin; dead holographic displays hang like ghosts above the captain's empty chair. Proximity alarms whine through a single surviving speaker as ochre stormlight leaks through the forward slit."),
                r(2, 8, 5, "Vault Foyer", "Reinforced blast shutters frame the southern archway of the Command Vault, scarred by frantic plasma burns. Scorched bootprints lead inward toward the bridge before vanishing in dark splatters."),
                r(2, 9, 5, "Executive Briefing Room", "Overturned leather chairs ring a long frosted-glass conference table etched with frantic distress codes. An empty coffee carafe lies shattered beside a torn orbital decay report."),
                r(2, 10, 0, "Science Corridor North", "Shattered sample vials and cracked microscope slides crunch beneath your boots. A flickering wall terminal repeats in silent amber text: CONTAINMENT BREACH — BIOMETRIC LOCKDOWN ENGAGED."),
                r(2, 11, 0, "Genetics Staging Lab", "Empty reinforced specimen cages line the north wall, their thick alloy bars bent violently outward. Shredded insulation hangs from a torn ceiling panel where something climbed into the ducts."),
                r(2, 12, 0, "Bio-Wing Checkpoint", "A dead-red biometric scanner guards the heavy armored portal leading East into the Bio-Vault. Dried handprints smear the security glass beside an abandoned security clipboard."),
                r(2, 13, 3, "Quarantine Lab", "Heavy reinforced glass divides the room into two silent halves, shattered cleanly from the inside out. Broken containment shackles dangle beneath swaying amber emergency lamps."),
                r(2, 14, 3, "Specimen Storage", "Rows of blackened stasis jars line the tall shelves, their paper labels corroded by spilled preservative fluid. Deep claw marks trail up the bulkhead and vanish into a ruptured ceiling grate."),

                // === ROW 3 (13 rooms: R0 3,1..3,13) ===
                r(3, 1, 0, "Laundry & Linens", "Overturned industrial pressure washers block half the narrow service aisle, leaking soapy ice across the grating. Damp crew coveralls hang frozen stiff from overhead drying rails."),
                r(3, 2, 0, "Crew Locker Annex", "Dented personal lockers hang ajar, spilling spare flight patches, cracked helmets, and personal keepsakes. Someone pried open the emergency locker at the end with a heavy crowbar."),
                r(3, 3, 0, "Port Transit Tube", "Distant metallic groans ripple down the ribbed alloy corridor like whalesong through deep water. Emergency floor strips pulse faintly along the curved steel walls."),
                r(3, 4, 0, "Hydro-Pipe Manifold", "Cold condensation drips rhythmically from massive insulated water-reclamation trunks overhead. Dark puddles shimmer across the grated catwalk, amplifying every footstep."),
                r(3, 5, 0, "Upper Spine North", "Showers of blue sparks cascade from torn overhead conduits, briefly strobing the long empty hall. Thick bundles of severed power cable coil across the deck like dead serpents."),
                r(3, 6, 0, "Telemetry Sub-Hub", "Tall wall racks of blinking telemetry blades hum with dying backup battery power. A handful of cooling fans rattle noisily against their dust-choked housings."),
                r(3, 7, 0, "Sensor Relay Hall", "Tangled bundles of glowing fiber-optic cabling spill from pried-open deck floor plates. Someone tore through the maintenance sub-floor looking for spare relays or hiding from pursuit."),
                r(3, 8, 0, "Vault Thermal Approach", "Superheated plasma vapor vents hiss fiercely around the reinforced bulkhead leading North. The deck plating radiates blistering heat that fogs the edges of your visor."),
                r(3, 9, 0, "Auxiliary Comms Alcove", "Dead headset rigs dangle from wall jacks above a cracked analog switchboard. A half-rewound magnetic tape reel clicks faintly, looping static."),
                r(3, 10, 0, "Comms Array", "Static roars softly from the long-range subspace transceiver in the dark. Its main distress-beacon trunk cables were hacked cleanly through with a fire axe—someone made sure no rescue ship would come."),
                r(3, 11, 0, "Signal Processing Bay", "Green oscilloscope traces spike with jagged interference patterns from the gas giant's magnetosphere. Cracked acoustic baffles peel away from the vibrating bulkheads."),
                r(3, 12, 0, "Starboard Observation", "Through a towering reinforced viewport, swirling ochre storms and lightning arcs fill the void below. Station Vesper-9's jagged shadow races across the cloud tops as its orbit sinks lower."),
                r(3, 13, 0, "East Observatory Alcove", "Heavy armored storm shutters sit jammed half-drawn across a cracked panoramic star-glass pane. Frost creeps inward from the strained seal while amber lightning flickers outside."),

                // === ROW 4 (11 rooms: R0 4,2..4,12) ===
                r(4, 2, 0, "Port Service Gallery", "Narrow grated catwalks suspend you above dark structural hull ribs and swaying conduit bundles. Cold drafts rise from the abyss beneath the floor plating."),
                r(4, 3, 0, "Suit Maintenance Bay", "Empty EVA harness racks swing gently on corroded chains like iron gallows. Scorched patch kits and punctured oxygen bladders lie strewn across the repair bench."),
                r(4, 4, 0, "Security Checkpoint West", "Shattered safety glass crunches inside a deserted badge-check booth blocking the corridor. A dropped security baton holster hangs empty from an overturned swivel chair."),
                r(4, 5, 0, "Central Junction North", "Four-way directional paint stripes peel upward from the deck in the freezing ventilation draft. Dented evacuation barrels sit stacked clumsily near the corner."),
                r(4, 6, 0, "Data Conduit Crawl", "Low structural ceiling beams force you to duck past hissing pneumatic message tubes. Dust motes dance wildly in the beam of dying amber wall sconces."),
                r(4, 7, 0, "Central Spine", "The grand central transit artery of Station Vesper-9, bathed in stuttering red and amber strobe light. Abandoned luggage trolleys and scattered manifest sheets line the wide steel deck."),
                r(4, 8, 0, "Life Support Monitor", "O2 scrubber gauges flicker erratically between low yellow and critical crimson across the main board. A low warning chime sounds once every ten seconds like a failing heartbeat."),
                r(4, 9, 0, "Environmental Control", "Thick white frost rims the massive air-circulation turbines humming behind wire safety cages. Freezing gusts sweep across the room whenever a damper valve cycles."),
                r(4, 10, 0, "Central Junction East", "Black soot fans outward across the ceiling from a blown high-voltage junction box. The acrid tang of melted copper wire and ozone hangs heavy here."),
                r(4, 11, 0, "Botanical Airlock Prep", "Faded yellow spore-warning decals plaster the bulkhead leading toward the eastern gardens. Stray green tendrils have forced their way through the cracked floor seams."),
                r(4, 12, 0, "Starboard Service Hall", "Discarded steel tool carts sit wedged tightly against a buckled outer wall panel. Faint groaning echoes through the hull ribs as atmospheric turbulence buffets the starboard wing."),

                // === ROW 5 (16 rooms: R1 5,0..5,3 | R0 5,4..5,11 | R2 5,12..5,15) ===
                r(5, 0, 1, "Heavy Ordnance Vault", "Reinforced munitions crates lie pried wide open, brass shell casings scattered across the steel grating. Deep dents mark the armored ceiling where stray ricochets struck during a panicked firefight."),
                r(5, 1, 1, "Firing Range", "Pockmarked ballistic silhouettes hang shredded from overhead tracks at the far end of the darkened bay. Spent kinetic slugs and burnt powder residue coat the concrete-composite firing line."),
                r(5, 2, 1, "Tactical Briefing", "A backlit wall schematic of Vesper-9 is pinned with red security markers circling the Bio-Vault and Central Spine. Half-drunk coffee thermoses stand beside crumpled squad rosters."),
                r(5, 3, 1, "Armory Vestibule", "Empty weapon racks gleam faintly in the amber glow—whoever held this room took everything they could carry, except a fallen security officer slumped motionless in the corner."),
                r(5, 4, 0, "Armory Approach", "Thick carbon scorch marks and desperate weld seams frame the heavy blast bulkhead separating this hall from the West. Spent plasma-torch stubs litter the floor at its base."),
                r(5, 5, 0, "Deck 5 Transit West", "Emergency floor strip-lights pulse in sequence toward the Central Spine like a runway in fog. Scuffed bootprints streak the dust in both directions."),
                r(5, 6, 0, "Crew Chapel", "Quiet rows of bolted metal pews sit beneath a cracked frosted skylight looking into empty stars. A handful of battery-powered votive candles still glow faintly on the small altar."),
                r(5, 7, 0, "Central Hub Plaza", "A wide octagonal concourse scarred by frantic evacuation footprints and abandoned supply packs. A toppled bronze station crest lies cracked down the center of the terrazzo deck."),
                r(5, 8, 0, "Station Archive Desk", "Paper cargo manifests and shattered optical data discs drift across the curved reception counter. A desktop nameplate reads: LOGISTICS & RECORDS — DECK 5."),
                r(5, 9, 0, "Quartermaster Annex", "Empty plastic supply bins hang open on tilting steel shelving along both walls. Clipboard checklists flutter slightly in the cold draft coming off the Spine."),
                r(5, 10, 0, "Deck 5 Transit East", "Torn strips of yellow bio-hazard tape cling loosely to knocked-over corridor stanchions. A fine coat of pale green pollen dusts the deck plates."),
                r(5, 11, 0, "Hydroponics Threshold", "Dense emerald-green spore mist seeps around the sealed blast door to the East, frosting the rubber gaskets. Faint rustling stirs behind the vents beyond the seal."),
                r(5, 12, 2, "Hydroponics Airlock", "Vines as thick as mooring cables have pried open the overhead ventilation ducts inside the airlock. Humid, earthy air thick with sweet rot hits your visor filters."),
                r(5, 13, 2, "Arboretum Walkway", "Bioluminescent ferns pulse dimly in ghostly blue-green waves above flooded hydroponic nutrient troughs. Water laps softly against the rusted catwalk supports."),
                r(5, 14, 2, "Oxygenation Canopy", "Towering mutated kelp stalks sway silently in artificial violet grow-lamp twilight. Droplets of condensation patter down from broad leaves like slow rain."),
                r(5, 15, 2, "Canopy Control Deck", "Velvety moss creeps across dead irrigation consoles overlooking the dark overgrown jungle below. Cracked glass gauges glow faintly with algae-tinted backup light."),

                // === ROW 6 (12 rooms: R1 6,0..6,3 | R0 6,6..6,9 | R2 6,12..6,15) ===
                r(6, 0, 1, "Riot Gear Locker", "Cracked polycarbonate riot shields and tangled shock harnesses hang crooked on steel wall hooks. One helmet sits on the bench with its visor smashed inward."),
                r(6, 1, 1, "Armory Maintenance", "Sharp weapon-cleaning solvent scents the cold air beside a cluttered steel workbench. Disassembled rifle springs and oiled rags sit neatly laid out as if the armorer vanished mid-shift."),
                r(6, 2, 1, "Brig Cells", "Force-field emitters lie burned out in blackened sockets; one barred cell door stands bent violently off its steel hinges. A solitary tin cup rests upright on the cold bunk inside."),
                r(6, 3, 1, "Security Office", "Shattered CRT and flat-panel monitors display frozen CCTV frames of something huge crossing Sector 2. Empty ammo boxes clutter the floor around an overturned duty desk."),
                r(6, 6, 0, "Ventilation Shaft Alpha", "Warm, metallic drafts carry distant groans and hollow echoes up from the lower engineering decks. Heavy grated fan blades spin lazily overhead on momentum alone."),
                r(6, 7, 0, "Central Lift Lobby", "Twin armored elevator doors stand wedged apart by a steel pry-bar over an empty black vertical shaft. Looking down reveals only drifting smoke and severed guide cables."),
                r(6, 8, 0, "Damage Control Center", "Wall-sized hull-integrity schematics flash angry crimson across half the station's outer wings. Emergency seal indicators blink out one by one as pressure drops."),
                r(6, 9, 0, "Relay Routing Bay", "Thick yellow high-current power trunks snake out of open floor hatches into the main spine. A faint electrical hum vibrates through the soles of your boots."),
                r(6, 12, 2, "Seed Vault", "Frost-sealed stainless drawers of heirloom crop seeds line a quiet alcove choked with dry tendrils. Several drawers stand pulled open, their foil packets torn apart."),
                r(6, 13, 2, "Compost & Recycling", "Warm organic rot steams slowly beneath rusted mechanical shredders and stalled conveyor belts. The heavy, sweet stench of decaying biomass clings to the humid air."),
                r(6, 14, 2, "Spore Research Lab", "Broken glass petri plates glow faintly with eerie bioluminescent mold cultures across overturned lab benches. A sticky yellow film coats the emergency eye-wash station."),
                r(6, 15, 2, "East Hull Greenhouse", "Thick armored conservatory glass frames the storm-wracked ochre clouds of the gas giant outside. Shattered ceramic planters spill dark soil across the curved observation deck."),

                // === ROW 7 (12 rooms: R1 7,0..7,2 | R0 7,5..7,10 | R2 7,13..7,15) ===
                r(7, 0, 1, "EVA Weapon Cache", "Magnetic zero-G rifle mounts stand mostly stripped beside open vacuum-sealed transit cases. Foam weapon cutouts lie scattered across the deck like puzzle pieces."),
                r(7, 1, 1, "Guard Ready Room", "Half-full cold coffee mugs sit untouched beside overturned tactical folding chairs. A wall dartboard has three steel darts clustered tightly in the bullseye."),
                r(7, 2, 1, "Munitions Hoist", "A jammed cargo dumbwaiter hangs crooked partway down an unlit vertical service shaft. Frayed steel hoist cables creak softly whenever the station shudders."),
                r(7, 5, 0, "Port Mid-Deck", "Creaking hull plates groan deeply as upper-atmosphere drag claws at the outer superstructure. Rivets pop faintly along the curved starboard seam."),
                r(7, 6, 0, "Lower Spine North", "Overhead chiller pipes sweat icy condensation onto the ribbed alloy deck below. Red strobe reflections stretch across wet patches like spilled oil."),
                r(7, 7, 0, "Turbine Sub-Station", "Massive backup flywheels spin down slowly inside steel housings with a low, mournful whine. The air vibrates gently against your chest."),
                r(7, 8, 0, "Diagnostics Corridor", "Wall-mounted fault boards blink rhythmic amber distress patterns down the dark hallway. Cracked glass covers hang open over tripped circuit breakers."),
                r(7, 9, 0, "Cryo Coolant Return", "Frosted insulated manifolds throb with erratic pressure surges that rattle the pipe clamps. White vapor hisses from a hairline crack along the flange."),
                r(7, 10, 0, "Starboard Mid-Deck", "Empty green oxygen canisters roll slowly back and forth across the tilted steel floor. Scuffed emergency arrows point endlessly toward a blocked stairwell."),
                r(7, 13, 2, "Nutrient Pump Room", "Stagnant green algae water pools ankle-deep around humming submersible circulation pumps. Thick rubber hoses snake across the slick deck like eels."),
                r(7, 14, 2, "Pollen Filtration Bay", "Clogged HEPA filter cartridges sag heavily inside torn stainless ducting, crusted in amber dust. A broken fan housing clatters softly in the draft."),
                r(7, 15, 2, "Soil Synthesis Annex", "Heavy canvas bags of sterilized lunar regolith lie slit open beside spilled mineral trays. Footprints tracked through the grey grit trail back toward the airlock."),

                // === ROW 8 (12 rooms: R0 8,1..8,4 | R0 8,6..8,9 | R0 8,11..8,14) ===
                r(8, 1, 0, "Waste Compactor", "Rusted hydraulic rams loom motionless over a deep pit of shredded alloy and crushed bio-containers. The stench of rot and burnt copper hangs thick in the stagnant air."),
                r(8, 2, 0, "Scrap Sorting Bay", "Jagged heaps of twisted hull plating and burnt bulkhead doors block all but a narrow winding footpath. Sharp metal edges gleam dully in the strobe light."),
                r(8, 3, 0, "Maintenance Shaft", "A cramped, oil-slicked service tunnel choked with hanging power cables and discarded toolkits. Someone dropped heavy gear here mid-sprint and never came back for it."),
                r(8, 4, 0, "Coolant Junction", "Frosted high-pressure pipes groan under erratic surges as cold vapor leaks across the grated floor. The sharp tang of ozone and burnt insulation stings your nose."),
                r(8, 6, 0, "Lower Spine South", "Pulsing red emergency strobes reflect off thin dark puddles of leaked hydraulic fluid. Distant metallic thuds echo up from the station's lower keel."),
                r(8, 7, 0, "Power Distribution Hub", "High-voltage copper busbars crackle menacingly behind scorched polycarbonate safety shields. Ozone crackles in the air with every power dip."),
                r(8, 8, 0, "Structural Bracing Bay", "Massive cross-braced titanium struts groan loudly under shifting gravitational shear. Dust shakes loose from overhead welds whenever the thrusters misfire."),
                r(8, 9, 0, "Sub-Deck Access", "Worn steel access ladders descend toward the station's heavy industrial keel plating. Handrails feel slick with grease and icy condensation."),
                r(8, 11, 0, "Freight Staging North", "Strapped hydraulic pallet jacks sit abandoned beneath swaying overhead chain hoists. Stenciled crate numbers fade into the gloom along the far bulkhead."),
                r(8, 12, 0, "Container Manifest Office", "Water-stained clipboards and shattered barcode scanners litter a tilted metal supervisor's desk. A dry-erase board lists overdue cargo shuttles from three weeks ago."),
                r(8, 13, 0, "Orbital Cargo Annex", "Unsealed poly-alloy supply crates spill coiled EVA tether cables and bubble-wrap across the deck. Something heavy dragged one of the crates straight into the shadows."),
                r(8, 14, 0, "Bulkhead Storage", "Tall stacks of spare rubber pressure gaskets and hull patches lean precariously against the outer bulkhead. A single dropped wrench gleams beside the doorway."),

                // === ROW 9 (12 rooms: R0 9,2..9,13) ===
                r(9, 2, 0, "Machine Shop", "Heavy engine lathes and CNC milling cutters sit dark beneath a grey sheen of fine aluminum dust. Half-machined titanium couplings remain clamped in the chucks."),
                r(9, 3, 0, "Welding Alcove", "Spent slag heaps, blackened gloves, and empty argon cylinders clutter the scorched steel floor. Faint arc-burn patterns scar the protective welding curtains."),
                r(9, 4, 0, "Reactor Atrium", "Thick lead-lined shielding surrounds the southern bulkhead. Through a narrow tinted observation slit, blinding blue Cherenkov radiation pulses rhythmically beyond the sealed door."),
                r(9, 5, 0, "Engineering Concourse", "Faded yellow-and-black hazard stripes guide crews between the reactor wing and central spine. Overhead signage flickers: RADIATION SUIT MANDATORY BEYOND SECTOR 9-4."),
                r(9, 6, 0, "Gyroscope Stabilizer", "A massive spinning stabilization ring hums uneasily inside its heavy steel gimbal cage. Each wobble sends a low vibration humming through your jawbone."),
                r(9, 7, 0, "Keel Corridor West", "Low-clearance overhead conduits rattle violently whenever the station's attitude thrusters misfire. You have to hunch slightly beneath sagging pipe hangers."),
                r(9, 8, 0, "Keel Corridor East", "Warning klaxons pulse silently while broken red emergency beacons spin lifelessly overhead. Deep gouges scar the deck plates where heavy machinery broke its moorings."),
                r(9, 9, 0, "Cargo Spine Approach", "Thick rubber forklift tracks score the scuffed deck paint leading toward the starboard flight bays. Dropped cargo straps lie tangled near the corner."),
                r(9, 10, 0, "Docking Control Booth", "Tinted angled observation windows overlook empty magnetic mooring clamps and dark vacuum. A coffee-stained flight log rests open beside dead airlock switches."),
                r(9, 11, 0, "Docking Airlock", "Heavy armored pressure doors mark the southern approach to the flight bays. Beside the blast gate, an open power relay box hangs dark and stripped of its main fuse."),
                r(9, 12, 0, "Cargo Inspection Bay", "X-ray scanner arches stand dark above overturned customs inspection tables. Confiscated canisters and torn packing foam clutter the concrete-composite floor."),
                r(9, 13, 0, "Fuel Line Manifold", "Thick crimson hydrazine feed pipes hiss softly along the starboard bulkhead. A faint chemical sweetness seeps past a corroded pressure gauge."),

                // === ROW 10 (12 rooms: R4 10,1..10,4 | R0 10,6..10,9 | R6 10,11..10,14) ===
                r(10, 1, 4, "Primary Heat Exchanger", "Scalding clouds of white steam vent beside glowing tungsten radiator fins along the core wall. Heat shimmers visibly above the grated walkway."),
                r(10, 2, 4, "Reactor Control Gallery", "Thick green-tinted lead-glass windows overlook the dazzling blue chasm of the main core. Control rods sit jammed halfway down on the blinking mimic board."),
                r(10, 3, 4, "Reactor Core", "A deafening electromagnetic hum vibrates straight through your boots. The cracked containment shroud bathes the narrow steel catwalk in lethal, blinding blue Cherenkov light."),
                r(10, 4, 4, "Radiation Buffer Lock", "Automated decontamination showers sputter weak, rusty mist inside a thick lead-walled vestibule. Dosimeter badges clipped to the wall have turned pitch black."),
                r(10, 6, 0, "Thruster Fuel Sump", "The sharp, dizzying chemical tang of hypergolic propellant hangs thick in the stagnant air. Dark residue pools beneath leaky valve stems along the wall."),
                r(10, 7, 0, "Aft Spine Terminal", "Heavy steel bulkheads taper inward toward the station's narrow lower keel. A rusted ladder leads nowhere, ending against a welded hull plate."),
                r(10, 8, 0, "Emergency Battery Bank", "Long rows of swollen lithium-sulfur backup cells hum faintly behind wire safety grates. Acidic crust blooms around two ruptured battery terminals."),
                r(10, 9, 0, "Ballast Trim Room", "Sloshing fluid inside massive ballast tanks groans softly as Vesper-9 lists deeper into the storm. Pressure needles quiver near the red zone."),
                r(10, 11, 6, "Hangar Blast Vestibule", "Massive armored blast doors frame the wide hangar entrance beside flickering overhead floodlights. Scorched blast marks cross the concrete-alloy threshold."),
                r(10, 12, 6, "Cargo Bay", "Towering steel freight crates have broken loose from their magnetic floor locks, forming a dark maze of narrow steel canyons. Distant metallic thuds echo from the shadows."),
                r(10, 13, 6, "Orbital Crane Deck", "An enormous yellow overhead gantry crane hangs frozen mid-swing above crushed shipping containers. Heavy steel chains sway slowly like pendulums."),
                r(10, 14, 6, "Flight Prep Alcove", "Bright orange EVA flight suits hang neatly inside open crew lockers beside cracked helmet visors. Flight checklists remain clipped to the locker doors."),

                // === ROW 11 (9 rooms: R4 11,0..11,2 | R0 11,7..11,8 | R6 11,12..11,14 | R7 11,15) ===
                r(11, 0, 4, "Auxiliary Conduit", "A narrow emergency crawlway tucked behind the thick reactor shielding. Untouched by the chaos above, a backup power rack sits bolted tightly to the bulkhead."),
                r(11, 1, 4, "Magnetic Containment Ring", "Superconducting coils crackle with stray violet-blue arcs along the curved maintenance catwalk. Metallic dust dances upward along the magnetic field lines."),
                r(11, 2, 4, "Turbine Generator Bay", "A towering steam turbine shudders unevenly inside its bolted casing as reactor output fluctuates. Hot oil scents the roaring air."),
                r(11, 7, 0, "Keel Observation Slit", "Through thick, scarred quartz glass, amber lightning arcs endlessly across the swirling cloud deck below. The gas giant's horizon curves ominously close."),
                r(11, 8, 0, "Lower Hull Crawlspace", "Riveted structural hull ribs and frost-covered outer plating creak loudly under rising atmospheric pressure. Every vibration hums straight into your hands."),
                r(11, 12, 6, "Shuttle Hangar", "The evacuation shuttle lies crumpled violently against the launch rails, its hull torn open by explosive decompression. Inside the ruined cockpit, a black-box terminal blinks steadily."),
                r(11, 13, 6, "Refueling Gantry", "Severed cryogenic umbilical hoses writhe slightly on the deck, hissing with freezing nitrogen vapor. Puddles of frost coat the launch apron."),
                r(11, 14, 6, "Launch Gate Checkpoint", "A heavy armored gantry bulkhead seals off the Escape Pod wing to the East. Beside the keyhole housing, green standby LEDs await a physical command token."),
                r(11, 15, 7, "Escape Gantry Corridor", "Emergency green floor chevrons pulse brightly down the narrow pressurized launch pier. The air smells sharp and clean—the escape systems are still on independent battery."),

                // === ROW 12 (4 rooms: R4 12,0..12,1 | R7 12,14..12,15) ===
                r(12, 0, 4, "Deep Core Sump", "Glowing pale-blue coolant drips slowly into a lead-shielded reservoir at the lowest tip of the reactor wing. Heat rises in shimmering waves from the grate."),
                r(12, 1, 4, "Emergency Scram Bunker", "Thick blast doors protect a dead manual reactor-shutdown lever welded inside a glass box. Handwritten emergency scram numbers are scrawled across the steel wall."),
                r(12, 14, 7, "Pod Boarding Prep", "Pressurized EVA umbilical latches stand ready beside untouched survival ration lockers and emergency beacons. Everything here waited for crew who never arrived."),
                r(12, 15, 7, "Escape Pod Bay", "One intact emergency pod rests in Launch Tube 1, its thruster hatches primed and trembling for ejection. Beside the open hatch, a red quarantine lockdown console pulses in the dark.")
        );
    }

    private static RoomDef r(int row, int col, int regionId, String name, String description) {
        return new RoomDef(row, col, regionId, name, description);
    }
}
