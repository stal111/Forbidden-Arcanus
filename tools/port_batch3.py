import json
src = open('tools/port_batch1.py').read().split('# ---- tiers')[0]
ns = {}; exec(src, ns)
J, name, insert_after, insert_before_last_brace, ensure_import = ns['J'], ns['name'], ns['insert_after'], ns['insert_before_last_brace'], ns['ensure_import']

MOBS = [('pufferfish', 'WATER', 'BUCKET_EMPTY_FISH'), ('salmon', 'WATER', 'BUCKET_EMPTY_FISH'), ('cod', 'WATER', 'BUCKET_EMPTY_FISH'),
        ('tropical_fish', 'WATER', 'BUCKET_EMPTY_FISH'), ('bat', 'EMPTY', None), ('squid', 'WATER', 'BUCKET_EMPTY_FISH'),
        ('glow_squid', 'WATER', 'BUCKET_EMPTY_FISH'), ('bee', 'EMPTY', None), ('magma_cube', 'EMPTY', None), ('strider', 'LAVA', None),
        ('slime', 'EMPTY', None), ('chicken', 'EMPTY', None), ('axolotl', 'WATER', 'BUCKET_EMPTY_AXOLOTL'), ('allay', 'EMPTY', None)]
SOUPS = [('mushroom_stew', '() -> Items.MUSHROOM_STEW', 'new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build()'),
         ('beetroot_soup', '() -> Items.BEETROOT_SOUP', 'new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).build()'),
         ('bat_soup', 'ModItems.BAT_SOUP', 'ModFoods.BAT_SOUP')]
java, models, lang, ids = [], [], [], []
for mob, fluid, sound in MOBS:
    i = f'edelwood_{mob}_bucket'; ids.append(i)
    snd = f'() -> SoundEvents.{sound}' if sound else 'null'
    java.append(f'    public static final ItemRegistryEntry<EdelwoodMobBucketItem> {i.upper()} = HELPER.register("{i}", () -> new EdelwoodMobBucketItem(() -> EntityType.{mob.upper()}, Fluids.{fluid}, {snd}, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1)));')
soup_props = '.component(ModDataComponents.BUCKET_CAPACITY, EdelwoodSoupBucketItem.CAPACITY).component(ModDataComponents.STORED_FLUID_AMOUNT, 1)'
for soup, item, food in SOUPS:
    i = f'edelwood_{soup}_bucket'; ids.append(i)
    java.append(f'    public static final ItemRegistryEntry<EdelwoodSoupBucketItem> {i.upper()} = HELPER.register("{i}", () -> new EdelwoodSoupBucketItem({item}, BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1).food({food}){soup_props}));')
ids.append('edelwood_suspicious_stew_bucket')
java.append('    public static final ItemRegistryEntry<EdelwoodSuspiciousStewBucketItem> EDELWOOD_SUSPICIOUS_STEW_BUCKET = HELPER.register("edelwood_suspicious_stew_bucket", () -> new EdelwoodSuspiciousStewBucketItem(BucketFamily.EDELWOOD_BUCKET, new Item.Properties().stacksTo(1).food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.6F).alwaysEdible().build()).component(DataComponents.SUSPICIOUS_STEW_EFFECTS, SuspiciousStewEffects.EMPTY)));')
for i in ids:
    models.append(f'        this.generateFlatItem(ModItems.{i.upper()});')
    lang.append(f'        this.addItem(ModItems.{i.upper()}, "{name(i)}");')

p = J + 'core/init/ModItems.java'
print('items', insert_before_last_brace(p, java))
for imp in ['com.stal111.forbidden_arcanus.common.item.bucket.EdelwoodMobBucketItem', 'com.stal111.forbidden_arcanus.common.item.bucket.EdelwoodSoupBucketItem',
            'com.stal111.forbidden_arcanus.common.item.bucket.EdelwoodSuspiciousStewBucketItem', 'com.stal111.forbidden_arcanus.common.item.bucket.BucketFamily',
            'com.stal111.forbidden_arcanus.common.item.ModFoods', 'net.minecraft.world.entity.EntityType', 'net.minecraft.world.level.material.Fluids',
            'net.minecraft.sounds.SoundEvents', 'net.minecraft.world.item.Items', 'net.minecraft.world.food.FoodProperties',
            'net.minecraft.core.component.DataComponents', 'net.minecraft.world.item.component.SuspiciousStewEffects']:
    if f'import {imp};' not in open(p).read(): ensure_import(p, imp)
print('models', insert_after(J + 'data/model/ModItemModels.java', 'this.generateFlatItem(ModItems.EDELWOOD_POWDER_SNOW_BUCKET);', models))
print('lang', insert_after(J + 'data/LangProvider.java', 'this.addItem(ModItems.TYR_HELMET, "Tyr Helmet");', lang))
p = J + 'core/init/other/ModCreativeModeTabs.java'; s = open(p).read()
anchor = [l for l in s.splitlines(True) if 'EDELWOOD_POWDER_SNOW_BUCKET' in l or 'EDELWOOD_MILK_BUCKET' in l][-1]
add = ''.join(f'                            output.accept(ModItems.{i.upper()}.get());\n' for i in ids if f'ModItems.{i.upper()}.get()' not in s)
open(p, 'w').write(s.replace(anchor, anchor + add, 1))
json.dump({'materials': ids}, open('tools/batch3.json', 'w'), indent=1)
