"""Consulta o Modrinth e grava pack/thirdparty.json com a versão mais recente de cada mod para Fabric 1.21.1."""
import json, os, sys, urllib.parse, urllib.request
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')
MODS = [l.split('#')[0].strip() for l in open(f'{R}/pack/thirdparty.txt') if l.split('#')[0].strip()]
API = 'https://api.modrinth.com/v2'
def get(u): return json.load(urllib.request.urlopen(urllib.request.Request(API + u, headers={'User-Agent': 'modpack-builder/0.1'}), timeout=30))
SHADERS = {'complementary-reimagined'}  # vão para shaderpacks/, desligados por padrão
CLIENT_ONLY = {'e4mc'}  # num servidor dedicado ele abriria o servidor para a internet sem ninguém pedir
Q = '?' + urllib.parse.urlencode({'loaders': '["fabric"]', 'game_versions': '["1.21.1"]'})
done, out, queue = set(), [], [(m, True) for m in MODS]
while queue:
    slug, top = queue.pop(0); p = get(f'/project/{slug}')
    if p['id'] in done: continue
    done.add(p['id']); sh = slug in SHADERS
    vs = get(f'/project/{p["id"]}/version{Q.replace("fabric", "iris") if sh else Q}')
    if not vs: print('SEM VERSÃO:', slug); continue
    v = next((x for x in vs if x['version_type'] == 'release'), vs[0]); f = next((x for x in v['files'] if x['primary']), v['files'][0])
    # O cliente recebe sempre tudo: em mundo solo ele também é o servidor. Há mods "só de servidor"
    # no Modrinth (Lithostitched) dos quais outros dependem para o jogo abrir.
    server = 'unsupported' if p['server_side'] == 'unsupported' or slug in CLIENT_ONLY else 'required'
    out.append({'slug': p['slug'], 'title': p['title'], 'version': v['version_number'], 'license': p['license']['id'], 'dependency': not top, 'file': {'path': ('shaderpacks/' if sh else 'mods/') + f['filename'], 'hashes': {'sha1': f['hashes']['sha1'], 'sha512': f['hashes']['sha512']}, 'env': {'client': 'required', 'server': server}, 'downloads': [f['url']], 'fileSize': f['size']}})
    queue += [(d['project_id'], False) for d in v['dependencies'] if d['dependency_type'] == 'required' and d['project_id']]
json.dump(out, open(f'{R}/pack/thirdparty.json', 'w'), indent=1, ensure_ascii=False); print(len(out), 'mods:', ', '.join(o['title'] for o in out))
