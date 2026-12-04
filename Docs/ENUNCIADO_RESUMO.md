# Resumo do enunciado (PRJ - Gerenciador de Eventos, versão 1.0 de 11/11/2026)

- Entrega: 11/12/2026 23h59 no 11CodeClass. Grupo de até 3 pessoas.
- Java desktop (Swing/JavaFX), SQLite, Maven, arquitetura em camadas, LLM obrigatória.
- Perfis: Administrador (usuários), Autor (eventos próprios, mídias, compartilhamento), Visualizador (eventos recebidos).
- Telas mínimas: Login, Usuários, Cadastro de usuário, Meus eventos, Cadastro de evento, Mídias do evento,
  Compartilhamento, Eventos compartilhados, Detalhes do evento, Minha conta, Sobre.
- Pontuação (42 pontos, nota limitada a 10): funcionalidades 11, persistência/mídias 6, interface/distribuição 4,
  arquitetura 6, uso de IA 7, testes/segurança 8.
- Núcleo mínimo para habilitar a correção: compila e executa, interface gráfica, login, cadastrar/consultar eventos,
  persistência, contas de teste dos 3 perfis.

## Onde cada requisito foi atendido
| Requisito | Onde |
|---|---|
| Telas mínimas | `views/` - Login (`LoginView`), Usuários (`UsuariosPanel`), Cadastro de usuário (`UsuarioFormDialog`), Meus eventos (`MeusEventosPanel`), Cadastro de evento (`EventoFormDialog`), Mídias (`MidiasDialog`), Compartilhamento (`CompartilhamentoDialog`), Eventos compartilhados (`EventosCompartilhadosPanel`), Detalhes (`DetalhesEventoDialog`), Minha conta (`MinhaContaDialog`), Sobre (`SobreDialog`) |
| Splash / ícone / ícones nos botões | `SplashScreenView`, `resources/icons`, `Icones` |
| Matriz de permissões na lógica | `services/Autorizacao` + testes `CP-PM-*` |
| Hash com salt | `infra/PasswordHasher` |
| Mídias no banco | `midias.conteudo BLOB` |
| Exportação/importação texto e binário | `ExportacaoService`, `ArquivoExportacaoJson`, `ArquivoExportacaoBinario` |
| Instalador | `Scripts/gerar-instalador.bat` |
| Testes (unit, integração, E2E, caixa-preta), cobertura | `Src/test/java`, `Docs/TESTES_E_COBERTURA.md` |
| Auditoria | `Docs/AUDITORIA_SEGURANCA.md`, `AuditoriaSegurancaTest`, `Scripts/auditoria.*` |
| Harness, skills, uso de IA | `CLAUDE.md`, `AGENTS.md`, `.agent/` (settings, hooks, skills), `Docs/USO_DE_IA.md` |
