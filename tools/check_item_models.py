import json, os, re, glob, zipfile, sys
NS = 'forbidden_arcanus'
ROOTS = ['neoforge/src/main/resources/assets', 'neoforge/src/generated/resources/assets']
VANILLA = zipfile.ZipFile('neoforge/build/moddev/artifacts/neoforge-21.1.197-client-extra-aka-minecraft-resources.jar')
VNAMES = set(VANILLA.namelist())
BUILTIN = {'builtin/generated', 'builtin/entity', 'minecraft:builtin/generated', 'minecraft:builtin/entity'}

def split(rl, default='minecraft'):
    return rl.split(':', 1) if ':' in rl else (default, rl)
def load(kind, rl):
    ns, path = split(rl)
    for r in ROOTS:
        p = f'{r}/{ns}/{kind}/{path}.json'
        if os.path.exists(p): return json.load(open(p))
    v = f'assets/{ns}/{kind}/{path}.json'
    if v in VNAMES: return json.loads(VANILLA.read(v))
    return None
def tex_exists(rl):
    ns, path = split(rl)
    return any(os.path.exists(f'{r}/{ns}/textures/{path}.png') for r in ROOTS) or f'assets/{ns}/textures/{path}.png' in VNAMES
def in_atlas(rl):
    ns, path = split(rl)
    return path.startswith(('block/', 'item/'))

def check(model_rl, seen=None, problems=None, textures=None, depth=0):
    seen = seen if seen is not None else set(); problems = problems if problems is not None else []; textures = textures if textures is not None else {}
    if model_rl in BUILTIN or depth > 20: return problems, textures, True
    if model_rl in seen: return problems, textures, False
    seen.add(model_rl)
    m = load('models', model_rl)
    if m is None:
        problems.append(f'missing model {model_rl}'); return problems, textures, False
    for k, v in m.get('textures', {}).items(): textures.setdefault(k, v)
    if 'loader' in m: return problems, textures, True
    if 'parent' in m:
        check(m['parent'] if ':' in m['parent'] or m['parent'].startswith('builtin') else m['parent'], seen, problems, textures, depth + 1)
    for o in m.get('overrides', []):
        check(o['model'], set(), problems, {}, depth + 1)
    return problems, textures, False

items = sorted(set(re.findall(r'register\w*\("([a-z0-9_]+)"', ''.join(open(f).read() for f in glob.glob('neoforge/src/main/java/**/core/init/ModItems.java', recursive=True)))))
blocks_with_items = set()
for line in open(glob.glob('neoforge/src/main/java/**/core/init/ModBlocks.java', recursive=True)[0]):
    m = re.search(r'register\w*\("([a-z0-9_]+)"', line)
    if m and 'withItem' in line: blocks_with_items.add(m.group(1))
bad = 0
for i in sorted(set(items) | blocks_with_items):
    problems, textures, _ = check(f'{NS}:item/{i}')
    for k, v in textures.items():
        if v.startswith('#'): continue
        rl = v if ':' in v else 'minecraft:' + v
        if not tex_exists(rl): problems.append(f'texture missing {k}={v}')
        elif not in_atlas(rl): problems.append(f'texture not in block atlas {k}={v}')
    if problems:
        bad += 1; print(f'{i}: ' + '; '.join(sorted(set(problems))))
print(f'{bad} item(s) with problems')
