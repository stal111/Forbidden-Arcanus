import json, os
D = 'neoforge/src/main/resources/data/forbidden_arcanus/recipe/ported/'
NS = 'forbidden_arcanus:'
for f in [l.strip() for l in open('tools/recipe_excludes.txt') if l.strip() and not l.startswith('#')]:
    if os.path.exists(D + f): os.remove(D + f)
def w(name, d): json.dump(d, open(D + name + '.json', 'w'), indent=2)
def items(*ids): return [{'item': NS + i} for i in ids]
for p, logs in [('mysterywood', ['mysterywood_log', 'mysterywood', 'stripped_mysterywood_log', 'stripped_mysterywood'])]:
    w(f'{p}_planks', {'type': 'minecraft:crafting_shapeless', 'category': 'building', 'group': 'planks', 'ingredients': [items(*logs)], 'result': {'id': f'{NS}{p}_planks', 'count': 4}})
print('overrides written')
