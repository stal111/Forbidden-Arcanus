import json, glob, collections
def ing(x):
    if isinstance(x, list): return '|'.join(sorted(ing(i) for i in x))
    if isinstance(x, str): return x
    return x.get('item') or ('#' + x['tag'] if 'tag' in x else json.dumps(x, sort_keys=True))
seen = collections.defaultdict(list)
for f in glob.glob('neoforge/src/*/resources/data/*/recipe/**/*.json', recursive=True):
    j = json.load(open(f)); t = j.get('type')
    if t == 'minecraft:crafting_shaped':
        rows = j['pattern']; w = max(map(len, rows)); rows = [r.ljust(w) for r in rows]
        k = ('shaped', tuple(tuple(ing(j['key'][c]) if c != ' ' else '' for c in r) for r in rows))
    elif t == 'minecraft:crafting_shapeless':
        k = ('shapeless', tuple(sorted(ing(i) for i in j['ingredients'])))
    elif t in ('minecraft:smelting', 'minecraft:blasting'):
        k = (t, ing(j['ingredient']))
    else: continue
    seen[k].append(f.split('/recipe/')[1] + ' -> ' + str(j['result'].get('id') if isinstance(j['result'], dict) else j['result']))
for k, v in seen.items():
    if len(v) > 1: print('CONFLICT', *v, sep='\n   ')
