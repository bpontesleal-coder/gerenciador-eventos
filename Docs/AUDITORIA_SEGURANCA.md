# Relatório de auditoria de segurança

- **Escopo**: somente esta aplicação, executada localmente com banco de teste (item 7.6).
- **Data da execução**: 04/12/2026.
- **Como reproduzir**: `Scripts/auditoria.sh` (Linux/macOS) ou `Scripts\auditoria.bat` (Windows);
  opcionalmente `mvn -Pseguranca verify` (OWASP Dependency-Check). Procedimento completo na skill
  `.agent/skills/auditoria-seguranca/SKILL.md`.
- **Métodos**: (T) teste automatizado, (R) revisão de código dirigida, (F) ferramenta externa / consulta de base de CVEs.

## Resumo
| Categoria | Quantidade |
|---|---|
| Vulnerabilidades confirmadas e **corrigidas** | 4 |
| Vulnerabilidades confirmadas **pendentes** (risco aceito) | 1 |
| Suspeitas / limitações conhecidas | 1 |
| Verificações sem problemas | 14 |

## 1. Vulnerabilidades confirmadas
| Id | Achado | Como foi obtido | Situação |
|---|---|---|---|
| V-01 | **Login sem limite de tentativas**: era possível testar senhas sem parar (força bruta). | (R) leitura de `AuthService.autenticar`; (T) teste escrito antes da correção falhava. | **Corrigida**: bloqueio de 1 minuto após 5 falhas seguidas por login. Teste `SEG-02`. |
| V-02 | **Hash e salt das senhas chegavam às telas** (a lista do administrador e o usuário da sessão carregavam `senhaHash` e `salt`). Não eram exibidos, mas ficavam acessíveis na camada de apresentação. | (R) leitura de `UsuarioService`, `AuthService` e `UsuarioTableModel`. | **Corrigida**: services devolvem `Usuario.semCredenciais()`. Teste `SEG-09`. |
| V-03 | **Autorização confiava no objeto `Usuario` recebido**: uma conta desativada pelo administrador continuava operando até sair, e um objeto montado à mão poderia se passar por outro perfil. | (R) leitura de `Autorizacao`; (T) teste `SEG-08` falhava antes da correção. | **Corrigida**: `Autorizacao` relê o usuário no banco a cada operação e usa o perfil/situação de lá. |
| V-04 | **Senhas de demonstração no código-fonte** (`DadosIniciais` criava as contas com as senhas em texto). Ferramentas de varredura de segredos apontam esse padrão. | (R) + varredura de segredos. | **Corrigida**: os dados iniciais vêm de `db/dados-demonstracao.sql` com hashes PBKDF2 já calculados; as senhas ficam só no README. Teste `SEG-05`. |
| V-05 | **Banco SQLite não criptografado**: quem tiver acesso ao arquivo `~/.gerenciador-eventos/eventos.db` consegue ler eventos privados e mídias com qualquer leitor de SQLite (as senhas continuam protegidas por hash). | (R) + (manual) arquivo aberto com `sqlite3`. | **Pendente / risco aceito**: aplicação desktop de uso local; a proteção do arquivo depende das permissões do sistema operacional. Mitigação futura: SQLCipher ou criptografia das mídias. |

## 2. Suspeitas e limitações (não confirmadas como exploráveis)
| Id | Achado | Por que não foi confirmado / mitigação |
|---|---|---|
| S-01 | Vídeos em formatos que o player interno não decodifica (mov, avi, mkv, webm) são abertos no reprodutor do sistema a partir de um arquivo temporário. Um vídeo malicioso poderia explorar falha desse reprodutor. | O conteúdo é validado pela assinatura do formato, o temporário fica numa pasta exclusiva com nome gerado pelo sistema e a extensão vem de lista fixa. mp4/m4v tocam no player interno (JavaFX). O risco residual é do reprodutor externo. |

