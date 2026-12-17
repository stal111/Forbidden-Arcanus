import json, glob, os, re, shutil
src = open('tools/port_batch1.py').read().split('# ---- tiers')[0]
ns = {}; exec(src, ns)
J, insert_after, ensure_import, OLD = ns['J'], ns['insert_after'], ns['ensure_import'], ns['OLD']
RES = 'neoforge/src/main/resources/'
GEN = 'neoforge/src/generated/resources/'

blocknames = {}
for v in reversed(OLD):
    for f in glob.glob(f'{v}/**/lang/en_us.json', recursive=True):
        for k, n in json.load(open(f)).items():
            if k.startswith('block.forbidden_arcanus.'): blocknames[k.split('.', 2)[2]] = n
def bname(i): return blocknames.get(i) or i.replace('_', ' ').title()

def P(block): return f'BlockBehaviour.Properties.ofLegacyCopy(Blocks.{block})'
STONE = f'{P("STONE")}.strength(4.5F, 8.0F)'
B = []
def add(i, typ, ctor, render=None, item=True, loot='self', tags=()): B.append((i, typ, ctor, render, item, loot, list(tags)))

PICK = 'BlockTags.MINEABLE_WITH_PICKAXE'
add('arcane_gold_block', 'Block', f'new Block({P("GOLD_BLOCK")})', tags=[PICK, 'BlockTags.NEEDS_IRON_TOOL', 'BlockTags.BEACON_BASE_BLOCKS'])
add('dark_nether_star_block', 'Block', 'new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).requiresCorrectToolForDrops().strength(10.0F, 1200.0F))', tags=[PICK, 'BlockTags.NEEDS_DIAMOND_TOOL'])
add('dark_rune_block', 'Block', 'new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).requiresCorrectToolForDrops().strength(5.0F, 6.0F))', tags=[PICK])
add('processed_obsidian_block', 'Block', f'new Block({P("OBSIDIAN")})', tags=[PICK, 'BlockTags.NEEDS_DIAMOND_TOOL'])
add('asterite_block', 'Block', f'new Block({P("IRON_BLOCK")})', tags=[PICK, 'BlockTags.NEEDS_IRON_TOOL'])
add('asterite_debris', 'Block', f'new Block({P("ANCIENT_DEBRIS")})', loot='ore:ASTERITE_CHUNK', tags=[PICK, 'BlockTags.NEEDS_DIAMOND_TOOL'])
add('stygian_steel_block', 'Block', f'new Block({P("NETHERITE_BLOCK")})', tags=[PICK, 'BlockTags.NEEDS_DIAMOND_TOOL'])
add('gilded_darkstone', 'Block', f'new Block({STONE}.sound(SoundType.GILDED_BLACKSTONE))', tags=[PICK, 'BlockTags.NEEDS_STONE_TOOL'])
add('arcane_gilded_darkstone', 'Block', f'new Block({STONE}.sound(SoundType.GILDED_BLACKSTONE))', tags=[PICK, 'BlockTags.NEEDS_STONE_TOOL'])
add('arcane_chiseled_darkstone', 'Block', f'new Block({STONE})', tags=[PICK, 'BlockTags.NEEDS_STONE_TOOL'])
add('arcane_chiseled_polished_darkstone', 'Block', f'new Block({STONE})', tags=[PICK, 'BlockTags.NEEDS_STONE_TOOL'])
add('runic_chiseled_polished_darkstone', 'RunicChiseledPolishedDarkstone', f'new RunicChiseledPolishedDarkstone({STONE})', 'CUTOUT', tags=[PICK, 'BlockTags.NEEDS_STONE_TOOL'])
add('arcane_polished_darkstone_rod', 'DarkstoneRodBlock', f'new DarkstoneRodBlock({STONE}.noOcclusion())', 'CUTOUT', tags=[PICK, 'BlockTags.NEEDS_STONE_TOOL'])
add('xpetrified_ore', 'DropExperienceBlock', 'new DropExperienceBlock(UniformInt.of(1, 4), BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0F))', 'CUTOUT', loot='ore:XPETRIFIED_ORB', tags=[PICK, 'BlockTags.NEEDS_IRON_TOOL'])
for g in ['arcane_glass', 'arcane_golden_glass', 'dark_runic_glass']:
    add(g, 'TransparentBlock', f'new TransparentBlock({P("GLASS")})', 'CUTOUT', loot='silk', tags=['Tags.Blocks.GLASS_BLOCKS'])
    add(g + '_pane', 'IronBarsBlock', f'new IronBarsBlock({P("GLASS_PANE")})', 'CUTOUT', loot='silk', tags=['Tags.Blocks.GLASS_PANES'])
