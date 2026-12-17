import json, os, re, sys
M = 'neoforge/src/main/resources/assets/forbidden_arcanus/models/item/'
J = 'neoforge/src/main/java/com/stal111/forbidden_arcanus/data/model/PortedBlockModels.java'
s = open(J).read()
added = []
for i in sys.argv[1:]:
    p = M + i + '.json'
    if not os.path.exists(p) or f'model(output, "{i}",' in s: continue
    js = json.dumps(json.load(open(p)), separators=(',', ':')).replace('\\', '\\\\').replace('"', '\\"')
    line = f'        model(output, "{i}", "{js}");\n'
    k = s.index('    }\n\n    private static void model(')
    s = s[:k] + line + s[k:]
    os.remove(p); added.append(i)
open(J, 'w').write(s)
print('embedded', len(added))
