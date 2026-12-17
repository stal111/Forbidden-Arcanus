import os, re, glob, json, shutil
SRC = 'neoforge/src/main/'
JAVA = SRC + 'java/com/stal111/forbidden_arcanus/'
RES = SRC + 'resources/'

GOLDEN = ['sword', 'shovel', 'pickaxe', 'axe', 'hoe', 'blacksmith_gavel', 'chain', 'glass', 'glass_pane', 'lantern', 'soul_lantern']
GOLD = ['ingot', 'nugget', 'block', 'door', 'trapdoor', 'pressure_plate', 'helmet', 'chestplate', 'leggings', 'boots']
RENAME = {}
for s in GOLDEN: RENAME[f'deorum_{s}'] = f'arcane_golden_{s}'
for s in GOLD: RENAME[f'deorum_{s}'] = f'arcane_gold_{s}'
for s in ['sword', 'shovel', 'pickaxe', 'axe', 'hoe', 'blacksmith_gavel']: RENAME[f'reinforced_deorum_{s}'] = f'reinforced_arcane_golden_{s}'
for s in ['sword', 'shovel', 'pickaxe', 'axe', 'hoe', 'blacksmith_gavel', 'helmet', 'shoulder_pads', 'knee_pads', 'boots']: RENAME[f'obsidian_{s}'] = f'obsidiansteel_{s}'
TWINS = {}
for old, new in RENAME.items():
    if new in ('arcane_gold_ingot', 'arcane_gold_nugget', 'arcane_gold_block', 'arcane_gold_door', 'arcane_gold_trapdoor', 'arcane_gold_pressure_plate',
               'arcane_golden_chain', 'arcane_golden_glass', 'arcane_golden_glass_pane') or new.startswith(('arcane_golden_', 'arcane_gold_', 'reinforced_arcane_golden_')):
        TWINS[new] = new
TWINS = {k: v for k, v in TWINS.items() if k not in ('arcane_golden_lantern', 'arcane_golden_soul_lantern')}
TWINS['obsidian_ingot'] = 'obsidiansteel_ingot'
TWINS['processed_obsidian_block'] = 'obsidiansteel_block'
CONST_RENAME = {k.upper(): v.upper() for k, v in RENAME.items()}
CONST_RENAME.update({'OBSIDIAN_INGOT': 'OBSIDIANSTEEL_INGOT', 'PROCESSED_OBSIDIAN_BLOCK': 'OBSIDIANSTEEL_BLOCK'})
TWIN_CONSTS = {k.upper() for k in TWINS}
ALIASES = {**RENAME, 'obsidian_ingot': 'obsidiansteel_ingot', 'processed_obsidian_block': 'obsidiansteel_block'}

javafiles = glob.glob(JAVA + '**/*.java', recursive=True)
DATAGEN = [f for f in javafiles if '/data/' in f] + [JAVA + p for p in ['core/init/other/ModCreativeModeTabs.java', 'core/init/other/ModFlammables.java',
            'core/init/other/CompostableRegistry.java', 'common/CommonSetup.java', 'client/ClientSetup.java']]
REG = [JAVA + 'core/init/ModItems.java', JAVA + 'core/init/ModBlocks.java']

ref = lambda c: re.compile(r'Mod(?:Items|Blocks)\.' + c + r'\b')
for f in DATAGEN:
    s = open(f).read(); o = s
    for c in TWIN_CONSTS:
        r = ref(c)
        s = re.sub(r'Mod(?:Items|Blocks)\.' + c + r'(?:\.get\(\))?(?:\.asItem\(\))?,\s*', '', s)
        s = re.sub(r',\s*Mod(?:Items|Blocks)\.' + c + r'(?:\.get\(\))?(?:\.asItem\(\))?(?=\))', '', s)
        s = '\n'.join(l for l in s.split('\n') if not r.search(l) or 'PortedBlockModels' in f)
        s = re.sub(r'\n        model\(output, "' + c.lower() + r'", "[^\n]*', '', s)
    if s != o: open(f, 'w').write(s)
for f in REG:
    s = open(f).read()
    s = '\n'.join(l for l in s.split('\n') if not any(re.search(r'\b' + c + r'\s*=\s*HELPER', l) for c in TWIN_CONSTS))
    open(f, 'w').write(s)
for f in javafiles + [JAVA + 'data/model/PortedBlockModels.java']:
    if not os.path.exists(f): continue
    s = open(f).read(); o = s
    for a, b in sorted(CONST_RENAME.items(), key=lambda x: -len(x[0])):
        s = re.sub(r'(?<![A-Z_])' + a + r'(?![A-Z_])', b, s)
    for a, b in sorted(ALIASES.items(), key=lambda x: -len(x[0])):
        s = re.sub(r'(?<![a-z_])' + a + r'(?![a-z_])', b, s)
    if s != o: open(f, 'w').write(s)
def sub(path, pairs):
    s = open(path).read()
    for a, b in pairs:
        s = re.sub(a, b, s)
    open(path, 'w').write(s)
sub(JAVA + 'common/item/ModTiers.java', [(r'\n    REINFORCED_ARCANE_GOLDEN\(2561[^\n]*', ''), (r'\n    DEORUM\(1861[^\n]*', ''), (r'\bREINFORCED_DEORUM\b', 'REINFORCED_ARCANE_GOLDEN'), (r'\bOBSIDIAN\(2861', 'OBSIDIANSTEEL(2861')])
sub(JAVA + 'common/item/FAArmorMaterials.java', [(r'\n    public static final Holder<ArmorMaterial> ARCANE_GOLD = register\("arcane_gold".*?\n    \}\), 25, [^\n]*\n', '\n'),
                                                   (r'Holder<ArmorMaterial> DEORUM = register\("deorum"', 'Holder<ArmorMaterial> ARCANE_GOLD = register("arcane_gold"'),
                                                   (r'Holder<ArmorMaterial> OBSIDIAN = register\("obsidian"', 'Holder<ArmorMaterial> OBSIDIANSTEEL = register("obsidiansteel"')])
