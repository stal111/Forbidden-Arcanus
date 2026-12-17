import json, os, glob

OUT = 'neoforge/src/main/resources/assets/forbidden_arcanus/forbiddenmicon/'
FA = 'forbidden_arcanus:'
C = ('crafting', None)


def R(name):
    return ('ritual', FA + name)


E = {}


def entry(id, category, pages, icon=None, items=(), title=None):
    E[id] = dict(category=category, icon=icon or FA + id, items=list(items), pages=pages, title=title)


IMPORTANCE = [
    'darkstone', 'arcane_crystal', 'stella_arcanum', 'runic_stone', 'edelwood_log', 'aurum_log', 'soulless_sand', 'fungyss',
    'dragon_scale', 'yellow_orchid', 'nipa', 'cherry', 'bat_wing', 'tentacle',
    'deorum_ingot', 'mundabitur_dust', 'stellarite_piece', 'soul', 'dark_matter', 'aureal_bottle', 'rune', 'asterite', 'stygian_steel_ingot',
    'corrupted_arcane_crystal', 'dark_nether_star', 'xpetrified_orb', 'spawner_scrap', 'ender_pearl_fragment', 'apply_modifier_smithing_template',
    'edelwood_oil', 'arcane_bone_meal', 'purifying_soap', 'rotten_leather',
    'darkstone_pedestal', 'arcane_crystal_obelisk', 'clibano_core', 'utrem_jar', 'quantum_injector', 'black_hole',
    'essence_cauldron', 'magical_farmland', 'decorations',
    'deorum_sword', 'magic_wand', 'draco_arcanus_sword', 'draco_arcanus_chestplate', 'tyr_chestplate',
    'spectral_eye_amulet', 'soul_extractor', 'quantum_catcher', 'edelwood_bucket', 'slimec_pickaxe', 'obsidian_skull_shield',
    'boom_arrow', 'soul_looting', 'anchored',
    'hephaestus_forge', 'iron_blacksmith_gavel', 'essences', 'test_tube', 'enhancers', 'forge_tiers', 'item_modifiers',
    'eternal_stella', 'smelter_prism', 'terrastomp_prism', 'sea_prism', 'whirlwind_prism', 'ferrognetic_mixture',
    'soul_binding_crystal']


entry('darkstone', 'nature', [
    "Darkstone is the dark rock found deep underground, close to bedrock. It comes in many building blocks, and some "
    "of them are used to build the Hephaestus Forge and the Clibano.",
    ('crafting', FA + 'polished_darkstone')],
    items=[FA + 'darkstone_slab', FA + 'darkstone_stairs', FA + 'darkstone_wall', FA + 'polished_darkstone', FA + 'polished_darkstone_slab', FA + 'polished_darkstone_stairs', FA + 'polished_darkstone_wall', FA + 'polished_darkstone_button', FA + 'polished_darkstone_pressure_plate', FA + 'chiseled_polished_darkstone', FA + 'gilded_chiseled_polished_darkstone', FA + 'polished_darkstone_bricks', FA + 'polished_darkstone_brick_slab', FA + 'polished_darkstone_brick_stairs', FA + 'polished_darkstone_brick_wall', FA + 'cracked_polished_darkstone_bricks', FA + 'tiled_polished_darkstone_bricks', FA + 'arcane_polished_darkstone', FA + 'arcane_polished_darkstone_slab', FA + 'arcane_polished_darkstone_stairs', FA + 'arcane_polished_darkstone_wall', FA + 'chiseled_arcane_polished_darkstone', FA + 'arcane_polished_darkstone_pillar', FA + 'arcane_polished_darkstone_rod', FA + 'gilded_darkstone', FA + 'arcane_chiseled_darkstone', FA + 'runic_chiseled_polished_darkstone', FA + 'arcane_dark_stone'])
entry('runic_stone', 'nature', [
    "Runic Stone glows faintly in the deepest layers of the world, below y=2. Mined without Silk Touch it gives a Rune. "
    "Deepslate and darkstone versions exist too."],
    items=[FA + 'runic_deepslate', FA + 'runic_darkstone'])
entry('arcane_crystal', 'nature', [
    "Arcane Crystal Ore glows in the dark from the bottom of the world (y=-64) up to y=14, most commonly around y=-25. It drops Arcane "
    "Crystals, the main source of Aureal, and sometimes a few Arcane Crystal Dust Specks. Nine specks make one Arcane Crystal Dust.",
    "Arcane Crystals come from Arcane Crystal Ore. Nine make an Arcane Crystal Block; two blocks on top of arcane "
    "polished darkstone form an Arcane Crystal Obelisk."],
    items=[FA + 'arcane_crystal_ore', FA + 'deepslate_arcane_crystal_ore', FA + 'arcane_crystal_dust', FA + 'arcane_crystal_dust_speck', FA + 'arcane_crystal_block'])
entry('corrupted_arcane_crystal', 'items', [
    "Corrupted Arcane Crystals are arcane crystals twisted by dark magic. They are made at the Hephaestus Forge as a "
    "Corrupted Arcane Crystal Block, which breaks down into nine corrupted crystals.", R('corrupted_arcane_crystal_block')],
    items=[FA + 'corrupted_arcane_crystal_block'])
