#!/usr/bin/env bash
# Hook do harness (executado apos cada edicao do agente): checagem RAPIDA, sem Maven,
# das regras de camadas e de SQL. Saida != 0 devolve a mensagem ao agente para ele corrigir.
cd "$(dirname "$0")/../.."
BASE=Src/main/java/br/edu/prj/eventos
ERROS=$(
  grep -rn "^import br.edu.prj.eventos.\(repositories\|services\|infra\)\|^import java.sql" $BASE/views 2>/dev/null | sed 's/^/[views->repo\/service\/infra\/sql] /'
  grep -rn "^import javax.swing\|^import java.sql\|^import br.edu.prj.eventos.views" $BASE/services 2>/dev/null | sed 's/^/[services->swing\/sql] /'
  grep -rn "^import java.sql\|^import javax.swing\|^import br.edu.prj.eventos.repositories" $BASE/controllers 2>/dev/null | sed 's/^/[controllers->sql\/swing\/repo] /'
  grep -rnE '"[^"]*(SELECT|INSERT|UPDATE|DELETE|WHERE)[^"]*"\s*\+\s*[a-z]' $BASE 2>/dev/null | sed 's/^/[SQL concatenado] /'
  grep -rnE 'prepareStatement\([^A-Z]' $BASE --include=*.java | sed 's/^/[SQL fora de constante] /'
  grep -rn "createStatement()" $BASE --include=*.java | grep -v Database.java | sed 's/^/[Statement sem parametros] /'
)
if [ -n "$ERROS" ]; then
  echo "HARNESS: violacoes encontradas (veja CLAUDE.md, secao Regras de arquitetura):" >&2
  echo "$ERROS" >&2
  exit 2
fi
exit 0
