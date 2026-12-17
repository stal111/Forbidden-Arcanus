import json, glob, re, importlib.util, sys
sys.path.insert(0, 'tools')
spec = importlib.util.spec_from_file_location('b1', 'tools/port_batch1.py')
src = open('tools/port_batch1.py').read().split('# ---- tiers')[0]
ns = {}; exec(src, ns)
J, name, insert_after, insert_before_last_brace, ensure_import = ns['J'], ns['name'], ns['insert_after'], ns['insert_before_last_brace'], ns['ensure_import']
OLD = ns['OLD']

oldlang = {}
for v in reversed(OLD):
    for f in glob.glob(f'{v}/**/lang/en_us.json', recursive=True): oldlang.update(json.load(open(f)))

ITEMS = [
    ('zombie_arm', 'ZombieArmItem', 'new ZombieArmItem(new Item.Properties().stacksTo(1))', 'TOOL', 'FLAT_HANDHELD_ITEM'),
    ('shiny_zombie_arm', 'ZombieArmItem', 'new ZombieArmItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true))', 'TOOL', 'FLAT_HANDHELD_ITEM'),
    ('mystical_dagger', 'MysticalDaggerItem', 'new MysticalDaggerItem(ModTiers.MYSTICAL_DAGGER, 2.5F, -0.3F, new Item.Properties().stacksTo(1))', 'TOOL', 'FLAT_HANDHELD_ITEM'),
    ('slimec_pickaxe', 'PickaxeItem', 'new PickaxeItem(ModTiers.SLIMEC, new Item.Properties().attributes(DiggerItem.createAttributes(ModTiers.SLIMEC, 1.0F, -2.5F)))', 'TOOL', 'FLAT_HANDHELD_ITEM'),
    ('infernum_pickaxe', 'InfernumPickaxeItem', 'new InfernumPickaxeItem(ModTiers.INFERNUM, 1.0F, -2.8F, new Item.Properties().fireResistant())', 'TOOL', 'FLAT_HANDHELD_ITEM'),
    ('orb_of_temporary_flight', 'OrbOfTemporaryFlightItem', 'new OrbOfTemporaryFlightItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON))', None, 'FLAT_ITEM'),
    ('dark_soul', 'DarkSoulItem', 'new DarkSoulItem(new Item.Properties())', None, 'FLAT_ITEM'),
    ('cherry_peach', 'Item', 'new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.4F).build()))', None, 'FLAT_ITEM'),
    ('pixie', 'Item', 'new Item(new Item.Properties().stacksTo(1))', None, 'FLAT_ITEM'),
    ('corrupted_pixie', 'Item', 'new Item(new Item.Properties().stacksTo(1))', None, 'FLAT_ITEM'),
    ('rune_bag', 'Item', 'new Item(new Item.Properties())', None, 'FLAT_ITEM'),
    ('dark_rune_bag', 'Item', 'new Item(new Item.Properties())', None, 'FLAT_ITEM'),
    ('darkstone_upgrade_smithing_template', 'Item', None, None, 'FLAT_ITEM'),
]
java, models, lang = [], [], []
OLD_3D_MODELS = {'zombie_arm', 'shiny_zombie_arm'}
for i, typ, ctor, folder, tmpl in ITEMS:
    c = i.upper()
    if ctor is None:
        java.append(f'    public static final ItemRegistryEntry<Item> {c} = HELPER.register("{i}", SmithingTemplateConstants::createDarkstoneUpgradeTemplate);')
    else:
        java.append(f'    public static final ItemRegistryEntry<{typ}> {c} = HELPER.register("{i}", () -> {ctor});')
    if i in OLD_3D_MODELS: pass
    else: models.append(f'        this.generateFlatItem({folder}, ModItems.{c}, ModelTemplates.{tmpl});' if folder else f'        this.generateFlatItem(ModItems.{c});')
    lang.append(f'        this.addItem(ModItems.{c}, "{name(i)}");')
for k in ['tooltip.forbidden_arcanus.mystical_dagger', 'tooltip.forbidden_arcanus.infernum_pickaxe', 'tooltip.forbidden_arcanus.duration']:
    lang.append(f'        this.add("{k}", "{oldlang.get(k, "Duration")}");')
lang.append('        this.add("effect.forbidden_arcanus.darkened", "Darkened");')
lang.append('        this.add("effect.forbidden_arcanus.flight", "Flight");')

p = J + 'core/init/ModItems.java'
print('items', insert_before_last_brace(p, java))
for imp in ['com.stal111.forbidden_arcanus.common.item.ZombieArmItem', 'com.stal111.forbidden_arcanus.common.item.MysticalDaggerItem',
            'com.stal111.forbidden_arcanus.common.item.InfernumPickaxeItem', 'com.stal111.forbidden_arcanus.common.item.OrbOfTemporaryFlightItem',
            'com.stal111.forbidden_arcanus.common.item.SmithingTemplateConstants', 'net.minecraft.world.food.FoodProperties',
            'net.minecraft.world.item.Rarity', 'net.minecraft.core.component.DataComponents', 'com.stal111.forbidden_arcanus.common.item.DarkSoulItem']:
    s = open(p).read()
    if f'import {imp};' not in s and not re.search(r'import ' + re.escape(imp.rsplit('.', 1)[0]) + r'\.\*;', s): ensure_import(p, imp)
print('models', insert_after(J + 'data/model/ModItemModels.java', 'this.generateFlatItem(ARMOR, ModItems.MORTEM_BOOTS, ModelTemplates.FLAT_ITEM);', models))
print('lang', insert_after(J + 'data/LangProvider.java', 'this.addItem(ModItems.TYR_HELMET, "Tyr Helmet");', lang))
tags = ['        this.tag(ItemTags.PICKAXES).add(ModItems.SLIMEC_PICKAXE.get(), ModItems.INFERNUM_PICKAXE.get());',
        '        this.tag(ItemTags.SWORDS).add(ModItems.MYSTICAL_DAGGER.get());',
        '        this.tag(ItemTags.SHARP_WEAPON_ENCHANTABLE).add(ModItems.ZOMBIE_ARM.get(), ModItems.SHINY_ZOMBIE_ARM.get());']
print('tags', insert_after(J + 'data/server/tags/ModItemTagsProvider.java', 'this.tag(ModTags.Items.FIERY_INCOMPATIBLE);', tags))
p = J + 'core/init/other/ModCreativeModeTabs.java'; s = open(p).read()
anchor = '                            output.accept(ModItems.MORTEM_BOOTS.get());\n'
add = ''.join(f'                            output.accept(ModItems.{i.upper()}.get());\n' for i, *_ in ITEMS if f'ModItems.{i.upper()}.get()' not in s)
open(p, 'w').write(s.replace(anchor, anchor + add, 1))
json.dump({'materials': [i for i, _, _, f, _ in ITEMS if not f], 'tools': [i for i, _, _, f, _ in ITEMS if f]}, open('tools/batch2.json', 'w'), indent=1)