entry('stella_arcanum', 'nature', [
    "Stella Arcanum is a rare, unstable block found between y=-63 and y=42. It explodes when broken, so step back "
    "after the last hit. It needs a diamond pickaxe or better and drops Stellarite Pieces."])
entry('stellarite_piece', 'items', [
    "Stellarite Pieces drop from Stella Arcanum. They also repair deorum tools."],
    items=[FA + 'stellarite_block'])
entry('edelwood_log', 'nature', [
    "Edelwood trees grow in Dark Forests: hollow, twisted trunks with a carved face on top and small branches that "
    "drop Edelwood Sticks.",
    "To grow your own, use a Corrupt Soul on an Oak Sapling or a Dead Bush. It turns into a Growing Edelwood, which "
    "becomes an Edelwood tree on its own in the light, faster with bone meal.",
    "Oily logs can be tapped with an empty Glass Bottle for Edelwood Oil. Smelting a log gives Dark Matter.",
    "Edelwood planks make a full wood set with boats. Arcane edelwood planks, doors and trapdoors are a magical variant."],
    items=[FA + 'edelwood_slab', FA + 'edelwood_stairs', FA + 'edelwood_fence', FA + 'edelwood_fence_gate', FA + 'edelwood_door', FA + 'edelwood_trapdoor', FA + 'edelwood_button', FA + 'edelwood_pressure_plate', FA + 'edelwood_boat', FA + 'edelwood_chest_boat', FA + 'arcane_edelwood_planks', FA + 'arcane_edelwood_door', FA + 'arcane_edelwood_trapdoor', FA + 'carved_edelwood_log', FA + 'edelwood_branch', FA + 'growing_edelwood', FA + 'edelwood_stick', FA + 'edelwood_planks'])
entry('aurum_log', 'nature', [
    "Aurum trees grow in Flower Forests. Some of their leaves are nuggety: breaking them can drop Gold Nuggets."],
    items=[FA + 'aurum_wood', FA + 'stripped_aurum_log', FA + 'stripped_aurum_wood', FA + 'aurum_slab', FA + 'aurum_stairs', FA + 'aurum_fence', FA + 'aurum_fence_gate', FA + 'aurum_door', FA + 'aurum_trapdoor', FA + 'aurum_button', FA + 'aurum_pressure_plate', FA + 'aurum_boat', FA + 'aurum_chest_boat', FA + 'aurum_leaves', FA + 'nuggety_aurum_leaves', FA + 'aurum_sapling', FA + 'aurum_planks'], title='Aurum Tree')
entry('yellow_orchid', 'nature', [
    "A rare flower that grows in Flower Forests. Plant it in a pot; eaten in a suspicious stew it makes you glow."])
entry('nipa', 'nature', [
    "Nipa is a magical herb that grows on small islands in plains, forests and taigas; some of them float high in the sky, even over oceans and deserts. It can be dug up and planted on dirt or grass.",
    "Every three minutes it grows an Arcane Crystal Dust Speck above itself. Use the herb or give it a redstone pulse to drop the speck. Standing next to it for 30 seconds gives you 1 Aureal."],
    items=[FA + 'arcane_crystal_dust_speck'])
entry('fungyss', 'nature', [
    "Fungyss grows in patches on cave floors, and now and then a giant one fills a cave. Planted on stone, "
    "bone meal can grow it into a giant too. Its stems and caps give a whole wood set.",
    ('crafting', 'minecraft:mushroom_stew', FA + 'mushroom_stew_from_fungyss'),
    ('crafting', 'minecraft:fermented_spider_eye', FA + 'fermented_spider_eye_from_fungyss')],
    items=[FA + 'fungyss_hyphae', FA + 'fungyss_slab', FA + 'fungyss_stairs', FA + 'fungyss_fence', FA + 'fungyss_fence_gate', FA + 'fungyss_door', FA + 'fungyss_trapdoor', FA + 'fungyss_button', FA + 'fungyss_pressure_plate', FA + 'fungyss_stem', FA + 'fungyss_block', FA + 'fungyss_planks'])
entry('soulless_sand', 'nature', [
    "When a Soul Extractor pulls the soul out of Soul Sand, what is left is Soulless Sand. It can be crafted into "
    "soulless sandstone and its variants."], items=[FA + 'soulless_sandstone_slab', FA + 'soulless_sandstone_stairs', FA + 'soulless_sandstone_wall', FA + 'cut_soulless_sandstone', FA + 'cut_soulless_sandstone_slab', FA + 'polished_soulless_sandstone', FA + 'polished_soulless_sandstone_slab', FA + 'polished_soulless_sandstone_stairs', FA + 'soulless_sandstone'])

entry('deorum_ingot', 'items', [
    "Deorum is gold soaked in magic, made with Mundabitur Dust.",
    "Deorum also makes doors, trapdoors and a pressure plate.", C],
    items=[FA + 'deorum_door', FA + 'deorum_trapdoor', FA + 'deorum_pressure_plate', FA + 'deorum_nugget', FA + 'deorum_block'])