METAL = 'BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).requiresCorrectToolForDrops().strength(3.0F).sound(SoundType.METAL).noOcclusion()'
add('arcane_gold_door', 'DoorBlock', f'new DoorBlock(BlockSetType.GOLD, {METAL})', 'CUTOUT', loot='door', tags=[PICK, 'BlockTags.DOORS'])
add('arcane_gold_trapdoor', 'TrapDoorBlock', f'new TrapDoorBlock(BlockSetType.GOLD, {METAL}.isValidSpawn(ModBlocks::never))', 'CUTOUT', tags=[PICK, 'BlockTags.TRAPDOORS'])
add('arcane_gold_pressure_plate', 'PressurePlateBlock', f'new PressurePlateBlock(BlockSetType.GOLD, {P("LIGHT_WEIGHTED_PRESSURE_PLATE")})', tags=[PICK, 'BlockTags.PRESSURE_PLATES'])
add('deorum_pressure_plate', 'PressurePlateBlock', f'new PressurePlateBlock(BlockSetType.GOLD, {P("LIGHT_WEIGHTED_PRESSURE_PLATE")})', tags=[PICK, 'BlockTags.PRESSURE_PLATES'])
add('arcane_golden_chain', 'ChainBlock', f'new ChainBlock({P("CHAIN")})', 'CUTOUT_MIPPED', tags=[PICK])

