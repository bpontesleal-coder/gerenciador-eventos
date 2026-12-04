---
name: testes-automatizados
description: Executa os testes do Gerenciador de Eventos (unitários, integração, caixa-preta, E2E e segurança), coleta os resultados, diagnostica falhas e orienta a correção. Use após qualquer alteração de código ou quando pedirem para "rodar os testes".
---

# Skill: testes automatizados

## Objetivo
Garantir, com evidência reproduzível, que o sistema continua correto depois de uma alteração.

## Pré-condições
- JDK 17+ e Maven 3.9+ no PATH (`java -version`, `mvn -v`).
- Para os testes E2E de interface e preciso uma tela. Windows/macOS: normal. Linux sem monitor: `xvfb-run`.
- Os testes NUNCA usam o banco real (`~/.gerenciador-eventos/eventos.db`): cada teste cria um SQLite
  temporário via `TestSupport` + `@TempDir`.

## Mapa dos testes
| Nível / técnica | Pacote | O que cobre |
|---|---|---|
| Unitário (JUnit + Mockito) | `unit` | Validações, regras e autorização dos Services com repositórios mockados; `ArquiteturaTest` |
| Integração | `integration` | Services + Repositories + SQLite real; BLOB; exportação/importação |
| Caixa-preta | `blackbox` | Casos derivados do enunciado (partições, limites, matriz de permissões) - `Docs/testes/CASOS_CAIXA_PRETA.md` |
| E2E | `e2e` | Roteiro 11.2 do enunciado (controllers) e GUI Swing (clicando nos botões) |
| Segurança | `seguranca` | Itens SEG-01..07 da auditoria |

## Passos
1. Rodar tudo: `Scripts/testes.sh` (Linux/macOS) ou `Scripts\testes.bat` (Windows).
   Equivale a `mvn clean verify` (testes + relatório JaCoCo).
2. Ler o resumo no final da saída do Maven: `Tests run: X, Failures: F, Errors: E, Skipped: S`.
3. Se `F + E > 0`, seguir "Diagnóstico". Se `S > 0`, verificar se foram os testes de GUI sem tela
   (mensagem "Sem tela disponível") e rodar de novo com tela/Xvfb.
4. Rodar novamente SOMENTE o que falhou enquanto corrige: `mvn test -Dtest=Classe#metodo -Djacoco.skip=true`.
5. Ao final, rodar a suíte completa uma vez para confirmar.

## Coleta de resultados
- `target/surefire-reports/*.txt` (resumo por classe) e `TEST-*.xml` (detalhe, usado por CI).
- Contagem total: `grep -h -o 'tests="[0-9]*"' target/surefire-reports/TEST-*.xml`.
- Copiar o resumo para `Docs/relatorios/` quando for gerar evidência para entrega.

## Diagnóstico de falhas (árvore de decisão)
| Sintoma | Causa provável | Correção orientada |
|---|---|---|
| `AssertionFailedError` em `CaixaPretaTest` com id `CP-xx` | Regra de validação/permissão mudou | Conferir o requisito na tabela de casos; corrigir o SERVICE, não o teste |
| `AcessoNegadoException` inesperada | Perfil/autoria errado no teste ou regra em `Autorizacao` | Ver qual `exigir*` foi chamado e a matriz 2.4 |
| `DataAccessException` / `SQLITE_CONSTRAINT` | Violação de UNIQUE/FK | Ver `Database.criarTabelas`; tratar a regra antes no service |
| `HeadlessException` | GUI sem tela | Rodar com tela ou `xvfb-run -a mvn verify` |
| `ArquiteturaTest` falhou | Import proibido entre camadas | Mover a lógica para a camada certa (ver CLAUDE.md) |
| `ParameterResolution ... convert` | CSV dos testes parametrizados mal formatado | Conferir delimitador `;` e aspas `"` |
| Teste trava | Diálogo modal aberto ou regex com backtracking | Nos testes, passar uma implementação de `Mensagens` que registra as mensagens; simplificar a regex |

## Critérios de sucesso
- `BUILD SUCCESS` e `Failures: 0, Errors: 0`.
- Nenhum teste novo `@Disabled`; nenhum teste removido para passar.
- Relatório de cobertura gerado em `target/site/jacoco/index.html` (ver skill `cobertura-codigo`).

## Ao criar novos testes
- Service novo -> teste unitário com Mockito em `unit/` cobrindo sucesso, validação e acesso negado.
- Repository novo -> teste de integração em `integration/` usando `TestSupport.contextoVazio(@TempDir)`.
- Requisito novo do enunciado -> linha nova na tabela de caixa-preta e no CSV/`@CsvSource`.
