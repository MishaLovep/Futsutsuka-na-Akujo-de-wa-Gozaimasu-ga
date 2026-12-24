"""Verifica os recursos dentro dos jars realmente instalados pelo .mrpack."""
import io
import json
from pathlib import Path
from zipfile import ZipFile

from PIL import Image


def inspect(folder):
    pack, = folder.glob('*.mrpack')
    manual, = folder.glob('*-mods-proprios.zip')
    resources = {}
    with ZipFile(pack) as archive, ZipFile(manual) as alternative:
        assert archive.testzip() is None and alternative.testzip() is None
        index = json.loads(archive.read('modrinth.index.json'))
        version = index['versionId']
        jars = [p for p in archive.namelist() if p.endswith('.jar')]
        assert len(jars) == 20
        for path in jars:
            data = archive.read(path)
            assert data == alternative.read(path.removeprefix('overrides/'))
            with ZipFile(io.BytesIO(data)) as jar:
                assert jar.testzip() is None
                assert json.loads(jar.read('fabric.mod.json'))['version'] == version
                for name in jar.namelist():
                    if name.startswith('assets/') and name.endswith(('.json','.png','.mcmeta')):
                        resources[name] = jar.read(name)

    def dimensions(path):
        with Image.open(io.BytesIO(resources[path])) as im:
            im.verify()
            return im.size

    def read(path):
        return json.loads(resources[path])

    rigs = 0
    animated = 0
    for path in resources:
        if path.endswith('.png.mcmeta'):
            animation = read(path).get('animation')
            if animation:
                width, height = dimensions(path.removesuffix('.mcmeta'))
                assert height % width == 0, path
                for f in animation.get('frames', []):
                    index = f if isinstance(f,int) else f['index']
                    assert 0 <= index < height // width, path
                animated += 1
        if '/rigs/' in path:
            rig = read(path)
            bones = set()
            for b in rig['bones']:
                assert b['name'] not in bones
                assert 'parent' not in b or b['parent'] in bones
                bones.add(b['name'])
                for x,y,z,w,h,d,u,v,grow in b['cubes']:
                    assert 0 <= u and u + 2*(w+d) <= rig['size'], path
                    assert 0 <= v and v + h + d <= rig['size'], path
            dimensions(path.replace('rigs/', 'textures/entity/').replace('.json','.png'))
            rigs += 1

    assert rigs == 66
    assert dimensions('assets/akujo_core/textures/gui/palace.png') == (1672,941)
    assert dimensions('assets/akujo_core/textures/gui/title.png') == (1280,320)
    bosses = [key.split('.')[-1] for key in read('assets/akujo_bestiary/lang/pt_br.json')
              if key.startswith('boss.akujo.')]
    assert len(bosses) == 13
    assert dimensions('assets/akujo_origins/textures/gui/story/goddess.png') == (1672,941)
    for suffix in ('','_pulling_0','_pulling_1','_pulling_2'):
        assert dimensions('assets/akujo_core/textures/item/exorcist_bow'+suffix+'.png') == (32,32)
    for item in ('venom_hairpin','lion_dagger','celestial_blade'):
        assert dimensions('assets/akujo_bestiary/textures/item/'+item+'.png') == (64,64)
    for locale in ('pt_br','en_us'):
        strings=read('assets/akujo_bestiary/lang/'+locale+'.json')
        cues={key for key,value in strings.items() if key.startswith('cue.akujo.') and value.strip()}
        assert len(cues)==67
        for boss in bosses:
            count=sum(key.startswith('cue.akujo.'+boss+'.') for key in cues)
            assert count>=2 and all(f'cue.akujo.{boss}.{i+1}' in cues for i in range(count))
    for boss in bosses:
        assert dimensions('assets/akujo_bestiary/textures/gui/boss_'+boss+'.png') == (288,64)

    crops = [p for p in resources if p.startswith('assets/akujo_harvest/blockstates/farm_')]
    assert len(crops) == 24
    for path in crops:
        parts = read(path)['multipart']
        assert len(parts) == 7
        assert {p['when'].get('stage') for p in parts} == {None,'0','1','2','3','4'}
        assert {p['when'].get('watered') for p in parts} == {None,'true','false'}
        for p in parts:
            model = p['apply']['model'].split(':')[1]
            data = read('assets/akujo_harvest/models/'+model+'.json')
            for texture in data['textures'].values():
                dimensions('assets/akujo_harvest/textures/'+texture.split(':')[1]+'.png')
    gear = [p for p in resources if p.startswith('assets/akujo_arsenal/textures/item/') and p.endswith('.png')]
    assert len(gear) == 90
    for path in gear:
        assert dimensions(path) == ((64,512) if '_legend_' in path else (64,64))
        if '_legend_' in path:
            assert path+'.mcmeta' in resources
    print(f'{version} • {len(jars)} mods • {rigs} modelos articulados • {len(bosses)} barras • '
          f'{len(crops)} cultivos • {len(gear)} equipamentos • {animated} texturas animadas')


if __name__ == '__main__':
    inspect(Path(__file__).resolve().parents[1]/'dist')