entry('mundabitur_dust', 'items', [
    "Mundabitur Dust awakens structures: use it on a finished Hephaestus Forge, Clibano or Arcane Crystal Obelisk to "
    "activate it.",
    "Using it on a Creeper charges it.", C])
entry('dark_matter', 'items', [
    "Dark Matter is smelted from Edelwood Logs. Thrown on the ground together with Corrupti Dust, it collapses into a "
    "Black Hole."], items=[FA + 'corrupti_dust'])
entry('soul', 'items', [
    "Souls hold Ectoplasm, the forge's soul essence. A plain Soul or a Corrupt Soul is worth 1 Ectoplasm, an Enchanted Soul 10, an Ectoplasm Bottle 21.",
    "Souls drop from Lost Souls, which appear when you kill mobs with a Soul Looting weapon; corrupt and enchanted Lost Souls drop Corrupt and Enchanted Souls. "
    "The Soul Extractor draws Ectoplasm straight from Soul Sand.",
    "A Corrupt Soul turns an Oak Sapling into an Edelwood sapling, and souls feed the Clibano's soul fire."],
    items=[FA + 'corrupt_soul', FA + 'enchanted_soul', FA + 'ectoplasm_bottle'], title='Souls')
entry('aureal_bottle', 'items', [
    "Aureal is the forge's magic essence. Pour an Aureal Bottle into the Hephaestus Forge for 35 Aureal, or a Splash "
    "Aureal Bottle for 30. An Arcane Crystal Obelisk on a pedestal slot fills the bar slowly by itself.", C],
    items=[FA + 'splash_aureal_bottle', FA + 'aureal_tank'])
entry('test_tube', 'rituals', [
    "Blood is the forge's third essence. Mobs that die near the forge give blood directly.",
    "A Test Tube held in your off hand fills with blood from what you kill and can be emptied into the forge later.", C],
    items=[FA + 'blood_test_tube'], title='Test Tube & Blood')
entry('xpetrified_orb', 'items', [
    "Condensed Experience is solid experience worth 91 XP, and the only way to store experience as an item. Use it to absorb the XP yourself, or give it to the forge "
    "as Experience essence. Black Holes spit it out after swallowing enough experience."], icon=FA + 'condensed_experience')
entry('rune', 'items', [
    "Runes drop from Runic Stone."], items=[FA + 'rune_block'])
entry('stygian_steel_ingot', 'items', [
    "Stygian Steel is a dark alloy of copper, iron, gold and asterite, mixed in the Clibano. It goes into Obsidian Skulls, Corrupti Dust, the Dark Nether Star and many forge rituals.",
    ('crafting', FA + 'stygian_steel_ingot', FA + 'clibano/alloying/stygian_steel_ingot')],
    items=[FA + 'stygian_steel_block'])
entry('asterite', 'nature', [
    "Meteorites sometimes crash into the overworld, leaving a crater with smouldering magma around a core of darkstone and Asterite Debris.",
    "Asterite Debris needs a diamond pickaxe and drops Asterite Chunks. The Clibano Core is built with them, and the Clibano melts them for Stygian Steel. Blasting a chunk gives an Asterite Ingot."],
    icon=FA + 'asterite_chunk', items=[FA + 'asterite_debris', FA + 'asterite_ingot', FA + 'asterite_block'], title='Meteorites & Asterite')
entry('dragon_scale', 'nature', [
    "Dragon Scales drop from the Ender Dragon and can be found in End City chests. They are the core of the Draco "
    "Arcanus gear.",
    "Crafting turns them into Silver, Golden and Aquatic Dragon Scales; the golden and aquatic ones upgrade Draco "
    "Arcanus armour into Tyr armour."],
    items=[FA + 'silver_dragon_scale', FA + 'golden_dragon_scale', FA + 'aquatic_dragon_scale'])
entry('dark_nether_star', 'items', [
    "A Nether Star corrupted by dark magic.", C])
entry('spawner_scrap', 'items', [
    "Breaking a monster spawner leaves Spawner Scrap."])
entry('ender_pearl_fragment', 'items', [
    "Endermen sometimes drop Ender Pearl Fragments, more with Looting. Four fragments make an Ender Pearl, and an Ender Pearl breaks into four fragments. They go into Corrupti Dust, the Containment Capsule and the Soul Binding Crystal.",
    C, ('crafting', 'minecraft:ender_pearl', 'minecraft:ender_pearl')])
entry('bat_wing', 'nature', [
    "Bats can drop their wings."], items=[FA + 'bat_soup'])
entry('edelwood_oil', 'items', [
    "Collected by using an empty bottle on an oily Edelwood Log."], items=[FA + 'wax'])
entry('arcane_bone_meal', 'items', [
    "Stronger than bone meal: one use grows a plant fully. Use it on Farmland to make Magical Farmland.", C])
entry('purifying_soap', 'items', [
    "Purifying Soap gets wet in water, rain or bubble columns and dries out again after a while.", C],
    items=[FA + 'wet_purifying_soap'])
entry('rotten_leather', 'items', [
    "Five Rotten Flesh pressed together. Cook it in a furnace or smoker to get normal Leather.", C,
    ('crafting', 'minecraft:leather', FA + 'leather_from_smelting_rotten_leather')])