for f in javafiles:
    s = open(f).read(); o = s
    s = re.sub(r'\bModTiers\.DEORUM\b', 'ModTiers.ARCANE_GOLDEN', s)
    s = re.sub(r'\bModTiers\.REINFORCED_DEORUM\b', 'ModTiers.REINFORCED_ARCANE_GOLDEN', s)
    s = re.sub(r'\bModTiers\.OBSIDIAN\b', 'ModTiers.OBSIDIANSTEEL', s)
    s = re.sub(r'\bFAArmorMaterials\.DEORUM\b', 'FAArmorMaterials.ARCANE_GOLD', s)
    s = re.sub(r'\bFAArmorMaterials\.OBSIDIAN\b', 'FAArmorMaterials.OBSIDIANSTEEL', s)
    for a, b in [('STORAGE_BLOCKS_DEORUM', 'STORAGE_BLOCKS_ARCANE_GOLD'), ('DEORUM_INGOTS', 'ARCANE_GOLD_INGOTS'), ('DEORUM_NUGGETS', 'ARCANE_GOLD_NUGGETS'), ('NUGGETS_DEORUM', 'NUGGETS_ARCANE_GOLD')]:
        s = re.sub(r'\b' + a + r'\b', b, s)
    s = s.replace('commonTag("storage_blocks/deorum")', 'commonTag("storage_blocks/arcane_gold")').replace('commonTag("ingots/deorum")', 'commonTag("ingots/arcane_gold")').replace('commonTag("nuggets/deorum")', 'commonTag("nuggets/arcane_gold")')
    s = s.replace('ResourceKey<ResidueType> DEORUM = HELPER.createKey("deorum")', 'ResourceKey<ResidueType> ARCANE_GOLD = HELPER.createKey("arcane_gold")').replace('register(DEORUM, ResidueType.withDefaultKey("deorum"', 'register(ARCANE_GOLD, ResidueType.withDefaultKey("arcane_gold"')
    s = re.sub(r'\bModResidueTypes\.DEORUM\b', 'ModResidueTypes.ARCANE_GOLD', s)
    if s != o: open(f, 'w').write(s)

def assets_for(i):
    out = []
    for pat in [f'blockstates/{i}.json', f'models/item/{i}.json', f'models/block/{i}.json', f'models/block/{i}_*.json', f'textures/item/{i}.png', f'textures/item/*/{i}.png',
                f'textures/block/{i}.png', f'textures/block/{i}_*.png', f'textures/item/{i}.png.mcmeta', f'textures/block/{i}*.png.mcmeta']:
        out += glob.glob(RES + 'assets/forbidden_arcanus/' + pat)
    return out
TWIN_ARMOR_LAYERS = ['arcane_gold_layer_1', 'arcane_gold_layer_2', 'obsidian_layer_1', 'obsidian_layer_2']
removed = 0
for i in TWINS:
    for p in assets_for(i): os.remove(p); removed += 1
for l in TWIN_ARMOR_LAYERS[:2]:
    p = RES + f'assets/forbidden_arcanus/textures/models/armor/{l}.png'
    if os.path.exists(p): os.remove(p); removed += 1
for p in glob.glob(RES + 'data/forbidden_arcanus/recipe/ported/*.json'):
    j = json.load(open(p)); rid = (j.get('result') or {}).get('id', '')
    if rid.split(':')[-1] in TWINS and rid.split(':')[-1] not in RENAME.values() or os.path.basename(p) == 'arcane_gold_ingot_from_deorum_ingot.json':
        os.remove(p); removed += 1
for new in set(RENAME.values()):
    p = RES + f'data/forbidden_arcanus/recipe/ported/{new}.json'
    old = [k for k, v in RENAME.items() if v == new][0]
    if os.path.exists(p) and os.path.exists(RES + f'data/forbidden_arcanus/recipe/ported/{old}.json'): os.remove(p); removed += 1
renamed = 0
allmap = dict(ALIASES); allmap.update({'deorum_layer_1': 'arcane_gold_layer_1', 'deorum_layer_2': 'arcane_gold_layer_2', 'obsidian_layer_1': 'obsidiansteel_layer_1', 'obsidian_layer_2': 'obsidiansteel_layer_2'})
for p in sorted(glob.glob(RES + '**/*', recursive=True), key=len, reverse=True):
    if not os.path.isfile(p): continue
    base = os.path.basename(p)
    for a, b in sorted(allmap.items(), key=lambda x: -len(x[0])):
        if re.match(r'(?<![a-z_])' + a + r'(?=[._])', base) and not base.startswith(b + '.') and not base.startswith(b + '_'):
            os.rename(p, os.path.join(os.path.dirname(p), b + base[len(a):])); renamed += 1; break
for p in glob.glob(RES + '**/*.json', recursive=True):
    s = open(p).read(); o = s
    for a, b in sorted(allmap.items(), key=lambda x: -len(x[0])):
        s = re.sub(r'(?<![a-z_])' + a + r'(?![a-z])', b, s)
    s = s.replace('"c:ingots/deorum"', '"c:ingots/arcane_gold"').replace('"tag": "c:ingots/deorum"', '"tag": "c:ingots/arcane_gold"')
    if s != o: open(p, 'w').write(s)
json.dump(ALIASES, open('tools/merged_ids.json', 'w'), indent=1)
print('removed', removed, 'renamed files', renamed, 'aliases', len(ALIASES))
