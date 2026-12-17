import json, glob
src = open('tools/port_batch1.py').read().split('# ---- tiers')[0]
ns = {}; exec(src, ns)
J, name, insert_after, insert_before_last_brace, ensure_import, OLD = ns['J'], ns['name'], ns['insert_after'], ns['insert_before_last_brace'], ns['ensure_import'], ns['OLD']
oldlang = {}
for v in reversed(OLD):
    for f in glob.glob(f'{v}/**/lang/en_us.json', recursive=True): oldlang.update(json.load(open(f)))

ITEMS = [('lens_of_veritatis', 'LensOfVeritatisItem', 'new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)', False),
         ('sanity_meter', 'SanityMeterItem', 'new Item.Properties().stacksTo(1).component(ModDataComponents.SHOWS_AUREAL_METER.get(), Unit.INSTANCE)', True),
         ('purifying_soap', 'PurifyingSoapItem', 'new Item.Properties().stacksTo(1)', True),
         ('wet_purifying_soap', 'WetPurifyingSoapItem', 'new Item.Properties().stacksTo(1)', True),
         ('obsidian_skull_shield', 'ObsidianSkullShieldItem', 'new Item.Properties().durability(1008).rarity(Rarity.UNCOMMON).fireResistant()', False),
         ('forbiddenmicon', 'ForbiddenmiconItem', 'new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)', False)]
java = [f'    public static final ItemRegistryEntry<{c}> {i.upper()} = HELPER.register("{i}", () -> new {c}({p}));' for i, c, p, _ in ITEMS]
models = [f'        this.generateFlatItem(ModItems.{i.upper()});' for i, _, _, flat in ITEMS if flat]
lang = [f'        this.addItem(ModItems.{i.upper()}, "{name(i)}");' for i, *_ in ITEMS]
lang += [f'        this.add("tooltip.forbidden_arcanus.{k}", "{v}");' for k, v in [
    ('obsidian_skull_shield', oldlang.get('tooltip.forbidden_arcanus.obsidian_skull_shield', 'Protects from fire while held')),
    ('forbiddenmicon', 'Right-click to read about forbidden and arcane things'),
    ('sanity_meter.aureal', 'Aureal: %s/%s')]]
p = J + 'core/init/ModItems.java'
print('items', insert_before_last_brace(p, java))
for imp in [f'com.stal111.forbidden_arcanus.common.item.{c}' for _, c, _, _ in ITEMS] + ['net.minecraft.util.Unit', 'net.minecraft.world.item.Rarity']:
    if f'import {imp};' not in open(p).read(): ensure_import(p, imp)
print('models', insert_after(J + 'data/model/ModItemModels.java', 'this.generateFlatItem(ARMOR, ModItems.MORTEM_BOOTS, ModelTemplates.FLAT_ITEM);', models))
print('lang', insert_after(J + 'data/LangProvider.java', 'this.addItem(ModItems.TYR_HELMET, "Tyr Helmet");', lang))
p = J + 'core/init/other/ModCreativeModeTabs.java'; s = open(p).read()
anchor = '                            output.accept(ModItems.SOUL_EXTRACTOR.get());\n'
add = ''.join(f'                            output.accept(ModItems.{i.upper()}.get());\n' for i, *_ in ITEMS if f'ModItems.{i.upper()}.get()' not in s)
assert anchor in s; open(p, 'w').write(s.replace(anchor, anchor + add, 1))
json.dump({'materials': [i for i, _, _, flat in ITEMS if flat]}, open('tools/batch4.json', 'w'), indent=1)