WOOD = [
    dict(log='cherrywood_log', wood='cherrywood', slog='stripped_cherrywood_log', swood='stripped_cherrywood', p='cherrywood', leaves=['cherrywood_leaves'],
         sapling='cherrywood_sapling', carved='carved_cherrywood_planks', thin='thin_cherrywood_log', carpet='cherrywood_leaf_carpet', bset='BlockSetType.CHERRY', wtype='WoodType.CHERRY', logcls='RotatedPillarBlock', tree='cherrywood', peach=True),
    dict(log='cherry_log', wood='cherry_wood', slog='stripped_cherry_log', swood='stripped_cherry_wood', p='cherry', leaves=['cherry_leaves'],
         sapling='cherry_sapling', carved='carved_cherry_planks', thin='thin_cherry_log', carpet='cherry_leaf_carpet', bset='BlockSetType.CHERRY', wtype='WoodType.CHERRY', logcls='RotatedPillarBlock', tree='cherry', peach=True, vines=True),
    dict(log='mysterywood_log', wood='mysterywood', slog='stripped_mysterywood_log', swood='stripped_mysterywood', p='mysterywood', leaves=['mysterywood_leaves', 'nuggety_mysterywood_leaves'],
         sapling='mysterywood_sapling', bset='BlockSetTypes.AURUM', wtype='ModWoodTypes.AURUM', logcls='MysterywoodLogBlock', tree='mysterywood'),
]
growers, strips, pots, flam, compost = [], [], [], [], []
AXE = 'BlockTags.MINEABLE_WITH_AXE'
for w in WOOD:
    c = lambda i: i.upper()
    for k in ('log', 'wood', 'slog', 'swood'):
        add(w[k], w['logcls'], f'new {w["logcls"]}({P("OAK_LOG")})', tags=[AXE, 'BlockTags.LOGS_THAT_BURN']); flam.append(('Log', w[k]))
    strips += [(w['log'], w['slog']), (w['wood'], w['swood'])]
    pl = f'{w["p"]}_planks'
    add(pl, 'Block', f'new Block({P("OAK_PLANKS")})', tags=[AXE, 'BlockTags.PLANKS'])
    add(f'{w["p"]}_slab', 'SlabBlock', f'new SlabBlock({P("OAK_SLAB")})', loot='slab', tags=[AXE, 'BlockTags.WOODEN_SLABS'])
    add(f'{w["p"]}_stairs', 'StairBlock', f'new StairBlock({c(pl)}.get().defaultBlockState(), {P("OAK_STAIRS")})', tags=[AXE, 'BlockTags.WOODEN_STAIRS'])
    add(f'{w["p"]}_fence', 'FenceBlock', f'new FenceBlock({P("OAK_FENCE")})', tags=[AXE, 'BlockTags.WOODEN_FENCES'])
    add(f'{w["p"]}_fence_gate', 'FenceGateBlock', f'new FenceGateBlock({w["wtype"]}, {P("OAK_FENCE_GATE")})', tags=[AXE, 'BlockTags.FENCE_GATES'])
    add(f'{w["p"]}_door', 'DoorBlock', f'new DoorBlock({w["bset"]}, BlockBehaviour.Properties.of().strength(3.0F).sound(SoundType.WOOD).noOcclusion())', 'CUTOUT', loot='door', tags=[AXE, 'BlockTags.WOODEN_DOORS'])
    add(f'{w["p"]}_trapdoor', 'TrapDoorBlock', f'new TrapDoorBlock({w["bset"]}, BlockBehaviour.Properties.of().strength(3.0F).sound(SoundType.WOOD).noOcclusion().isValidSpawn(ModBlocks::never))', 'CUTOUT', tags=[AXE, 'BlockTags.WOODEN_TRAPDOORS'])
    add(f'{w["p"]}_button', 'ButtonBlock', f'new ButtonBlock({w["bset"]}, 30, {P("OAK_BUTTON")})', tags=[AXE, 'BlockTags.WOODEN_BUTTONS'])
    add(f'{w["p"]}_pressure_plate', 'PressurePlateBlock', f'new PressurePlateBlock({w["bset"]}, {P("OAK_PRESSURE_PLATE")})', tags=[AXE, 'BlockTags.WOODEN_PRESSURE_PLATES'])
    for wb in [pl, f'{w["p"]}_slab', f'{w["p"]}_stairs', f'{w["p"]}_fence', f'{w["p"]}_fence_gate']: flam.append(('WoodenBlock', wb))
    sap = w['sapling']
    for lv in w['leaves']:
        kind = 'nuggety' if lv.startswith('nuggety') else ('peach' if w.get('peach') else 'leaves')
        add(lv, 'LeavesBlock', f'new LeavesBlock({P("OAK_LEAVES")})', 'CUTOUT_MIPPED', loot=f'{kind}:{sap}', tags=['BlockTags.MINEABLE_WITH_HOE', 'BlockTags.LEAVES'])
        flam.append(('Leaves', lv)); compost.append(lv)
    growers.append((w['tree'], sap))
    add(sap, 'SaplingBlock', f'new SaplingBlock(FATreeGrower.{w["tree"].upper()}, {P("OAK_SAPLING")})', 'CUTOUT', tags=['BlockTags.SAPLINGS'])
    compost.append(sap)
    add(f'potted_{sap}', 'FlowerPotBlock', f'new FlowerPotBlock(() -> (FlowerPotBlock) Blocks.FLOWER_POT, {c(sap)}, {P("POTTED_OAK_SAPLING")})', 'CUTOUT', item=False, loot='pot', tags=['BlockTags.FLOWER_POTS'])
    pots.append(sap)
    if 'carved' in w:
        add(w['carved'], 'Block', f'new Block({P("OAK_PLANKS")})', tags=[AXE])
        add(w['thin'], 'ThinLogBlock', f'new ThinLogBlock({P("OAK_LOG")}.noOcclusion())', 'CUTOUT', tags=[AXE])
        add(w['carpet'], 'LeafCarpetBlock', f'new LeafCarpetBlock({c(w["leaves"][0])}, {P("OAK_LEAVES")}.noCollission())', 'CUTOUT_MIPPED', tags=['BlockTags.MINEABLE_WITH_HOE'])
        flam += [('WoodenBlock', w['carved']), ('Log', w['thin']), ('Leaves', w['carpet'])]
    if w.get('vines'):
        vp = 'BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.CAVE_VINES).pushReaction(PushReaction.DESTROY)'
        add('cherry_flower_vines', 'CherryFlowerVinesBlock', f'new CherryFlowerVinesBlock({vp}.randomTicks())', 'CUTOUT', tags=['BlockTags.CLIMBABLE'])
        add('cherry_flower_vines_plant', 'CherryFlowerVinesPlantBlock', f'new CherryFlowerVinesPlantBlock({vp})', 'CUTOUT', item=False, loot='other:CHERRY_FLOWER_VINES', tags=['BlockTags.CLIMBABLE'])
        flam.append(('Plant', 'cherry_flower_vines')); flam.append(('Plant', 'cherry_flower_vines_plant'))

