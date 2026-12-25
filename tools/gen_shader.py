"""Lista os blocos de cada material do shader e empacota o zip em dist/."""
import glob, json, os, re, sys, zipfile
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'); H = R + '/shader/shaders'
own = {}
for f in sorted(glob.glob(R + '/mods/*/src/main/resources/assets/*/blockstates/*.json')): own.setdefault(f.split('/assets/')[1].split('/')[0], []).append(os.path.basename(f)[:-5])
pick = lambda rx: [f'{m}:{b}' for m, l in own.items() for b in l if re.search(rx, b)]
wool = 'white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black'.split()
M = {10: ['minecraft:water', 'minecraft:flowing_water'], 11: ['akujo_bestiary:mirror'],
     20: 'short_grass tall_grass:half=upper fern large_fern:half=upper dandelion poppy blue_orchid allium azure_bluet red_tulip orange_tulip white_tulip pink_tulip oxeye_daisy cornflower lily_of_the_valley torchflower wither_rose sunflower:half=upper lilac:half=upper rose_bush:half=upper peony:half=upper wheat carrots potatoes beetroots oak_sapling spruce_sapling birch_sapling cherry_sapling dead_bush sweet_berry_bush pink_petals'.split() + pick(r'^farm_|_crop$|_sapling$|_flower$|susuki|^grass'),
     22: 'tall_grass:half=lower large_fern:half=lower sunflower:half=lower lilac:half=lower rose_bush:half=lower peony:half=lower sugar_cane'.split(),
     21: [w + '_leaves' for w in 'oak spruce birch jungle acacia dark_oak mangrove cherry azalea flowering_azalea'.split()] + ['vine'] + pick('_leaves$'),
     30: 'glowstone shroomlight sea_lantern ochre_froglight pearlescent_froglight verdant_froglight lantern soul_lantern torch wall_torch soul_torch soul_wall_torch redstone_torch:lit=true jack_o_lantern lava flowing_lava fire soul_fire campfire:lit=true soul_campfire:lit=true end_rod redstone_lamp:lit=true magma_block beacon glow_lichen'.split() + pick(r'^lantern_|^floor_lamp$|^stone_lantern$|^gate$|^irori$|^kamado$') + ['akujo_bestiary:altar:lit=true']}
with open(H + '/block.properties', 'w') as f:
    f.write('# Gerado por tools/gen_shader.py\n'); [f.write(f'block.{k}={" ".join(v)}\n') for k, v in M.items()]
def clouds(n=256):
    """Mapa de nuvens que se repete sem emenda: ruído suave, com os valores espalhados por igual para o nublado ser exato."""
    import numpy as np; from PIL import Image
    r = np.random.default_rng(7); f = np.fft.fftfreq(n)[:, None]; k = np.hypot(f, np.fft.fftfreq(n)[None]); z = 0
    for lo, w in ((.03, 1.), (.075, .5), (.16, .2)): x = np.fft.ifft2(np.fft.fft2(r.standard_normal((n, n))) * np.exp(-(k / lo) ** 2)).real; z = z + w * x / x.std()
    v = z.ravel().argsort().argsort().reshape(n, n) * 256 // (n * n); os.makedirs(H + '/tex', exist_ok=True); Image.fromarray(v.astype('uint8')).convert('RGB').save(H + '/tex/nuvens.png', optimize=True)
clouds()
out = sys.argv[1] if len(sys.argv) > 1 else R + '/dist/Akujo-Luz-do-Reino.zip'; os.makedirs(os.path.dirname(out), exist_ok=True)
with zipfile.ZipFile(out, 'w', zipfile.ZIP_DEFLATED) as z:
    for d, _, fs in sorted(os.walk(R + '/shader')):
        for x in sorted(fs): p = os.path.join(d, x); i = zipfile.ZipInfo(os.path.relpath(p, R + '/shader'), (2026, 12, 24, 0, 0, 0)); i.compress_type = zipfile.ZIP_DEFLATED; z.writestr(i, open(p, 'rb').read())
print(out, os.path.getsize(out) // 1024, 'KB;', {k: len(v) for k, v in M.items()})
