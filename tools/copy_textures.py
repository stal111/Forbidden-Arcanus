import json, glob, os, shutil, sys
OLD = ['../Forbidden-Arcanus-26.1', '../Forbidden-Arcanus-1.20.x', '../Forbidden-Arcanus-1.19.2', '../Forbidden-Arcanus-1.18', '../Forbidden-Arcanus-1.16']
DST = 'neoforge/src/main/resources/assets/forbidden_arcanus/textures/'
def find(name, sub='item'):
    for v in OLD:
        hits = [h for h in glob.glob(f'{v}/**/assets/forbidden_arcanus/textures/{sub}/**/{name}.png', recursive=True) if '/build/' not in h]
        if hits: return sorted(hits, key=len)[0]
def copy(src, dst):
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    if os.path.exists(dst): return 'exists'
    shutil.copy(src, dst)
    if os.path.exists(src + '.mcmeta'): shutil.copy(src + '.mcmeta', dst + '.mcmeta')
    return 'copied'
missing = []
b = json.load(open(sys.argv[1]))
for folder, ids in [('item/', b.get('materials', [])), ('item/tool/', b.get('tools', [])), ('item/armor/', b.get('armor', []))]:
    for i in ids:
        s = find(i)
        if s: print(copy(s, DST + folder + i + '.png'), i, '<-', s.split('/')[1])
        else: missing.append(i)
for layer in b.get('layers', []):
    s = find(layer, 'models/armor')
    if s: print(copy(s, DST + 'models/armor/' + layer + '.png'), layer)
    else: missing.append(layer)
print('MISSING', missing)
