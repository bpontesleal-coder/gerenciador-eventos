---
name: nova-funcionalidade
description: Roteiro para implementar uma nova funcionalidade no Gerenciador de Eventos respeitando as camadas (entity, repository, service, controller, view), com testes e documentação. Use quando pedirem um novo cadastro, campo, filtro ou tela.
---

# Skill: nova funcionalidade em camadas

## Pré-condições
- Ler `CLAUDE.md` (regras de arquitetura) e o requisito no enunciado.

## Passos (sempre nesta ordem)
1. **Entity** (`entities/`): campos + getters/setters. Sem lógica de banco ou tela.
2. **Banco** (`infra/Database.criarTabelas`): `CREATE TABLE IF NOT EXISTS` / nova coluna. Pensar em
   `UNIQUE`, `FOREIGN KEY` e `ON DELETE`.
3. **Repository** (`repositories/`): SQL em constante `private static final String`, com `PreparedStatement` e `?`. Método `mapear(ResultSet)`.
   Teste de integração em `Src/test/.../integration`.
4. **Service** (`services/`): primeira linha de cada método público = autorização
   (`autorizacao.exigirPerfil/exigirAutorDoEvento/exigirLeituraDoEvento`). Depois validação
   (`Validacoes`), depois regra de negócio, depois repository. Erros: `ValidacaoException`,
   `NegocioException`, `AcessoNegadoException`. Teste unitário com Mockito.
5. **Controller** (`controllers/`): método curto `return executar(() -> service.x(usuarioLogado(), ...), "msg")`.
6. **View** (`views/`): componentes com `Tema.comNome(...)`, botões com `Icones`, mensagens via `ctx.mensagens()`. A tela recebe só o `ContextoTela`.
   Operação destrutiva = `ctx.mensagens().confirmar(...)`.
7. **Ligação** (`infra/AppContext`): instanciar repository -> service -> controller.
8. **Testes**: caixa-preta (linha nova na tabela/CSV) e, se fizer parte do roteiro, E2E.
9. **Verificar**: `.agent/hooks/verificar.sh` até `HARNESS OK`.
10. **Documentar**: `Docs/ARQUITETURA.md` (se mudou o modelo) e `Docs/USO_DE_IA.md`.

## Critérios de sucesso
- `ArquiteturaTest` e o hook `checar-camadas.sh` sem violações.
- Testes novos cobrindo sucesso, validação e acesso negado.