## 3. Verificações sem problemas
| Id | Item do enunciado | Verificação | Método / evidência |
|---|---|---|---|
| OK-01 | Armazenamento de senhas | PBKDF2-HMAC-SHA256, 210.000 iterações, salt aleatório (`SecureRandom`) de 16 bytes por usuário, comparação em tempo constante (`MessageDigest.isEqual`) | (T) `SEG-01` lê todas as colunas e o arquivo .db procurando as senhas; `PasswordHasherTest` |
| OK-02 | Credenciais expostas | Nenhuma chave, token ou senha no código e nos recursos (`.java`, `.sql`, `.properties`...) | (T) `SEG-05` varre `Src/main` |
| OK-03 | Login | Mensagem idêntica para login inexistente e senha errada; conta desativada não entra | (T) `CP-AU-01..07`, `SEG-07` |
| OK-04 | Separação de permissões | Matriz 2.4 conferida nos services, inclusive chamando funções diretamente | (T) `CP-PM-01..22`, `EventoServiceTest`, `UsuarioServiceTest` |
| OK-05 | Admin sem acesso ao conteúdo | Administrador não lista, detalha nem abre mídias de eventos | (T) `CP-PM-10/15/18`, `SEG-03` |
| OK-06 | Acesso sem autorização | Visualizador não autorizado não obtém evento nem mídia, nem tentando ids sequenciais | (T) `SEG-03` (enumera ids 1..20), `RoteiroProfessorE2ETest` |
| OK-07 | Acesso após revogação | Após revogar, lista, detalhes e mídias são negados na próxima consulta | (T) `ServicosIntegrationTest.compartilharRevogarEImpedirDuplicidade`, `InterfaceGraficaE2ETest` |
| OK-08 | Consultas SQL | Todo SQL é constante; 100% `PreparedStatement` com `?`; filtros opcionais com `? IS NULL OR ...`; `LIKE` com `ESCAPE`; ordenação por `CASE`; nenhuma concatenação | (T) `SEG-04` (análise do código), `RepositoriosIntegrationTest`, `CP-EV-19`, `CP-AU-06`; hook `checar-camadas.sh` |
| OK-09 | Validação de entradas | Campos obrigatórios, tamanhos máximos, datas válidas, login com caracteres permitidos | (T) `CaixaPretaTest` CP-EV/CP-LG/CP-SN |
| OK-10 | Arquivos e caminhos | Nome da mídia sem pastas (`../` removido); temporários com nome gerado pelo sistema, em pasta exclusiva, apagados ao fechar o player | (T) `MidiaServiceTest.removeCaminhoDoNomeDoArquivo`, `InterfaceGraficaE2ETest.playerDeVideoAbreEApagaOTemporarioAoFechar` |
| OK-11 | Mídias inválidas | Extensão fora da lista, arquivo vazio, acima do limite ou conteúdo falso são recusados | (T) `MidiaServiceTest` |
| OK-12 | Arquivos de importação | JSON inválido, binário sem assinatura, truncado, com quantidades absurdas ou acima de 300 MB geram erro controlado sem estourar memória | (T) `ExportacaoIntegrationTest.arquivoCorrompidoGeraMensagemClara`, `SEG-06` |
| OK-13 | Mensagens de erro | Erros de banco e inesperados mostram mensagem genérica; detalhes técnicos (caminhos, classes, SQL) vão só para o log | (R) `BaseController`, `ExportacaoService`, `App` |
| OK-14 | APIs perigosas | Nenhum uso de `Runtime.exec`, `ProcessBuilder`, `ObjectInputStream`, reflexão, `Random` para segurança ou hashes fracos (MD5/SHA-1) | (R) busca no código-fonte; a desserialização usa Gson em classes DTO simples e um leitor binário próprio com limites |

## 4. Dependências com vulnerabilidades conhecidas
Todas as bibliotecas estão na **versão mais recente publicada** no Maven Central em 04/12/2026
(o JavaFX na última versão da linha 21 LTS, a mais nova compatível com Java 17).

| Dependência | Versão usada | CVEs conhecidos da biblioteca | Situação |
|---|---|---|---|
| org.xerial:sqlite-jdbc | 3.54.1.0 | CVE-2023-32697 (execução remota quando a URL JDBC é controlada pelo atacante), afeta versões **< 3.41.2.2** | Não afetado (versão posterior; além disso a URL do banco não vem do usuário) |
| com.google.code.gson:gson | 2.15.0 | CVE-2022-25647 (desserialização), afeta versões **< 2.8.9** | Não afetado |
| com.formdev:flatlaf / flatlaf-extras | 3.8 | nenhum conhecido | Sem impacto |
| com.github.weisj:jsvg (via flatlaf-extras) | 2.2.0 | nenhum conhecido | Sem impacto |
| org.openjfx:javafx-* | 21.0.13.1 | as correções de segurança do JavaFX saem nas atualizações trimestrais; esta é a mais recente da linha 21 | Sem impacto conhecido |
| JUnit, Mockito, Byte Buddy | escopo `test` | não vão para o instalador | Sem impacto em produção |

**Como foi obtido**: (F) versões conferidas no `maven-metadata.xml` do Maven Central e CVEs consultados nas
bases NVD/GitHub Advisory ([NVD CVE-2023-32697](https://nvd.nist.gov/vuln/detail/CVE-2023-32697),
[GHSA-6phf-6h5g-97j2](https://github.com/advisories/GHSA-6phf-6h5g-97j2),
[NVD CVE-2022-25647](https://nvd.nist.gov/vuln/detail/CVE-2022-25647)).
A consulta automática `Scripts/verificar-dependencias.py` (API OSV) **não pôde ser executada no ambiente
de desenvolvimento** porque o acesso a `api.osv.dev` estava bloqueado (resultado "NAO VERIFICADO", registrado
honestamente em vez de "0 vulnerabilidades"). Para repetir: rodar `Scripts/auditoria.sh` com internet, ou
`mvn -Pseguranca verify` (OWASP Dependency-Check, a primeira execução demora para baixar a base NVD).

## 5. Correções realizadas durante a auditoria
1. Bloqueio por tentativas de login (V-01) + teste `SEG-02`.
2. Hash/salt removidos de tudo que sai dos services (V-02) + teste `SEG-09`.
3. Autorização relendo o usuário no banco (V-03) + teste `SEG-08`.
4. Senhas de demonstração substituídas por hashes num script SQL (V-04) + `SEG-05` mais rígido.
5. Todo SQL movido para constantes; filtros sem montar texto de consulta; `LIKE` com `ESCAPE` + `SEG-04` mais rígido.
6. Limite de 300 MB no arquivo de importação e mensagens de erro sem detalhes técnicos.
7. O script de dependências informava "0 vulnerabilidades" mesmo sem conseguir consultar; agora informa
   "NAO VERIFICADO" e retorna código 2.

## 6. Pendências recomendadas
- Criptografar o banco ou as mídias (V-05).
- Rodar o OWASP Dependency-Check com internet antes da entrega e anexar `target/dependency-check-report.html`.
