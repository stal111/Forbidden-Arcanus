import json, glob, os, re, sys
OLD = ['../Forbidden-Arcanus-1.20.x', '../Forbidden-Arcanus-1.19.2', '../Forbidden-Arcanus-1.18', '../Forbidden-Arcanus-1.16']
SRC = 'neoforge/src'
OUT = f'{SRC}/main/resources/data/forbidden_arcanus/recipe/ported/'
NS = 'forbidden_arcanus:'

b = json.load(open(sys.argv[1]))
wanted = set(sum((v for k, v in b.items() if k != 'layers'), [])) | set(sys.argv[2:])

reg = ''.join(open(f).read() for f in glob.glob(f'{SRC}/main/java/**/core/init/Mod*.java', recursive=True))
known = set(re.findall(r'"([a-z0-9_]+)"', reg))
colors = 'white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black'.split()
def exists(i): return i in known or any(i.startswith(c + '_') and i[len(c) + 1:] in known for c in colors)

existing_results = set()
for f in glob.glob(f'{SRC}/*/resources/data/*/recipe/**/*.json', recursive=True):
    if '/ported/' in f: continue
    r = json.load(open(f)).get('result')
    rid = r if isinstance(r, str) else (r or {}).get('id') or (r or {}).get('item')
    if rid: existing_results.add(rid)

TAGMAP = {'forge:ingots/obsidian': ('item', NS + 'obsidian_ingot'), 'forge:ingots/arcane_gold': ('item', NS + 'arcane_gold_ingot'),
          'forge:ingots/deorum': ('item', NS + 'arcane_gold_ingot'), 'forge:nuggets/arcane_gold': ('item', NS + 'arcane_gold_nugget'), 'forge:nuggets/deorum': ('item', NS + 'arcane_gold_nugget'), 'forge:rods/wooden': ('tag', 'c:rods/wooden'),
          'forge:ingots/iron': ('tag', 'c:ingots/iron'), 'forge:ingots/gold': ('tag', 'c:ingots/gold'),
          'forge:gems/diamond': ('tag', 'c:gems/diamond'), 'forge:ingots/netherite': ('tag', 'c:ingots/netherite'),
          'forge:nuggets/iron': ('tag', 'c:nuggets/iron'), 'forge:nuggets/gold': ('tag', 'c:nuggets/gold'),
          'forge:string': ('tag', 'c:strings'), 'forge:leather': ('tag', 'c:leathers'), 'forge:feathers': ('tag', 'c:feathers'),
          'forge:obsidian': ('tag', 'c:obsidians'), 'forge:bones': ('tag', 'c:bones'), 'forge:slimeballs': ('tag', 'c:slime_balls'),
          'forge:gems/arcane_crystal': ('item', NS + 'arcane_crystal'), 'forge:dusts/arcane_crystal': ('item', NS + 'arcane_crystal_dust'),
          'forge:ender_pearls': ('tag', 'c:ender_pearls'), 'forge:rods/blaze': ('tag', 'c:rods/blaze'), 'forge:chests/wooden': ('tag', 'c:chests/wooden')}
problems = []
def fix_ing(o, rel):
    if isinstance(o, list): return [fix_ing(x, rel) for x in o]
    if isinstance(o, dict):
        if 'tag' in o:
            t = o['tag']
            if t.startswith(NS) and t[len(NS):] not in modtags: problems.append(f'{rel}: unknown mod tag {t}'); return o
            if t.startswith('forge:'):
                if t not in TAGMAP: problems.append(f'{rel}: unmapped tag {t}'); return o
                k, v = TAGMAP[t]; return {k: v}
        if 'item' in o and o['item'].startswith(NS) and not exists(o['item'][len(NS):]):
            problems.append(f'{rel}: missing item {o["item"]}')
        return o
    return o
def fix_result(r):
    if isinstance(r, str): return {'id': r}
    out = {'id': r.get('item') or r.get('id')}
    if r.get('count', 1) != 1: out['count'] = r['count']
    ench = (r.get('nbt') or {}).get('Enchantments') if isinstance(r.get('nbt'), dict) else None
    if ench: out['components'] = {'minecraft:enchantments': {'levels': {e['id']: e['lvl'] for e in ench}}}
    return out

EXCLUDE = {l.strip() for l in open('tools/recipe_excludes.txt') if l.strip() and not l.startswith('#')}
modtags = {f.split('/tags/item/')[1][:-5] for f in glob.glob(f'{SRC}/*/resources/data/forbidden_arcanus/tags/item/**/*.json', recursive=True)}
done, skipped = {}, []
for v in OLD:
    for f in sorted(glob.glob(f'{v}/src/*/resources/data/forbidden_arcanus/recipe*/**/*.json', recursive=True)):
        j = json.load(open(f)); rel = f.split('/data/')[1]
        r = j.get('result'); rid = r if isinstance(r, str) else (r or {}).get('item') or (r or {}).get('id')
        if not rid or not rid.startswith(NS) or rid[len(NS):] not in wanted: continue
        if rid in existing_results: continue
        fname = os.path.basename(f)
        if fname in done or fname in EXCLUDE: continue
        t = j.get('type', '')
        if ':' not in t: t = 'minecraft:' + t
        if t == 'minecraft:smithing':
            skipped.append(f'{rel}: legacy smithing'); continue
        n_before = len(problems)
        out = {'type': t}
        for k in ('category', 'group', 'pattern', 'experience', 'cookingtime', 'show_notification'):
            if k in j: out[k] = j[k]
        for k in ('key', 'ingredients', 'ingredient', 'template', 'base', 'addition'):
            if k in j: out[k] = fix_ing(j[k], rel)
        out['result'] = fix_result(r)
        if len(problems) > n_before: skipped.append(problems[-1]); continue
        done[fname] = (out, v)
os.makedirs(OUT, exist_ok=True)
for fname, (out, v) in done.items():
    json.dump(out, open(OUT + fname, 'w'), indent=2)
got = {o['result']['id'][len(NS):] for o, _ in done.values()}
print(f'wrote {len(done)} recipes'); print('no recipe for:', sorted(wanted - got - {e[len(NS):] for e in existing_results}))
print('skipped:', *skipped, sep='\n  ')
