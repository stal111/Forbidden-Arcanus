import json, glob, os, shutil, sys
OLD = ['../Forbidden-Arcanus-26.1', '../Forbidden-Arcanus-1.20.x', '../Forbidden-Arcanus-1.19.2', '../Forbidden-Arcanus-1.18', '../Forbidden-Arcanus-1.16']
NS = 'forbidden_arcanus'
DST = 'neoforge/src/main/resources/assets/forbidden_arcanus/'
HAVE = ['neoforge/src/main/resources/assets/forbidden_arcanus/', 'neoforge/src/generated/resources/assets/forbidden_arcanus/']
missing, copied = [], []

def find(rel, prefer=None):
    order = ([prefer] if prefer else []) + [v for v in OLD if v != prefer]
    for v in order:
        hits = [h for h in glob.glob(f'{v}/**/assets/{NS}/{rel}', recursive=True) if '/build/' not in h]
        if hits: return hits[0], v
    return None, None
def have(rel): return any(os.path.exists(h + rel) for h in HAVE)
def put(src, rel):
    if have(rel): return
    os.makedirs(os.path.dirname(DST + rel), exist_ok=True)
    shutil.copy(src, DST + rel); copied.append(rel)
    if os.path.exists(src + '.mcmeta'): shutil.copy(src + '.mcmeta', DST + rel + '.mcmeta')

def texture(rl, ver):
    if ':' in rl and not rl.startswith(NS + ':'): return
    path = rl.split(':', 1)[-1]
    rel = f'textures/{path}.png'
    if have(rel): return
    src, _ = find(rel, ver)
    if src: put(src, rel)
    else: missing.append(rel)

def model(rl, ver, seen):
    if rl.startswith('builtin/') or (':' in rl and not rl.startswith(NS + ':')) or (':' not in rl): return
    path = rl.split(':', 1)[1]
    if path in seen: return
    seen.add(path)
    rel = f'models/{path}.json'
    src, v = (None, None)
    for h in HAVE:
        if os.path.exists(h + rel): src, v = h + rel, ver; break
    if src is None:
        src, v = find(rel, ver)
        if src is None: missing.append(rel); return
        put(src, rel)
    m = json.load(open(src))
    if 'parent' in m: model(m['parent'], v, seen)
    for t in m.get('textures', {}).values():
        if not t.startswith('#'): texture(t, v)
    for o in m.get('overrides', []): model(o['model'], v, seen)

def blockstate_models(bs):
    out = []
    def walk(o):
        if isinstance(o, dict):
            if 'model' in o and isinstance(o['model'], str): out.append(o['model'])
            for x in o.values(): walk(x)
        elif isinstance(o, list):
            for x in o: walk(x)
    walk(bs); return out

mode, ids = sys.argv[1], sys.argv[2:]
for i in ids:
    seen = set()
    if mode == 'blocks':
        rel = f'blockstates/{i}.json'
        src, v = find(rel)
        if not src: missing.append(rel); continue
        put(src, rel)
        for m in blockstate_models(json.load(open(src))): model(m, v, seen)
        isrc, iv = find(f'models/item/{i}.json', v)
        if isrc: model(f'{NS}:item/{i}', iv, seen)
    else:
        src, v = find(f'models/item/{i}.json')
        if not src: missing.append(f'models/item/{i}.json'); continue
        model(f'{NS}:item/{i}', v, seen)
print(f'copied {len(copied)} files'); print('MISSING', sorted(set(missing)))
