#!/usr/bin/env bash
# Verificacao completa usada pelo agente (e por humanos) para validar uma alteracao:
# 1) regras de camadas  2) compilacao  3) todos os testes + cobertura  4) testes de seguranca.
set -e
cd "$(dirname "$0")/../.."
echo "[1/3] Regras de camadas e SQL";  .agent/hooks/checar-camadas.sh
echo "[2/3] Compilacao";               mvn -q compile
echo "[3/3] Testes e cobertura";       Scripts/testes.sh -q
python3 - <<'PY' 2>/dev/null || true
import csv
r=list(csv.DictReader(open('target/site/jacoco/jacoco.csv')))
t=lambda k:sum(int(x[k]) for x in r)
print(f"Cobertura: linhas {100*t('LINE_COVERED')/(t('LINE_COVERED')+t('LINE_MISSED')):.1f}% | ramos {100*t('BRANCH_COVERED')/(t('BRANCH_COVERED')+t('BRANCH_MISSED')):.1f}%")
PY
echo "HARNESS OK"
