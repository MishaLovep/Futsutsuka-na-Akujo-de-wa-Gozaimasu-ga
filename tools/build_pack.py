"""Monta dist/: os jars próprios, o .mrpack (cliente e servidor) e um zip para instalação manual.

Os mods de terceiros não são redistribuídos: o .mrpack só aponta para os arquivos oficiais no Modrinth,
listados em pack/thirdparty.json (gerado por tools/fetch_thirdparty.py)."""
import glob, json, os, shutil, zipfile
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'); os.chdir(R)
P = dict(l.strip().split('=', 1) for l in open('gradle.properties') if '=' in l); V = P['mod_version']; LOADER = P['pack_loader_version']
NAME = 'Futsutsuka-na-Akujo-Modpack'
shutil.rmtree('dist', ignore_errors=True); os.makedirs('dist/mods')
jars = []
for m in 'core duel rpg bonds characters decor realm structures bestiary harvest jobs map recipes arsenal origins woods seasons mounts wardrobe gates'.split():
    j = f'mods/{m}/build/libs/akujo-{m}-{V}.jar'; assert os.path.exists(j), 'falta ' + j; shutil.copy(j, 'dist/mods'); jars.append(j)
third = json.load(open('pack/thirdparty.json')) if os.path.exists('pack/thirdparty.json') else []
index = {'formatVersion': 1, 'game': 'minecraft', 'versionId': V, 'name': 'Futsutsuka na Akujo: Corte das Donzelas', 'summary': 'RPG de fã inspirado em Futsutsuka na Akujo de wa Gozaimasu ga: personagens, laços, magia, chefes e palácios.',
         'files': [t['file'] for t in third], 'dependencies': {'minecraft': P['minecraft_version'], 'fabric-loader': LOADER}}
import subprocess, sys
SHADER = f'dist/Akujo-Luz-do-Reino-{V}.zip'; subprocess.run([sys.executable, 'tools/gen_shader.py', os.path.abspath(SHADER)], check=True, stdout=subprocess.DEVNULL)
def add_overrides(z, prefix):
    z.write(SHADER, prefix + 'shaderpacks/Akujo-Luz-do-Reino.zip')
    for f in glob.glob('pack/overrides/**/*', recursive=True):
        if os.path.isfile(f): z.write(f, prefix + os.path.relpath(f, 'pack/overrides'))
    for j in jars: z.write(j, prefix + 'mods/' + os.path.basename(j))
with zipfile.ZipFile(f'dist/{NAME}-{V}.mrpack', 'w', zipfile.ZIP_DEFLATED) as z:
    z.writestr('modrinth.index.json', json.dumps(index, indent=2, ensure_ascii=False)); add_overrides(z, 'overrides/')
with zipfile.ZipFile(f'dist/{NAME}-{V}-mods-proprios.zip', 'w', zipfile.ZIP_DEFLATED) as z:
    add_overrides(z, ''); z.write('docs/INSTALACAO.md', 'LEIA-ME.md')
print(len(jars), 'mods próprios,', len(third), 'de terceiros'); [print(os.path.getsize(f) // 1024, 'KB', f) for f in sorted(glob.glob('dist/*.*') + glob.glob('dist/mods/*'))]
