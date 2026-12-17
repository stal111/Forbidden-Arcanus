import json, glob, re, os

J = 'neoforge/src/main/java/com/stal111/forbidden_arcanus/'
OLD = ['../Forbidden-Arcanus-26.1', '../Forbidden-Arcanus-1.20.x', '../Forbidden-Arcanus-1.19.2', '../Forbidden-Arcanus-1.18', '../Forbidden-Arcanus-1.16']

def const(i): return i.upper()

names = {}
for v in reversed(OLD):
    for f in glob.glob(f'{v}/**/lang/en_us.json', recursive=True):
        for k, n in json.load(open(f)).items():
            if k.startswith('item.forbidden_arcanus.'): names[k.split('.', 2)[2]] = n
def name(i): return names.get(i) or i.replace('_', ' ').title()

MATERIALS = ['arcane_gold_ingot', 'arcane_gold_nugget', 'obsidian_ingot', 'obsidian_with_iron', 'cloth', 'golden_feather',
             'rotten_leather', 'dark_rune', 'asterite_chunk', 'asterite_ingot', 'stygian_steel_ingot']
TOOL_SETS = {
    'arcane_golden': 'ARCANE_GOLDEN', 'reinforced_arcane_golden': 'REINFORCED_ARCANE_GOLDEN',
    'deorum': 'DEORUM', 'obsidian': 'OBSIDIAN'}
TOOLS = {'sword': ('SwordItem', 'SwordItem.createAttributes', 3, -2.4), 'shovel': ('ShovelItem', 'DiggerItem.createAttributes', 1.5, -3.0),
         'pickaxe': ('PickaxeItem', 'DiggerItem.createAttributes', 1, -2.8), 'axe': ('AxeItem', 'DiggerItem.createAttributes', 5, -3.0),
         'hoe': ('HoeItem', 'DiggerItem.createAttributes', -3, 0.0)}
ARMOR_SETS = {
    'ARCANE_GOLD': (['arcane_gold_helmet', 'arcane_gold_chestplate', 'arcane_gold_leggings', 'arcane_gold_boots'], 38),
    'DEORUM': (['deorum_helmet', 'deorum_chestplate', 'deorum_leggings', 'deorum_boots'], 38),
    'OBSIDIAN': (['obsidian_helmet', 'obsidian_shoulder_pads', 'obsidian_knee_pads', 'obsidian_boots'], 36)}
TYPES = ['HELMET', 'CHESTPLATE', 'LEGGINGS', 'BOOTS']

items_java, models, lang, tags = [], [], [], {}
def add_tag(tag, i): tags.setdefault(tag, []).append(f'ModItems.{const(i)}.get()')

for i in MATERIALS:
    items_java.append(f'    public static final ItemRegistryEntry<Item> {const(i)} = HELPER.register("{i}", () -> new Item(new Item.Properties()));')
    models.append(f'        this.generateFlatItem(ModItems.{const(i)});')
    lang.append((i, name(i)))
add_tag('Tags.Items.INGOTS', 'arcane_gold_ingot'); add_tag('Tags.Items.INGOTS', 'obsidian_ingot')
add_tag('Tags.Items.INGOTS', 'asterite_ingot'); add_tag('Tags.Items.INGOTS', 'stygian_steel_ingot')
add_tag('Tags.Items.NUGGETS', 'arcane_gold_nugget')

for prefix, tier in TOOL_SETS.items():
    for tool, (cls, attr, dmg, spd) in TOOLS.items():
        i = f'{prefix}_{tool}'
        items_java.append(f'    public static final ItemRegistryEntry<Item> {const(i)} = HELPER.register("{i}", () -> new {cls}(ModTiers.{tier}, new Item.Properties().attributes({attr}(ModTiers.{tier}, {dmg}F, {spd}F))));')
        models.append(f'        this.generateFlatItem(TOOL, ModItems.{const(i)}, ModelTemplates.FLAT_HANDHELD_ITEM);')
        lang.append((i, name(i)))
        add_tag({'sword': 'ItemTags.SWORDS', 'shovel': 'ItemTags.SHOVELS', 'pickaxe': 'ItemTags.PICKAXES', 'axe': 'ItemTags.AXES', 'hoe': 'ItemTags.HOES'}[tool], i)
    g = f'{prefix}_blacksmith_gavel'
    items_java.append(f'    public static final ItemRegistryEntry<PickaxeItem> {const(g)} = HELPER.register("{g}", () -> new PickaxeItem(ModTiers.{tier}, new Item.Properties().stacksTo(1).attributes(DiggerItem.createAttributes(ModTiers.{tier}, 7.0F, -3.25F)).component(ModDataComponents.RITUAL_STARTER, RitualStarter.BLACKSMITH_GAVEL)));')
    models.append(f'        this.generateFlatItem("tool", ModItems.{const(g)}, ModelTemplates.FLAT_HANDHELD_ITEM);')
    lang.append((g, name(g)))
    add_tag('ModTags.Items.BLACKSMITH_GAVEL', g)

for mat, (pieces, mult) in ARMOR_SETS.items():
    for i, t in zip(pieces, TYPES):
        items_java.append(f'    public static final ItemRegistryEntry<Item> {const(i)} = HELPER.register("{i}", () -> new ArmorItem(FAArmorMaterials.{mat}, ArmorItem.Type.{t}, new Item.Properties().durability(ArmorItem.Type.{t}.getDurability({mult}))));')
        models.append(f'        this.generateFlatItem(ARMOR, ModItems.{const(i)}, ModelTemplates.FLAT_ITEM);')
        lang.append((i, name(i)))
        add_tag({'HELMET': 'ItemTags.HEAD_ARMOR', 'CHESTPLATE': 'ItemTags.CHEST_ARMOR', 'LEGGINGS': 'ItemTags.LEG_ARMOR', 'BOOTS': 'ItemTags.FOOT_ARMOR'}[t], i)