entry('tentacle', 'nature', [
    "Squids sometimes drop a Tentacle. It can be eaten raw, but cooking it in a furnace or smoker makes a much better "
    "meal.", ('crafting', FA + 'cooked_tentacle')], items=[FA + 'cooked_tentacle'])
entry('cherry', 'nature', [
    "A sweet fruit that sometimes drops from cherry leaves."])
entry('apply_modifier_smithing_template', 'items', [
    "The smithing template used to put an item modifier on gear. See the Rituals chapter for the modifiers.", C],
    title='Modifier Template')

entry('hephaestus_forge', 'rituals', [
    "The Hephaestus Forge is where rituals happen. Build it from 48 Polished Darkstone, 9 Gilded Chiseled Polished "
    "Darkstone and 4 Chiseled Arcane Polished Darkstone, put a Smithing Table on the middle gilded block and use "
    "Mundabitur Dust on it while sneaking.",
    "The forge stores four essences: Aureal, Ectoplasm, Blood and Experience. Up to eight Darkstone Pedestals around it "
    "hold the ritual inputs, the main ingredient goes on the forge itself and the four side slots take enhancers.",
    "Strike the forge with a Blacksmith Gavel to start a ritual.", ('multiblock', 'hephaestus_forge')],
    icon=FA + 'hephaestus_forge',
    title='Hephaestus Forge')
entry('darkstone_pedestal', 'blocks', [
    "Pedestals hold the inputs of a forge ritual. Use Ferrognetic Mixture on a Darkstone Pedestal to magnetize it: a "
    "Magnetized Darkstone Pedestal pulls items thrown on it onto itself, which helps automate rituals.", ('crafting', FA + 'darkstone_pedestal')],
    icon=FA + 'magnetized_darkstone_pedestal', items=[FA + 'darkstone_pedestal'])
entry('clibano_core', 'blocks', [
    "The Clibano is a 3x3x3 furnace of Polished Darkstone Bricks and Polished Darkstone with the Clibano Core in the "
    "middle of one side. Use Mundabitur Dust on the core to build it.",
    "It melts ores, raw metals, Arcane Crystals, Runic Stone and Asterite into molten materials, two items at a time. "
    "Each item gives 9 units, and the materials are listed on the left of the screen.",
    "Click a material to cast it: every 9 units become one ingot, gem or dust in the result slot. Below the materials are "
    "the alloys: click one to mix its materials into Deorum, Netherite or Stygian Steel.",
    "Souls, Ectoplasm Bottles or a Soul Extractor in the Ectoplasm slot fill its tank, and while it burns ectoplasm the "
    "fire turns into soul fire and melts 1.5x faster.", C,
    ('multiblock', 'clibano')],
    title='Clibano')
entry('arcane_crystal_obelisk', 'blocks', [
    "Stack two Arcane Crystal Blocks on Arcane Polished Darkstone and use Mundabitur Dust on them. Placed next to the "
    "forge, the obelisk slowly fills its Aureal.", ('multiblock', 'arcane_crystal_obelisk')], items=[FA + 'corrupted_arcane_crystal_obelisk'])
entry('utrem_jar', 'blocks', [
    "A sealed glass jar with an Edelwood lid. It can hold water or lava.", C],
    items=[FA + 'essence_utrem_jar'])
entry('black_hole', 'blocks', [
    "Throw Dark Matter and Corrupti Dust together to tear open a Black Hole. It pulls in and destroys nearby items, "
    "arrows and experience. After swallowing enough experience it releases Condensed Experience.",
    "Use a Containment Capsule on a Black Hole to catch it and place it somewhere else. Throw Mundabitur Dust into a Black Hole to close it.",
    ('crafting', FA + 'containment_capsule')],
    icon=FA + 'dark_matter', items=[FA + 'containment_capsule', FA + 'encapsulated_black_hole'], title='Black Hole')
entry('essence_cauldron', 'blocks', [
    "Use an essence item, like an Aureal Bottle, a Soul, an Ectoplasm Bottle, Condensed Experience or a blood-filled Test Tube, "
    "on a Cauldron to fill it with that essence. It holds up to 3000.",
    "Items thrown into it are changed by the essence: a Blue Orchid becomes a Yellow Orchid, an Oak or Birch Sapling an Aurum "
    "Sapling and a mushroom a Fungyss (all with Aureal), and a Dead Bush or Dark Oak Sapling a Growing Edelwood (with Ectoplasm)."],
    icon='minecraft:cauldron', title='Essence Cauldron')
entry('magical_farmland', 'blocks', [
    "Farmland enriched with Arcane Bone Meal. Crops grown on it drop twice as much."])
entry('quantum_injector', 'blocks', [
    "A late-game forge creation.", R('quantum_injector')])
