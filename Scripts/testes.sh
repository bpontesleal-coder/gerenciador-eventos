#!/usr/bin/env bash
# Roda TODOS os testes e gera a cobertura JaCoCo. Sem monitor (servidor/CI), usa Xvfb para os testes E2E de interface.
set -e
cd "$(dirname "$0")/.."
if [ -z "${DISPLAY:-}" ] && [ "$(uname -s)" != "Darwin" ] && command -v xvfb-run >/dev/null; then
  xvfb-run -a mvn clean verify "$@"
else
  mvn clean verify "$@"
fi
echo "Relatorio de testes:    target/surefire-reports/"
echo "Relatorio de cobertura: target/site/jacoco/index.html"