def insert_before_last_brace(path, lines, marker='// ported items'):
    s = open(path).read()
    new = [l for l in lines if l.strip() not in s]
    if not new: return 0
    if marker not in s:
        k = s.rstrip().rfind('}')
        s = s[:k] + f'\n    {marker}\n' + s[k:]
    k = s.index(marker) + len(marker)
    s = s[:k] + '\n' + '\n'.join(new) + s[k:]
    open(path, 'w').write(s); return len(new)

def insert_after(path, anchor, lines):
    s = open(path).read()
    new = [l for l in lines if l.strip() not in s]
    if not new: return 0
    k = s.index(anchor) + len(anchor)
    s = s[:k] + '\n' + '\n'.join(new) + s[k:]
    open(path, 'w').write(s); return len(new)

def ensure_import(path, imp):
    s = open(path).read()
    if f'import {imp};' not in s:
        s = re.sub(r'(package [^;]+;\n)', rf'\1\nimport {imp};', s, count=1); open(path, 'w').write(s)

insert_after(J + 'common/item/ModTiers.java', "BONE(131, 4.0F, 1.0F, 5, () ->  Ingredient.of(Items.BONE)),", [
    '    ARCANE_GOLDEN(1861, 9.0F, 3.5F, 26, () -> Ingredient.of(ModItems.ARCANE_GOLD_INGOT.get())),',
    '    REINFORCED_ARCANE_GOLDEN(2561, 9.0F, 3.5F, 26, () -> Ingredient.of(ModItems.STELLARITE_PIECE.get())),',
    '    DEORUM(1861, 9.0F, 3.5F, 26, () -> Ingredient.of(ModItems.DEORUM_INGOT.get())),',
    '    OBSIDIAN(2861, 5.5F, 3.0F, 2, () -> Ingredient.of(ModItems.OBSIDIAN_INGOT.get())),',
    '    INFERNUM(1261, 8.0F, 3.0F, 5, () -> Ingredient.of(Items.BONE)),',
    '    MYSTICAL_DAGGER(561, 4.0F, 1.0F, 5, () -> Ingredient.of(ModItems.DARK_RUNE.get())),'])

def mat(c, n, prot, ench, sound, rep, tough):
    b, l, ch, h = prot
    return (f'    public static final Holder<ArmorMaterial> {c} = register("{n}", Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {{\n'
            f'        map.put(ArmorItem.Type.BOOTS, {b});\n        map.put(ArmorItem.Type.LEGGINGS, {l});\n'
            f'        map.put(ArmorItem.Type.CHESTPLATE, {ch});\n        map.put(ArmorItem.Type.HELMET, {h});\n'
            f'    }}), {ench}, {sound}, () -> Ingredient.of({rep}), {tough}F, 0.0F);')
p = J + 'common/item/FAArmorMaterials.java'
s = open(p).read()
for c, block in [('ARCANE_GOLD', mat('ARCANE_GOLD', 'arcane_gold', (4, 6, 8, 4), 25, 'SoundEvents.ARMOR_EQUIP_GOLD', 'ModItems.ARCANE_GOLD_INGOT.get()', 1.5)),
                 ('DEORUM', mat('DEORUM', 'deorum', (4, 6, 8, 4), 25, 'SoundEvents.ARMOR_EQUIP_GOLD', 'ModItems.DEORUM_INGOT.get()', 1.5)),
                 ('OBSIDIAN', mat('OBSIDIAN', 'obsidian', (4, 3, 3, 4), 5, 'SoundEvents.ARMOR_EQUIP_GENERIC', 'ModItems.OBSIDIAN_INGOT.get()', 1.5))]:
    if f'Holder<ArmorMaterial> {c} ' not in s:
        k = s.index('    public static Holder<ArmorMaterial> register(')
        s = s[:k] + block + '\n\n' + s[k:]
open(p, 'w').write(s)

p = J + 'core/init/ModItems.java'
print('items', insert_before_last_brace(p, items_java))
for imp in ['net.minecraft.world.item.DiggerItem', 'net.minecraft.world.item.SwordItem', 'net.minecraft.world.item.ShovelItem',
            'net.minecraft.world.item.AxeItem', 'net.minecraft.world.item.HoeItem', 'net.minecraft.world.item.PickaxeItem',
            'net.minecraft.world.item.ArmorItem', 'com.stal111.forbidden_arcanus.common.item.ModTiers', 'com.stal111.forbidden_arcanus.common.item.FAArmorMaterials']:
    s = open(p).read()
    if f'import {imp};' not in s and 'import net.minecraft.world.item.*;' not in s: ensure_import(p, imp)
print('models', insert_after(J + 'data/model/ModItemModels.java', 'this.generateFlatItem(ARMOR, ModItems.MORTEM_BOOTS, ModelTemplates.FLAT_ITEM);', models))
print('lang', insert_after(J + 'data/LangProvider.java', 'this.addItem(ModItems.TYR_HELMET, "Tyr Helmet");', [f'        this.addItem(ModItems.{const(i)}, "{n}");' for i, n in lang]))
tag_lines = [f'        this.tag({t}).add({", ".join(v)});' for t, v in tags.items()]
print('tags', insert_after(J + 'data/server/tags/ModItemTagsProvider.java', 'this.tag(ModTags.Items.FIERY_INCOMPATIBLE);', tag_lines))
json.dump({'materials': MATERIALS, 'tools': [f'{p}_{t}' for p in TOOL_SETS for t in list(TOOLS) + ['blacksmith_gavel']],
           'armor': [i for v in ARMOR_SETS.values() for i in v[0]]}, open('tools/batch1.json', 'w'), indent=1)