entry('decorations', 'blocks', [
    "Candelabras stand on the floor, hang on walls or from ceilings, depending on where you place them. Add vanilla "
    "candles of one colour (up to three, one for hanging ones), light them with Flint and Steel or a Fire Charge, and "
    "put them out with an empty hand.",
    "The Candle Lamp is a caged candle that always burns. It attaches to the face you place it on and can be "
    "waterlogged.",
    "Deorum Glass is framed with deorum; Runic Glass glows with runes. Both come as panes too.",
    "Deorum lanterns come in a normal and a soul version, and the Deorum Chain hangs them.",
    "The Edelwood Ladder climbs twice as fast as a normal ladder.",
    ('crafting', FA + 'stone_candelabra'), ('crafting', FA + 'iron_candelabra'), ('crafting', FA + 'deorum_candelabra'),
    ('crafting', FA + 'candle_lamp'), ('crafting', FA + 'deorum_glass'), ('crafting', FA + 'runic_glass'),
    ('crafting', FA + 'deorum_lantern'), ('crafting', FA + 'deorum_soul_lantern'), ('crafting', FA + 'deorum_chain'),
    ('crafting', FA + 'edelwood_ladder')],
    icon=FA + 'deorum_candelabra',
    items=[FA + 'stone_candelabra', FA + 'iron_candelabra', FA + 'candle_lamp', FA + 'deorum_glass', FA + 'runic_glass',
           FA + 'deorum_glass_pane', FA + 'runic_glass_pane', FA + 'deorum_lantern', FA + 'deorum_soul_lantern',
           FA + 'deorum_chain', FA + 'arcane_dragon_egg', FA + 'edelwood_ladder'],
    title='Decorations')

entry('iron_blacksmith_gavel', 'rituals', [
    "Gavels start Hephaestus Forge rituals: strike the forge with one. Each gavel only lasts a limited number of "
    "rituals, so better materials last longer.",
    "They also work as pickaxes and sometimes drop an extra ore.",
    "The deorum gavel is forged like the deorum tools, with a clay Blacksmith Gavel Head on one pedestal, and never breaks, so it can start any number of "
    "rituals.", C, R('deorum_blacksmith_gavel')],
    items=[FA + 'wooden_blacksmith_gavel', FA + 'stone_blacksmith_gavel', FA + 'golden_blacksmith_gavel', FA + 'diamond_blacksmith_gavel',
           FA + 'netherite_blacksmith_gavel', FA + 'deorum_blacksmith_gavel', FA + 'blacksmith_gavel_head'], title='Blacksmith Gavels')
entry('soul_extractor', 'equipment', [
    "Hold use on Soul Sand to draw its Ectoplasm into the Soul Extractor's tank, 21 at a time and up to 1500. The block turns into Soulless Sand. Put it in the Clibano's ectoplasm slot to empty the tank into it.", C],
    icon=FA + 'ecto_blaster')
entry('quantum_catcher', 'equipment', [
    "Quantum Catchers can be dyed in all sixteen colours. The Quantum Core is the heart of the catcher ritual and of the Quantum Injector.",
    "Catches a mob so you can carry it around and release it elsewhere. Handy for moving mobs next to the forge for "
    "blood.",
    "The Boss Catcher, made from it in the forge, can hold bosses.", R('quantum_catcher'), R('boss_catcher')],
    items=[FA + 'quantum_core', FA + 'white_quantum_catcher', FA + 'orange_quantum_catcher', FA + 'magenta_quantum_catcher', FA + 'light_blue_quantum_catcher', FA + 'yellow_quantum_catcher', FA + 'lime_quantum_catcher', FA + 'pink_quantum_catcher', FA + 'gray_quantum_catcher', FA + 'light_gray_quantum_catcher', FA + 'cyan_quantum_catcher', FA + 'purple_quantum_catcher', FA + 'blue_quantum_catcher', FA + 'brown_quantum_catcher', FA + 'green_quantum_catcher', FA + 'red_quantum_catcher', FA + 'black_quantum_catcher', FA + 'boss_catcher'])
entry('edelwood_bucket', 'equipment', [
    "Use it on fish, axolotls, squids, bats, bees, chickens, allays, magma cubes, striders or slimes to carry them, or fill it with mushroom stew, beetroot soup, bat soup or suspicious stew.",
    "An Edelwood Bucket holds several bucketfuls of water, lava, milk or powder snow and can carry small creatures "
    "and soups. Careful: carrying lava can set the wooden bucket on fire.", C],
    items=[FA + 'edelwood_powder_snow_bucket', FA + 'edelwood_pufferfish_bucket', FA + 'edelwood_salmon_bucket', FA + 'edelwood_cod_bucket', FA + 'edelwood_tropical_fish_bucket', FA + 'edelwood_axolotl_bucket', FA + 'edelwood_squid_bucket', FA + 'edelwood_glow_squid_bucket', FA + 'edelwood_bat_bucket', FA + 'edelwood_bee_bucket', FA + 'edelwood_chicken_bucket', FA + 'edelwood_allay_bucket', FA + 'edelwood_magma_cube_bucket', FA + 'edelwood_strider_bucket', FA + 'edelwood_slime_bucket', FA + 'edelwood_mushroom_stew_bucket', FA + 'edelwood_beetroot_soup_bucket', FA + 'edelwood_bat_soup_bucket', FA + 'edelwood_suspicious_stew_bucket', FA + 'edelwood_water_bucket', FA + 'edelwood_lava_bucket', FA + 'edelwood_milk_bucket'])
entry('spectral_eye_amulet', 'equipment', [
    "While you carry it, nearby creatures glow so you can see them through walls.", C])
