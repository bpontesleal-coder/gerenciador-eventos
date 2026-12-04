---
name: cobertura-codigo
description: Gera o relatório de cobertura JaCoCo (linhas e ramos), interpreta os números por pacote/classe e aponta o que ainda não está testado. Use quando pedirem cobertura ou antes de uma entrega.
---

# Skill: cobertura de código (JaCoCo)

## Pré-condições
- Testes passando (skill `testes-automatizados`). O plugin `jacoco-maven-plugin` já está no `pom.xml`.

## Comandos
1. `Scripts/testes.sh` (ou `mvn clean verify`). O JaCoCo instrumenta os testes e gera:
   - `target/site/jacoco/index.html` (navegável, linhas em vermelho = não executadas)
   - `target/site/jacoco/jacoco.csv` (números por classe)
   - `target/site/jacoco/jacoco.xml`
2. Resumo numérico (sem abrir o navegador):
   ```bash
   python3 - <<'PY'
   import csv; from collections import defaultdict
   r=list(csv.DictReader(open('target/site/jacoco/jacoco.csv'))); p=defaultdict(lambda:[0,0,0,0])
   for x in r:
       a=p[x['PACKAGE']]; a[0]+=int(x['LINE_MISSED']); a[1]+=int(x['LINE_COVERED']); a[2]+=int(x['BRANCH_MISSED']); a[3]+=int(x['BRANCH_COVERED'])
   for k,v in sorted(p.items()): print(f"{k:40} linhas {100*v[1]/max(1,v[0]+v[1]):5.1f}%  ramos {100*v[3]/max(1,v[2]+v[3]):5.1f}%")
   PY
   ```
   No Windows sem Python: abrir o `index.html` e ler a linha "Total".

## Interpretação (o que escrever em Docs/TESTES_E_COBERTURA.md)
1. Total de linhas e de ramos (branches).
2. Por camada: services e repositories devem ser as mais cobertas (concentram as regras).
3. Listar classes com 0% e explicar POR QUE (ex.: dialogos modais, `App.main`, `ReprodutorVideo`
   que abre o player do sistema) e se e risco aceitável.
4. Ramos não cobertos importantes: abrir a classe no HTML, ver os diamantes amarelos/vermelhos e
   decidir se precisa de caso de teste (ex.: caminho de erro de I/O).
5. Não perseguir percentual arbitrário: priorizar regras de negocio e segurança.

## Critérios de sucesso
- Relatório gerado pela execução real (data/hora do arquivo atual).
- Documento atualizado com números, interpretação e lista do que falta testar.

## Falhas comuns
| Sintoma | Correção |
|---|---|
| `jacoco.exec` não existe | Testes não rodaram (verifique `-DskipTests`) |
| Cobertura 0% em tudo | `argLine` do surefire sem `@{argLine}` - já configurado no pom, não remover |
| GUI aparece 0% | Testes E2E de GUI foram pulados por falta de tela (usar Xvfb) |
