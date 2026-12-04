#!/usr/bin/env bash
# Auditoria de seguranca reproduzivel. Uso: Scripts/auditoria.sh [--owasp]
#  1) testes automatizados de seguranca + matriz de permissoes + roteiro E2E
#  2) lista de dependencias e consulta de vulnerabilidades conhecidas (OSV)
#  3) (opcional --owasp) OWASP Dependency-Check, que baixa a base NVD (demorado)
set -u
cd "$(dirname "$0")/.."
SAIDA=target/auditoria; mkdir -p "$SAIDA"
RUN="mvn"; if [ -z "${DISPLAY:-}" ] && command -v xvfb-run >/dev/null; then RUN="xvfb-run -a mvn"; fi

rm -rf target/surefire-reports
echo "== 1. Testes de seguranca e autorizacao =="
$RUN -q test -Djacoco.skip=true \
  -Dtest='AuditoriaSegurancaTest,CaixaPretaTest,ServicosIntegrationTest,RoteiroProfessorE2ETest,RepositoriosIntegrationTest' \
  > "$SAIDA/testes-seguranca.log" 2>&1
STATUS_TESTES=$?
grep -h -o 'testsuite [^>]*name="[^"]*"[^>]*' target/surefire-reports/TEST-*.xml 2>/dev/null \
  | sed -E 's/.*name="([^"]*)".*tests="([0-9]*)".*failures="([0-9]*)".*/\1: \2 testes, \3 falhas/' > "$SAIDA/resumo-testes.txt"
cat "$SAIDA/resumo-testes.txt"

echo "== 2. Dependencias com vulnerabilidades conhecidas (OSV) =="
mvn -q -Dstyle.color=never dependency:list -DoutputFile=target/dependencias.txt -DincludeScope=test > /dev/null 2>&1
if command -v python3 >/dev/null; then
  python3 Scripts/verificar-dependencias.py "$SAIDA/dependencias-osv.md"; STATUS_DEP=$?
else
  echo "python3 nao encontrado: consulta OSV nao executada"; STATUS_DEP=2
fi

if [ "${1:-}" = "--owasp" ]; then
  echo "== 3. OWASP Dependency-Check =="
  mvn -Pseguranca -DskipTests verify && cp target/dependency-check-report.html "$SAIDA/" 2>/dev/null
fi

echo
echo "Testes: $([ $STATUS_TESTES -eq 0 ] && echo OK || echo FALHOU - ver $SAIDA/testes-seguranca.log)"
echo "Dependencias: $([ $STATUS_DEP -eq 0 ] && echo 'OK (nenhuma vulnerabilidade conhecida)' || ([ $STATUS_DEP -eq 2 ] && echo 'NAO VERIFICADAS (sem internet/python)' || echo 'VULNERABILIDADES ENCONTRADAS'))"
echo "Resultados em $SAIDA/"
exit $STATUS_TESTES