entry('magic_wand', 'equipment', [
    "Hold use to charge, release to cast. The wand spends 5 Aureal per cast, shown in a bar above the hotbar; its "
    "Aureal Missile deals 5 magic damage after a 1.5 second charge. Up close it hits for 3.",
    "Wood wands work like the Magic Wand. They are crafted the same way, with planks of their wood at the top.",
    "Use a wand on a Desk to turn it into a Wand Desk. Put a pommel material (a gem, crystal, rune, pearl or shard) and a transition material (an ingot or piece of metal) into it and press Create to fit them onto the wand; a different wand in the bottom slot swaps the wood.",
    "Each material adds damage, projectile speed or accuracy to the Aureal Missile, shown on its tooltip while the desk is open. Sneak and use the desk to take the wand back.",
    C, ('crafting', FA + 'oak_wand'), ('crafting', FA + 'desk')],
    items=[FA + 'oak_wand', FA + 'spruce_wand', FA + 'birch_wand', FA + 'jungle_wand', FA + 'acacia_wand', FA + 'dark_oak_wand', FA + 'mangrove_wand', FA + 'cherry_wand', FA + 'bamboo_wand', FA + 'crimson_wand', FA + 'warped_wand', FA + 'aurum_wand', FA + 'edelwood_wand', FA + 'desk'],
    title='Wands & Wand Desk')
entry('draco_arcanus_sword', 'equipment', [
    "Draco Arcanus tools are netherite tools reforged with dragon scales. Enchantments carry over.",
    "They are fire resistant and stronger than netherite.",
    ('crafting', FA + 'draco_arcanus_staff'), R('draco_arcanus_sword'), R('draco_arcanus_shovel'), R('draco_arcanus_pickaxe'), R('draco_arcanus_axe'),
    R('draco_arcanus_hoe'),
    "The Draco Arcanus Scepter: hold use to charge an energy ball; it fires on its own when the charge is full. Up "
    "close it is also a strong club. Forged with a Dark Nether Star in the middle of the forge.", R('draco_arcanus_scepter')],
    items=[FA + 'draco_arcanus_staff', FA + 'draco_arcanus_shovel', FA + 'draco_arcanus_pickaxe', FA + 'draco_arcanus_axe', FA + 'draco_arcanus_hoe', FA + 'draco_arcanus_scepter'],
    title='Draco Arcanus Tools')
entry('draco_arcanus_chestplate', 'equipment', [
    "Netherite armour reforged with dragon scales and stygian steel. Enchantments carry over.",
    R('draco_arcanus_helmet'), R('draco_arcanus_chestplate'), R('draco_arcanus_leggings'), R('draco_arcanus_boots')],
    items=[FA + 'draco_arcanus_helmet', FA + 'draco_arcanus_leggings', FA + 'draco_arcanus_boots'], title='Draco Arcanus Armour')
entry('tyr_chestplate', 'equipment', [
    "The strongest armour: Draco Arcanus armour reforged at a tier 4 forge with Golden and Aquatic Dragon Scales. "
    "Each piece is bound with one elemental prism: Sea Prism for the helmet, Smelter Prism for the chestplate, "
    "Terrastomp Prism for the leggings and Whirlwind Prism for the boots.",
    R('tyr_helmet'), R('tyr_chestplate'), R('tyr_leggings'), R('tyr_boots')], items=[FA + 'tyr_helmet', FA + 'tyr_leggings', FA + 'tyr_boots'], title='Tyr Armour')
entry('deorum_sword', 'equipment', [
    "Deorum tools never break and are highly enchantable. They are forged from the matching golden tool, not crafted.", R('deorum_sword'), R('deorum_shovel'), R('deorum_pickaxe'),
    R('deorum_axe'), R('deorum_hoe')],
    items=[FA + 'deorum_shovel', FA + 'deorum_pickaxe', FA + 'deorum_axe', FA + 'deorum_hoe'],
    title='Deorum Tools')
entry('soul_looting', 'equipment', [
    "Soul Looting is a sword enchantment (up to level III) from the enchanting table or enchanted books. Each level "
    "gives a 5% chance that a kill summons a Lost Soul, which drops Corrupt or Enchanted Souls."],
    icon='minecraft:enchanted_book', title='Soul Looting')
entry('anchored', 'equipment', [
    "Anchored is a boots enchantment (up to level III). It weakens the pull of a Black Hole: by a quarter at level I, a bit more than half at level II and almost completely at level III."],
    icon='minecraft:enchanted_book', title='Anchored')
entry('slimec_pickaxe', 'equipment', [
    "A slime-bound pickaxe that comes with Silk Touch already on it.", C])
entry('obsidian_skull_shield', 'equipment', [
    "Obsidian Skulls also protect you from fire. Each time one is used up it wears down a stage, from cracked to fragmented to fading. The Aurealic Obsidian Skull is forged from an Obsidian Skull with Aureal, and the Eternal Obsidian Skull, which never wears out, from an Aurealic one with an Eternal Stella.",
    "A shield set with an obsidian skull. Held, it also keeps you from burning: every bit of fire damage it absorbs "
    "costs one durability.", C, R('aurealic_obsidian_skull'), R('eternal_obsidian_skull')],
    items=[FA + 'cracked_obsidian_skull', FA + 'fragmented_obsidian_skull', FA + 'fading_obsidian_skull', FA + 'aurealic_obsidian_skull', FA + 'eternal_obsidian_skull', FA + 'obsidian_skull'])
