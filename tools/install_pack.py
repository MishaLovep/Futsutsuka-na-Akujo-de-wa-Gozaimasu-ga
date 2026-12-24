"""Instala o .mrpack como um lançador faria (respeitando env) e confere as dependências dos mods.
Uso: install_pack.py pacote.mrpack destino [client|server] [cache]"""
import glob, hashlib, io, json, os, re, shutil, sys, urllib.request, zipfile
pack, dest, side = sys.argv[1], sys.argv[2], sys.argv[3] if len(sys.argv) > 3 else 'client'
cache = sys.argv[4] if len(sys.argv) > 4 else dest + '-cache'; os.makedirs(cache, exist_ok=True)
for d in ('mods', 'shaderpacks'): shutil.rmtree(f'{dest}/{d}', ignore_errors=True)
z = zipfile.ZipFile(pack); idx = json.loads(z.read('modrinth.index.json'))
for f in idx['files']:
    if f['env'][side] == 'unsupported': continue
    h = f['hashes']['sha512']; c = f'{cache}/{h[:24]}'
    if not os.path.exists(c): open(c, 'wb').write(urllib.request.urlopen(urllib.request.Request(f['downloads'][0], headers={'User-Agent': 'modpack-builder/0.1'}), timeout=90).read())
    assert hashlib.sha512(open(c, 'rb').read()).hexdigest() == h, f['path']
    os.makedirs(os.path.dirname(f'{dest}/{f["path"]}'), exist_ok=True); shutil.copy(c, f'{dest}/{f["path"]}')
for n in z.namelist():
    if n.startswith('overrides/') and not n.endswith('/'):
        o = f'{dest}/{n[10:]}'; os.makedirs(os.path.dirname(o), exist_ok=True); open(o, 'wb').write(z.read(n))
have, need = {'minecraft', 'java', 'fabricloader', 'mixinextras'}, []  # embutidos no carregador
def scan(data):
    j = zipfile.ZipFile(io.BytesIO(data))
    if 'fabric.mod.json' not in j.namelist(): return
    m = json.loads(j.read('fabric.mod.json').decode(), strict=False)
    have.update([m['id'], *(m['provides'] if 'provides' in m else [])]); need.extend((m['id'], d) for d in m.get('depends', {}))
    for x in m.get('jars', []): scan(j.read(x['file']))
for f in glob.glob(f'{dest}/mods/*.jar'): scan(open(f, 'rb').read())
miss = sorted({(a, b) for a, b in need if b not in have})
print(side, len(glob.glob(f'{dest}/mods/*.jar')), 'jars;', 'FALTAM ' + str(miss) if miss else 'dependências completas'); sys.exit(bool(miss))
