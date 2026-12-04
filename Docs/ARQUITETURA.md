# Arquitetura e escolhas técnicas

## Visão geral em camadas
```
 Views (Swing)  ->  Controllers  ->  Services  ->  Repositories  ->  SQLite (arquivo .db)
   telas            Resposta<T>      regras,        SQL JDBC fixo
   ContextoTela     sessão           validação,     e parametrizado
                                     AUTORIZAÇÃO
```
Cada camada só conhece a camada da direita. Isso é verificado automaticamente pelo teste
`ArquiteturaTest` (lê os `import` de cada pacote) e pelo hook do agente `.agent/hooks/checar-camadas.sh`.

| Camada | Pacote | Responsabilidade | Exemplos |
|---|---|---|---|
| Entities | `entities` | Dados do domínio, sem lógica de banco/tela | `Usuario`, `Evento`, `Midia`, `Compartilhamento` |
| Repositories | `repositories` | Único lugar com SQL; leitura/gravação de arquivos de exportação | `EventoRepository`, `ArquivoExportacaoBinario` |
| Services | `services` | Regras de negócio, validação, autorização | `EventoService`, `Autorizacao`, `Validacoes` |
| Controllers | `controllers` | Recebem a ação da tela, pegam o usuário da sessão, chamam o service e devolvem `Resposta<T>` com mensagem amigável | `EventoController`, `BaseController` |
| Views | `views` | Telas Swing; não têm SQL nem regra | `MeusEventosPanel`, `GaleriaMidiasPanel`, `VideoDialog` |
| Infra | `infra` | Conexão, criação das tabelas, sessão, hash de senha, montagem das dependências e dados iniciais | `Database`, `AppContext`, `DadosIniciais` |

`AppContext` faz a **injeção de dependências manual**: cria repositories → services → controllers.
`App` entrega às telas apenas um `ContextoTela` (record com os controllers e o serviço de `Mensagens`),
então uma tela não consegue, nem por engano, chamar um service ou um repository diretamente.

## Modelo de dados (entidades e relacionamentos)
```
usuarios (1) ----< (N) eventos              um autor tem vários eventos; cada evento tem UM autor
eventos  (1) ----< (N) midias               ON DELETE CASCADE (excluir evento apaga as mídias)
eventos  (N) >---< (N) usuarios(visualizador)  via tabela compartilhamentos
                       UNIQUE(evento_id, visualizador_id) impede compartilhamento repetido
```
| Tabela | Campos principais | Restrições |
|---|---|---|
| usuarios | id, nome, login, senha_hash, salt, perfil, ativo | login UNIQUE (sem diferenciar maiúsculas), perfil CHECK |
| eventos | id, nome, data (ISO), local, descricao, autor_id | FK autor_id → usuarios |
| midias | id, evento_id, tipo, nome_arquivo, mime_type, tamanho, data_inclusao, **conteudo BLOB** | FK com cascade, tipo CHECK |
| compartilhamentos | id, evento_id, visualizador_id, data_compartilhamento | UNIQUE(evento_id, visualizador_id), FKs com cascade |

## Principais classes
- `Autorizacao`: implementa a matriz 2.4. Métodos `exigirAutenticado`, `exigirPerfil`, `exigirAutorDoEvento`,
  `exigirLeituraDoEvento`. Toda operação pública dos services chama um deles **antes** de qualquer ação.
  O usuário é **relido do banco** a cada verificação (perfil e situação atuais, não a cópia da sessão), e a
  leitura de um evento consulta o compartilhamento a cada vez, por isso a revogação vale na próxima consulta.
- `PasswordHasher`: PBKDF2WithHmacSHA256, 210.000 iterações, salt aleatório de 16 bytes, comparação em tempo constante.
- `AuthService`: login com mensagem genérica (não revela se o login existe) e bloqueio após 5 falhas.
  Devolve o usuário **sem** hash e salt (`Usuario.semCredenciais()`); o mesmo vale para `UsuarioService`.