entry('boom_arrow', 'equipment', [
    "The Boom Arrow explodes where it lands, with the power of a small TNT blast (radius 3).",
    "The Draco Arcanus Arrow leaves a cloud of dragon's breath where it hits: it deals Instant Damage II to everything "
    "inside and spreads from two to seven blocks wide over twenty seconds.",
    ('crafting', FA + 'boom_arrow'), ('crafting', FA + 'draco_arcanus_arrow')],
    items=[FA + 'draco_arcanus_arrow'], title='Arrows')

entry('essences', 'rituals', [
    "Every ritual costs essences stored in the forge:",
    "Aureal: Aureal Bottles (35), Splash Aureal Bottles (30) and Arcane Crystal Obelisks.",
    "Ectoplasm: Souls and Corrupt Souls (1 each), Enchanted Souls (10), Ectoplasm Bottles (21).",
    "Blood: mobs killed near the forge and filled Test Tubes.",
    "Experience: Condensed Experience (91), Bottles o' Enchanting and enchanted gear."],
    icon=FA + 'aureal_bottle', items=[], title='Essences')
entry('forge_tiers', 'rituals', [
    "A new forge is tier 1. Upgrade rituals raise it one tier at a time; higher tiers store more essence and unlock "
    "stronger rituals.", R('upgrade_tier_2'), R('upgrade_tier_3'), R('upgrade_tier_4'), R('upgrade_tier_5')],
    icon=FA + 'hephaestus_forge', items=[], title='Forge Tiers')
entry('enhancers', 'rituals', [
    "Enhancers go into the forge's four side slots and change rituals. Some rituals require one.",
    ('notes', [
        ('artisan_relic', "Artisan Relic: rituals need 25% less Experience. In village armorer, toolsmith and weaponsmith chests."),
        ('crimson_stone', "Crimson Stone: rituals need half the Ectoplasm, and Clibano soul fire lasts 30% longer. In pillager outpost chests."),
        ('elementarium', "Elementarium: needed for the elemental prisms. In jungle temple, desert pyramid and underwater ruin chests."),
        ('maledictus_pact', "Maledictus Pact: for cursed rituals. In bastion treasure chests."),
        ('crescent_moon', "Crescent Moon: less Aureal needed at night. In ancient city chests."),
        ('soul_crimson_stone', "Soul Crimson Stone: rituals cost no essences at all. In nether fortress chests."),
        ('divine_pact', "Divine Pact: needed for the Soul Binding Crystal. In end city chests."),
    ])],
    icon=FA + 'artisan_relic',
    items=[FA + 'crimson_stone', FA + 'elementarium', FA + 'crescent_moon', FA + 'soul_crimson_stone', FA + 'divine_pact', FA + 'maledictus_pact'],
    title='Enhancers')
entry('item_modifiers', 'rituals', [
    "Forge-made items put a modifier on gear in a Smithing Table with a Modifier Template. Each item can carry one:",
    "Eternal (Eternal Stella): no more durability loss.",
    "Fiery (Smelter Prism): tools smelt what they mine.",
    "Demolishing (Terrastomp Prism): tools break 3x3.",
    "Aquatic (Sea Prism): on a helmet, you mine at full speed while swimming and slowly heal underwater.",
    "Magnetized (Ferrognetic Mixture): boots pull items in from further away.",
    "Soulbound (Soul Binding Crystal): kept on death."],
    icon=FA + 'apply_modifier_smithing_template', items=[], title='Item Modifiers')
entry('eternal_stella', 'rituals', [
    "Eternal Stella has two uses. Right-click it to repair every damaged item in your inventory (it lasts three times).",
    "Smithed onto an item (Smithing Table: Modifier Template + the item + Eternal Stella) it gives the Eternal modifier: "
    "the item loses its durability bar and never breaks again. It works on anything with durability except Elytra and "
    "deorum tools (they are unbreakable already), and not together with Unbreaking or Mending.", R('eternal_stella')])
entry('smelter_prism', 'rituals', [
    "Gives a pickaxe, axe, shovel or hoe the Fiery modifier: everything it mines comes out already smelted, as if it went "
    "through a furnace (ores drop ingots, sand drops glass, logs drop charcoal). Not together with Silk Touch.",
    "Apply it in a Smithing Table: Modifier Template + the item + this prism. An item can only carry one modifier.",
    "It is also bound into the Tyr Chestplate.", R('smelter_prism')])
entry('terrastomp_prism', 'rituals', [
    "Gives a pickaxe, axe, shovel or hoe the Demolishing modifier: breaking a block also breaks the 3x3 square around it, "
    "facing you, but only blocks of the same kind as the one you mine.",
    "Apply it in a Smithing Table: Modifier Template + the item + this prism. An item can only carry one modifier.",
    "It is also bound into the Tyr Leggings.", R('terrastomp_prism')])
