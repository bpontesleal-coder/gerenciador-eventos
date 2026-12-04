#!/usr/bin/env bash
# Ferramentas auxiliares da documentação (Linux/macOS):
#   Scripts/ferramentas.sh capturas   -> gera Docs/imagens/*.png (precisa de tela ou Xvfb)
#   Scripts/ferramentas.sh exemplos   -> gera Docs/exemplos/ (exportações JSON e binária de exemplo)
set -e
cd "$(dirname "$0")/.."
mvn -q test-compile
mvn -q dependency:build-classpath -Dmdep.outputFile=target/cp.txt > /dev/null
CP="target/classes:target/test-classes:$(cat target/cp.txt)"
case "${1:-}" in
  capturas) X=""; [ -z "${DISPLAY:-}" ] && X="xvfb-run -a"
            $X java -cp "$CP" br.edu.prj.eventos.ferramentas.GeradorCapturas Docs/imagens ;;
  exemplos) java -cp "$CP" br.edu.prj.eventos.ferramentas.GerarDadosDemo Docs/exemplos ;;
  *) echo "uso: $0 capturas|exemplos"; exit 1 ;;
esac
