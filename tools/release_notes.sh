#!/bin/bash
# Separa em out/ o que a release precisa: versão, título, texto e arquivos.
set -euo pipefail
cd "$(dirname "$0")/.."
V=$(sed -n 's/^mod_version=//p' gradle.properties)
rm -rf out; mkdir -p out/files; echo "$V" > out/version
awk -v h="## $V" 'index($0, h) == 1 {on = 1; next} /^## / {on = 0} on' CHANGELOG.md > out/notes.md
sed -n "s/^## \($V.*\) (.*)$/\1/p" CHANGELOG.md > out/title
[ -s out/notes.md ] && [ -s out/title ] || { echo "CHANGELOG.md não tem a seção $V"; exit 1; }
cp downloads/*"-$V"* out/files/
unzip -qj "downloads/Futsutsuka-na-Akujo-Modpack-$V-mods-proprios.zip" 'mods/*.jar' -d out/files
cat >> out/notes.md <<N

### Downloads
- **Futsutsuka-na-Akujo-Modpack-$V.mrpack**: modpack completo (recomendado). Importe no Prism Launcher ou no Modrinth App.
- **Futsutsuka-na-Akujo-Modpack-$V-mods-proprios.zip**: só os mods deste projeto, para instalação manual.
- **Akujo-Luz-do-Reino-$V.zip**: só o shader. Já vem no modpack.
- **akujo-*.jar**: cada mod separado.
N
