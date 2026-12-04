# Instruções para o agente de programação (harness do projeto)

Este arquivo é lido automaticamente pelo Claude Code ao abrir o projeto. Outros agentes
(Copilot, Codex, Cline) leem `AGENTS.md`, que aponta para cá. O harness fica na pasta `.agent/`:
- `.agent/settings.json`: permissões e hooks (usar com `claude --settings .agent/settings.json`);
- `.agent/hooks/`: scripts executados pelos hooks e a verificação completa;
- `.agent/skills/`: procedimentos reutilizáveis (skills) em Markdown.

## Projeto
Gerenciador de Eventos: Java 17 + Swing (tema FlatLaf) + SQLite + Maven. Enunciado em `Docs/ENUNCIADO_RESUMO.md`.
Estrutura de pastas exigida: `Src/`, `Docs/`, `Scripts/`, `.agent/` e arquivos na raiz (o `pom.xml` aponta para `Src/`).

## Regras de arquitetura (verificadas por `ArquiteturaTest` e pelo hook `.agent/hooks/checar-camadas.sh`)
- `entities`: só dados, sem dependência de outras camadas.
- `repositories`: único lugar com SQL. Todo SQL é uma constante `private static final String`, executada com
  `PreparedStatement` e `?`. Filtros opcionais usam `(? IS NULL OR coluna = ?)`. Nunca montar SQL com texto.
- `services`: regras de negócio, validação e AUTORIZAÇÃO (classe `Autorizacao`, que relê o usuário no banco).
  Todo método público recebe o `Usuario solicitante` e confere perfil/autoria/compartilhamento antes de agir.
  Nunca devolver hash ou salt: usar `Usuario.semCredenciais()`.
- `controllers`: pegam o usuário da `Sessao`, chamam o service e devolvem `Resposta<T>` (mensagem amigável).
- `views`: Swing. Recebem só o `ContextoTela` (controllers + `Mensagens`). Nada de SQL, services, infra ou regra de negócio.
- Mensagens e confirmações passam por `ctx.mensagens()` (nos testes E2E é uma implementação que registra as mensagens).
- Todo botão usa `Tema.botao`/`Tema.botaoPrimario` com um ícone de `Icones` (SVG Tabler).
- Componentes que os testes E2E usam recebem nome com `Tema.comNome(...)`.

## Comandos
| Objetivo | Comando |
|---|---|
| Compilar | `mvn -q compile` |
| Rodar o app | `mvn -q -DskipTests package && java -jar target/gerenciador-eventos.jar` |
| Todos os testes + cobertura | `Scripts/testes.sh` (Linux/macOS) ou `Scripts\testes.bat` |
| Um teste | `mvn test -Dtest=NomeDaClasse` |
| Auditoria de segurança | `Scripts/auditoria.sh` |
| Verificação completa do harness | `.agent/hooks/verificar.sh` |

## Definição de pronto (o agente só declara uma tarefa concluída quando)
1. `.agent/hooks/verificar.sh` termina com `HARNESS OK`.
2. Toda regra nova tem teste unitário (service) e, se mexer no banco, teste de integração.
3. Nenhum segredo foi adicionado: senhas de demonstração ficam **só no README**; no código apenas hashes.
4. O registro em `Docs/USO_DE_IA.md` foi atualizado com o que foi pedido, o que o agente fez e o que foi revisado.

## Skills disponíveis (`.agent/skills/`)
- `testes-automatizados`: rodar testes, analisar falhas, orientar correção.
- `cobertura-codigo`: gerar e interpretar o relatório JaCoCo.
- `auditoria-seguranca`: executar a auditoria e atualizar `Docs/AUDITORIA_SEGURANCA.md`.
- `nova-funcionalidade`: passo a passo para criar uma funcionalidade respeitando as camadas.

## Não fazer
- Não desabilitar, apagar ou marcar `@Disabled` em teste para "ficar verde".
- Não colocar regra de permissão só na tela (esconder botão não é segurança).
- Não criar "atalhos" que contornem a `Autorizacao` (flags de administrador, modo debug, usuário fixo).
- Não gravar arquivos de mídia fora do banco (o conteúdo vai no BLOB).
- Não capturar `Exception`/`NullPointerException` genericamente para esconder erro: tratar o caso esperado.