- Repositories: todo SQL é uma **constante** (`private static final String`). Filtros opcionais usam
  `(? IS NULL OR coluna LIKE ? ESCAPE '\')` e a ordenação usa `CASE WHEN ? = 'NOME'`, então nenhum texto
  digitado pelo usuário entra no SQL; o caractere de escape trata `%` e `_` digitados (`Sql.contem`).
- `MidiaService`: valida extensão, tamanho e conteúdo real (ImageIO / assinatura do vídeo) e grava os bytes no BLOB.
- `ExportacaoService` + `ArquivoExportacaoJson` / `ArquivoExportacaoBinario`: exportação e importação com
  remapeamento de ids, limite de 300 MB e mensagens próprias (`ArquivoInvalidoException`) para arquivos inválidos.
- `BaseController.executar(...)`: converte exceções em `Resposta.erro(mensagem)`; erros de banco ou inesperados
  viram mensagens genéricas (o detalhe técnico vai para o log, não para a tela).
- `Mensagens` / `MensagensSwing`: todas as mensagens e confirmações das telas passam por essa interface;
  nos testes E2E ela é implementada por uma classe que guarda as mensagens em vez de abrir janelas.
- `Tema` e `Icones`: identidade visual (FlatLaf + paleta roxo/laranja) e ícones SVG Tabler coloridos por tipo de ação.
- `VideoDialog`: player com JavaFX Media dentro de um `JFXPanel`; cada thread cuida da sua parte
  (`Platform.runLater` para o player, `SwingUtilities.invokeLater` para a tela) e o temporário é apagado ao fechar.

## Escolhas técnicas e motivos
| Decisão | Motivo |
|---|---|
| Swing com tema FlatLaf | Swing é pedido/aceito no enunciado; o FlatLaf deixa a interface moderna sem reescrever as telas |
| Ícones Tabler em SVG | Nítidos em qualquer tamanho, coloridos por tipo de ação (verde = criar/salvar, vermelho = excluir...) |
| JavaFX Media só para o player | O Swing não reproduz vídeo; o JavaFX é a biblioteca oficial de mídia do ecossistema Java e roda dentro da janela Swing |
| SQLite com `sqlite-jdbc` | Banco embarcado, recomendado no enunciado; um único arquivo |
| Mídias como BLOB no banco | Atende o critério "conteúdo no banco" e mantém acesso mesmo se o original sumir |
| JDBC puro com `PreparedStatement` e SQL em constantes (sem ORM) | Mais simples de explicar; SQL visível; proteção contra injeção |
| Dados iniciais em script SQL com hashes | Nenhuma senha aparece no código; o script é legível e versionado |
| Gson | Leitura/escrita de JSON confiável |
| Formato binário próprio com `DataOutputStream` | Atende o critério "arquivo binário" e é fácil de explicar; limites de tamanho evitam estouro de memória |
| Banco em `~/.gerenciador-eventos/` | Funciona instalado em qualquer máquina, sem caminhos fixos |
| Injeção de dependência manual (`AppContext`) | Sem framework; facilita trocar repositórios por mocks nos testes |
| jpackage | Gera instalador com Java embutido, ferramenta oficial do JDK |

## Fluxo de exemplo: visualizador abre uma imagem
1. `GaleriaMidiasPanel` (view) chama `ctx.midias().abrir(midiaId)`.
2. `MidiaController` pega o usuário da `Sessao` e chama `midiaService.obterConteudo(usuario, id)`.
3. `MidiaService` busca a mídia, busca o evento dela e chama `autorizacao.exigirLeituraDoEvento`.
4. `Autorizacao` relê o usuário no banco e consulta `CompartilhamentoRepository.existe(evento, usuario)`.
   Sem permissão → `AcessoNegadoException`.
5. O controller devolve `Resposta.erro("Você não tem permissão...")` ou os bytes; a view mostra a imagem.