entry('sea_prism', 'rituals', [
    "Gives a helmet the Aquatic modifier: while swimming you mine as fast as on land, and while your head is underwater "
    "you heal one heart every five seconds.",
    "Apply it in a Smithing Table: Modifier Template + the item + this prism. An item can only carry one modifier.",
    "It is also bound into the Tyr Helmet.", R('sea_prism')])
entry('whirlwind_prism', 'rituals', [
    "Use it on a block to call up a Whirlwind there: an updraft ten blocks high that lifts you and gives slow falling at "
    "the top. The prism is not used up, so you can make as many lifts as you like.",
    "It is also bound into the Tyr Boots.", R('whirlwind_prism')])
entry('ferrognetic_mixture', 'rituals', [
    "Gives boots the Magnetized modifier: items within two and a half blocks around you (one and a half up and down) fly "
    "into your inventory.",
    "Apply it in a Smithing Table: Modifier Template + the item + the mixture. An item can only carry one modifier.",
    "Used on a Darkstone Pedestal, it turns it into a Magnetized one.", R('ferrognetic_mixture')])
entry('soul_binding_crystal', 'rituals', [
    "Gives any tool or armour piece the Soulbound modifier: when you die it stays with you instead of dropping, and you "
    "have it again when you respawn.",
    "Apply it in a Smithing Table: Modifier Template + the item + the crystal. An item can only carry one modifier.", R('soul_binding_crystal')])


def page(p, icon):
    if isinstance(p, str):
        return {'type': 'text', 'text': p}
    kind, ref = p[0], p[1]
    if kind == 'notes':
        return {'type': 'items', 'notes': [{'item': FA + item, 'text': text} for item, text in ref]}
    if kind == 'image':
        return {'type': 'image', 'texture': f'forbidden_arcanus:textures/gui/forbiddenmicon/{ref}.png', 'width': 416, 'height': 244}
    if kind == 'multiblock':
        return {'type': 'multiblock', 'structure': ref}
    if kind == 'crafting':
        return {'type': 'crafting', 'item': ref or icon, **({'recipe': p[2]} if len(p) > 2 else {})}
    return {'type': 'ritual', 'ritual': ref}


def merge_text(pages):
    out = []
    for p in pages:
        if isinstance(p, str) and out and isinstance(out[-1], str):
            out[-1] += '\n\n' + p
        else:
            out.append(p)
    return out


import re
LANG = json.load(open('neoforge/src/generated/resources/assets/forbidden_arcanus/lang/en_us.json', encoding='utf-8'))
LINK = re.compile(r'\[[^\]]+\]\([^)]+\)')


def item_name(item_id):
    ns, path = item_id.split(':')
    return LANG.get(f'item.{ns}.{path}') or LANG.get(f'block.{ns}.{path}')


NAMES = []
for target, e in E.items():
    names = {e['title']} if e['title'] else set()
    for item in [e['icon']] + e['items']:
        name = item_name(item)
        if name:
            names.add(name)
    NAMES += [(n, target) for n in names if n and len(n) >= 4 and n not in {name for name, _ in NAMES}]
NAMES.sort(key=lambda pair: -len(pair[0]))


def add_links(entry_id, text, linked):
    for name, target in NAMES:
        if target == entry_id or target in linked:
            continue
        taken = [m.span() for m in LINK.finditer(text)]
        for m in re.finditer(r'(?<![\w\[])' + re.escape(name) + r'(?:e?s)?(?![\w\]])', text):
            if any(a <= m.start() < b for a, b in taken):
                continue
            text = text[:m.start()] + f'[{m.group(0)}]({FA}{target})' + text[m.end():]
            linked.add(target)
            break
    return text


BOOK_LANG = 'neoforge/src/main/resources/assets/forbiddenmicon/lang/'
book_text = {}
for f in glob.glob(OUT + '*.json'):
    os.remove(f)
for id, e in E.items():
    base = f'forbiddenmicon.forbidden_arcanus.entry.{id}'
    j = {'category': e['category'], 'icon': e['icon']}
    if e['title']:
        book_text[base + '.title'] = e['title']
        j['title'] = base + '.title'
    if id in IMPORTANCE:
        j['order'] = IMPORTANCE.index(id)
    if e['items']:
        j['items'] = e['items']
    j['pages'] = [page(p, e['icon']) for p in merge_text(e['pages'])]
    linked = set()
    text_index = 0
    for p in j['pages']:
        if p['type'] == 'text':
            text_index += 1
            key = f'{base}.text.{text_index}'
            book_text[key] = add_links(id, p['text'], linked)
            p['text'] = key
        elif p['type'] == 'items':
            for note in p['notes']:
                key = f"{base}.note.{note['item'].split(':')[1]}"
                book_text[key] = note['text']
                note['text'] = key
    with open(OUT + id + '.json', 'w') as f:
        json.dump(j, f, indent=2, ensure_ascii=False)
        f.write('\n')
os.makedirs(BOOK_LANG, exist_ok=True)
with open(BOOK_LANG + 'en_us.json', 'w', encoding='utf-8') as f:
    json.dump(book_text, f, indent=2, ensure_ascii=False)
    f.write('\n')
print(len(E), 'entries', len(book_text), 'book strings')
