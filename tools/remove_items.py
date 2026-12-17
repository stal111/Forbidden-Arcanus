import json, os, re, glob, sys
SRC = 'neoforge/src/main/'
JAVA = SRC + 'java/com/stal111/forbidden_arcanus/'
RES = SRC + 'resources/'
spec = json.load(open(sys.argv[1]))
merge = spec.get('merge', {})
remove = list(dict.fromkeys(spec.get('remove', []) + list(merge)))
consts = {i.upper() for i in remove}
javafiles = glob.glob(JAVA + '**/*.java', recursive=True)
AUX = [f for f in javafiles if '/data/' in f] + [JAVA + p for p in ['core/init/other/ModCreativeModeTabs.java', 'core/init/other/ModFlammables.java',
       'core/init/other/CompostableRegistry.java', 'common/CommonSetup.java', 'client/ClientSetup.java', 'client/event/RegisterExtensionEvents.java']]
def drop_from_lists(line, c):
    pat = r'Mod(?:Items|Blocks)\.' + c + r'(?:\.get\(\))?(?:\.asItem\(\))?'
    if re.search(r'\.(add|addTags)\(', line) and len(re.findall(r'Mod(?:Items|Blocks)\.[A-Z0-9_]+', line)) > 1:
        line = re.sub(pat + r',\s*', '', line)
        line = re.sub(r',\s*' + pat + r'(?=\))', '', line)
        return line
    return None if re.search(r'Mod(?:Items|Blocks)\.' + c + r'\b', line) else line
for f in AUX:
    if not os.path.exists(f): continue
    out = []
    for line in open(f).read().split('\n'):
        if 'PortedBlockModels' in f and any(f'model(output, "{i}",' in line for i in remove): continue
        for c in consts:
            if line is None: break
            if re.search(r'\b' + c + r'\b', line): line = drop_from_lists(line, c)
        if line is not None: out.append(line)
    open(f, 'w').write('\n'.join(out))
for f in [JAVA + 'core/init/ModItems.java', JAVA + 'core/init/ModBlocks.java']:
    s = open(f).read().split('\n')
    open(f, 'w').write('\n'.join(l for l in s if not any(re.search(r'\b' + c + r'\s*=\s*HELPER', l) for c in consts)))
removed = 0
A = RES + 'assets/forbidden_arcanus/'
for i in remove:
    for pat in [f'blockstates/{i}.json', f'models/item/{i}.json', f'models/item/{i}_*.json', f'models/block/{i}.json', f'models/block/{i}_*.json',
                f'textures/item/{i}.png*', f'textures/item/*/{i}.png*', f'textures/block/{i}.png*', f'textures/block/{i}_*.png*']:
        for p in glob.glob(A + pat):
            os.remove(p); removed += 1
for p in glob.glob(RES + 'data/forbidden_arcanus/recipe/ported/*.json'):
    j = json.load(open(p)); rid = (j.get('result') or {}).get('id', '').split(':')[-1]
    if rid in remove: os.remove(p); removed += 1; continue
    s = open(p).read(); o = s
    for i, t in merge.items(): s = s.replace(f'"forbidden_arcanus:{i}"', f'"{t}"')
    if s != o: open(p, 'w').write(s)
    left = [i for i in remove if f'"forbidden_arcanus:{i}"' in s]
    if left: print('recipe still uses removed', os.path.basename(p), left)
p = JAVA + 'core/init/PortAliases.java'; s = open(p).read()
for i, t in merge.items():
    entry = f'"forbidden_arcanus:{i}", "{t}"'
    if entry not in s:
        s = s.replace('    public static final Map<String, String> REPLACED_BY = Map.of(\n', f'    public static final Map<String, String> REPLACED_BY = Map.of(\n            {entry},\n', 1)
open(p, 'w').write(s)
print('removed files', removed, 'ids', len(remove))