p = J + 'core/init/ModBlocks.java'
lines = []
for i, typ, ctor, render, item, loot, tags in B:
    chain = ('.withItem()' if item else '') + (f'.renderType(ValhelsiaRenderType.{render})' if render else '')
    lines.append(f'    public static final BlockRegistryEntry<{typ}> {i.upper()} = HELPER.register("{i}", () -> {ctor}){chain};')
s = open(p).read()
new = [l for l in lines if l.split('=')[0] not in s]
anchor = '    private static boolean never(BlockState state, BlockGetter level, BlockPos pos, EntityType<?> entityType) {'
s = s.replace(anchor, '    // ported blocks (1.16 - 26.1)\n' + '\n'.join(new) + '\n\n' + anchor, 1) if new else s
open(p, 'w').write(s)
for imp in ['net.minecraft.world.level.block.*', 'net.minecraft.world.level.block.state.properties.BlockSetType', 'net.minecraft.world.level.block.state.properties.WoodType',
            'net.minecraft.world.level.block.state.properties.NoteBlockInstrument', 'net.minecraft.world.level.material.MapColor', 'net.minecraft.world.level.material.PushReaction',
            'net.minecraft.util.valueproviders.UniformInt', 'com.stal111.forbidden_arcanus.common.block.*', 'com.stal111.forbidden_arcanus.common.block.grower.FATreeGrower']:
    s = open(p).read()
    if f'import {imp};' not in s: ensure_import(p, imp)
print('blocks', len(new))

gp = glob.glob(J + '**/FATreeGrower.java', recursive=True)[0]
s = open(gp).read()
for tree, sap in growers:
    if f' {tree.upper()} =' not in s:
        k = s.rstrip().rfind('}')
        s = s[:k] + f'''
    public static final TreeGrower {tree.upper()} = new TreeGrower(
            ForbiddenArcanus.location("{tree}").toString(),
            Optional.empty(),
            Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, ForbiddenArcanus.location("{tree}"))),
            Optional.empty()
    );
''' + s[k:]
open(gp, 'w').write(s)
for imp in ['com.stal111.forbidden_arcanus.ForbiddenArcanus', 'net.minecraft.resources.ResourceKey', 'net.minecraft.core.registries.Registries']:
    if f'import {imp};' not in open(gp).read(): ensure_import(gp, imp)

loot = []
for i, typ, ctor, render, item, kind, tags in B:
    b = f'ModBlocks.{i.upper()}.get()'
    if kind == 'self': loot.append(f'        this.dropSelf({b});')
    elif kind == 'slab': loot.append(f'        this.add({b}, this::createSlabItemTable);')
    elif kind == 'door': loot.append(f'        this.add({b}, block -> this.createSinglePropConditionTable(block, BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));')
    elif kind == 'silk': loot.append(f'        this.dropWhenSilkTouch({b});')
    elif kind == 'pot': loot.append(f'        this.dropPottedContents({b});')
    elif kind.startswith('ore:'): loot.append(f'        this.add({b}, block -> this.createOreDrop(block, ModItems.{kind[4:]}.get()));')
    elif kind.startswith('other:'): loot.append(f'        this.dropOther({b}, ModBlocks.{kind[6:]}.get());')
    elif kind.startswith('leaves:'): loot.append(f'        this.add({b}, block -> this.createLeavesDrops(block, ModBlocks.{kind[7:].upper()}.get(), NORMAL_LEAVES_SAPLING_CHANCES));')
    elif kind.startswith('nuggety:'): loot.append(f'        this.add({b}, block -> this.createNuggetyAurumLeavesDrops(block, ModBlocks.{kind[8:].upper()}.get(), NORMAL_LEAVES_SAPLING_CHANCES));')
    elif kind.startswith('peach:'): loot.append(f'        this.add({b}, block -> this.createLeavesDrops(block, ModBlocks.{kind[6:].upper()}.get(), NORMAL_LEAVES_SAPLING_CHANCES).withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).when(this.doesNotHaveShearsOrSilkTouch()).add(this.applyExplosionCondition(block, LootItem.lootTableItem(ModItems.CHERRY_PEACH.get())).when(BonusLevelTableCondition.bonusLevelFlatChance(this.registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE), 0.05F, 0.0555F, 0.0625F, 0.0833F, 0.25F)))));')
