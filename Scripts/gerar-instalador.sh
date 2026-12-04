#!/usr/bin/env bash
# Gera o instalador no Linux (.deb) ou macOS (.dmg) com jpackage. No Windows use gerar-instalador.bat.
set -euo pipefail
cd "$(dirname "$0")/.."
mvn -q -DskipTests package
rm -rf target/instalador && mkdir -p target/instalador/entrada
cp target/gerenciador-eventos.jar target/instalador/entrada/
case "$(uname -s)" in
  Darwin) TIPO=dmg; ICONE=Src/main/resources/icons/app-icon.png ;;
  *)      TIPO=deb; ICONE=Src/main/resources/icons/app-icon.png ;;
esac
COMUM=(--name gerenciador-eventos --app-version 1.0.0 --vendor "PRJ - Projeto de Sistemas"
       --input target/instalador/entrada --main-jar gerenciador-eventos.jar
       --main-class br.edu.prj.eventos.App --icon "$ICONE" --dest target/instalador)
if [ "$TIPO" = deb ]; then
  jpackage --type deb "${COMUM[@]}" --linux-shortcut --linux-menu-group "Office" || {
    echo "Falha no .deb; gerando app-image portatil"; jpackage --type app-image "${COMUM[@]}"; }
else
  jpackage --type dmg "${COMUM[@]}"
fi
ls -la target/instalador