lp = J + 'data/server/loot/ModBlockLootTables.java'
print('loot', insert_after(lp, '        this.dropPottedContents(ModBlocks.POTTED_AURUM_SAPLING.get());', loot))
for imp in ['net.minecraft.world.level.storage.loot.LootPool', 'net.minecraft.world.level.storage.loot.entries.LootItem', 'net.minecraft.world.level.storage.loot.providers.number.ConstantValue',
            'net.minecraft.world.level.storage.loot.predicates.BonusLevelTableCondition', 'net.minecraft.core.registries.Registries', 'net.minecraft.world.item.enchantment.Enchantments',
            'com.stal111.forbidden_arcanus.core.init.ModItems', 'net.minecraft.world.level.block.state.properties.BlockStateProperties', 'net.minecraft.world.level.block.state.properties.DoubleBlockHalf']:
    if f'import {imp};' not in open(lp).read(): ensure_import(lp, imp)

bytag = {}
for i, *_, tags in B:
    for t in tags: bytag.setdefault(t, []).append(f'ModBlocks.{i.upper()}.get()')
tp = J + 'data/server/tags/ModBlockTagsProvider.java'
print('tags', insert_after(tp, 'protected void addTags(@NotNull HolderLookup.Provider provider) {', [f'        this.tag({t}).add({", ".join(v)});' for t, v in bytag.items()]))
for imp in ['net.neoforged.neoforge.common.Tags']:
    if f'import {imp};' not in open(tp).read(): ensure_import(tp, imp)
ip = J + 'data/server/tags/ModItemTagsProvider.java'
insert_after(ip, 'this.copy(BlockTags.TRAPDOORS, ItemTags.TRAPDOORS);', ['        this.copy(BlockTags.LEAVES, ItemTags.LEAVES);', '        this.copy(BlockTags.SAPLINGS, ItemTags.SAPLINGS);',
    '        this.copy(BlockTags.LOGS_THAT_BURN, ItemTags.LOGS_THAT_BURN);', '        this.copy(BlockTags.FENCE_GATES, ItemTags.FENCE_GATES);', '        this.copy(BlockTags.WOODEN_TRAPDOORS, ItemTags.WOODEN_TRAPDOORS);'])

fp = J + 'core/init/other/ModFlammables.java'
print('flam', insert_after(fp, 'public static void registerFlammables() {', [f'        register{k}(ModBlocks.{i.upper()}.get());' for k, i in flam]))
cp = J + 'core/init/other/CompostableRegistry.java'
print('compost', insert_after(cp, 'public static void register() {', [f'        HELPER.register03(ModBlocks.{i.upper()}.get());' for i in compost]))
sp = J + 'common/CommonSetup.java'
insert_after(sp, '        ModUtils.addStrippable(ModBlocks.AURUM_WOOD.get(), ModBlocks.STRIPPED_AURUM_WOOD.get());', [f'        ModUtils.addStrippable(ModBlocks.{a.upper()}.get(), ModBlocks.{b.upper()}.get());' for a, b in strips])
insert_after(sp, '            flowerPotBlock.addPlant(ForbiddenArcanus.location("aurum_sapling"), ModBlocks.POTTED_AURUM_SAPLING);', [f'            flowerPotBlock.addPlant(ForbiddenArcanus.location("{s_}"), ModBlocks.POTTED_{s_.upper()});' for s_ in pots])

print('lang', insert_after(J + 'data/LangProvider.java', '        this.addBlock(ModBlocks.DARKSTONE, "Darkstone");', [f'        this.addBlock(ModBlocks.{i.upper()}, "{bname(i)}");' for i, typ, ctor, render, item, *_ in B if item or i.startswith('potted') or i.endswith('_plant')]))
cp = J + 'core/init/other/ModCreativeModeTabs.java'; s = open(cp).read()
anchor = '                            output.accept(ModBlocks.ARCANE_DRAGON_EGG.get());\n'
add_ = ''.join(f'                            output.accept(ModBlocks.{i.upper()}.get());\n' for i, typ, ctor, render, item, *_ in B if item and f'ModBlocks.{i.upper()}.get()' not in s)
open(cp, 'w').write(s.replace(anchor, anchor + add_, 1))
json.dump({'blocks': [b[0] for b in B], 'items': [b[0] for b in B if b[4]], 'trees': growers}, open('tools/blocks1.json', 'w'), indent=1)
