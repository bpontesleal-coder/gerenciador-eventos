# Gerenciador de Eventos

Aplicação desktop em **Java 17 + Swing** para cadastrar, organizar, consultar e compartilhar eventos
(viagens, festas, formaturas, reuniões...) com imagens e vídeos. Trabalho da disciplina **PRJ - Projeto de Sistemas**.

**Integrantes:** Bruna Pontes Leal e Christian William Cunha Leite

![Tela do autor](Docs/imagens/03-autor-meus-eventos.png)

## Download (Windows)
Instalador pronto: [GerenciadorEventos-1.0.0.exe](https://github.com/bpontesleal-coder/gerenciador-eventos/releases/download/v1.0.0/GerenciadorEventos-1.0.0.exe)
(página da [Release v1.0.0](https://github.com/bpontesleal-coder/gerenciador-eventos/releases/tag/v1.0.0)).
Já traz o Java embutido: basta instalar e abrir pelo menu Iniciar. As contas de teste estão na seção 4.

## 1. Requisitos
| Item | Versão | Observação |
|---|---|---|
| JDK | 17 ou superior (testado com 21) | precisa ter `java` e `jpackage` |
| Maven | 3.9 ou superior | baixa as dependências sozinho |
| Sistema | Windows 10/11, Linux ou macOS | |
| WiX Toolset 3.14 | opcional | só para gerar o instalador `.exe` no Windows |
| Python 3 | opcional | só para a consulta de CVEs na auditoria |

Não é preciso instalar banco de dados: o SQLite é embarcado (biblioteca `sqlite-jdbc`).

## 2. Dependências (baixadas pelo Maven)
| Biblioteca | Uso | Licença |
|---|---|---|
| org.xerial:sqlite-jdbc 3.54.1.0 | banco SQLite | Apache 2.0 |
| com.google.code.gson:gson 2.15.0 | exportação/importação JSON | Apache 2.0 |
| com.formdev:flatlaf e flatlaf-extras 3.8 | tema visual moderno do Swing e ícones SVG | Apache 2.0 |
| org.openjfx:javafx-swing e javafx-media 21.0.13.1 | player de vídeo embutido (mp4/m4v) | GPL 2.0 + Classpath Exception |
| JUnit Jupiter 5.14.5 (teste) | testes automatizados | EPL 2.0 |
| Mockito 5.25.0 (teste) | mocks nos testes unitários | MIT |
| JaCoCo 0.8.16 (plugin) | cobertura de código | EPL 2.0 |
| OWASP Dependency-Check 13.0.0 (plugin, opcional) | CVEs das dependências | Apache 2.0 |

Ícones dos botões: [Tabler Icons](https://tabler.io/icons) 3.55.0 (licença MIT, arquivo em
`Src/main/resources/icons/tabler/LICENSE-tabler.txt`). Ícone do app, splash e mídias de exemplo: gerados pela equipe.

> O JavaFX tem bibliotecas nativas por sistema operacional. O Maven baixa automaticamente as do sistema
> em que o projeto é compilado; por isso o `.jar` e o instalador devem ser gerados no próprio Windows.

## 3. Compilar e executar
```bash
mvn clean package -DskipTests          # gera target/gerenciador-eventos.jar (com dependências)
java -jar target/gerenciador-eventos.jar
```
Atalhos: `Scripts\executar.bat` (Windows) ou `Scripts/executar.sh`. Também funciona `mvn compile exec:java`.

Na primeira execução o sistema cria o banco em `~/.gerenciador-eventos/eventos.db`
(no Windows: `C:\Users\<você>\.gerenciador-eventos\eventos.db`) e **popula os dados de demonstração**
(script `Src/main/resources/db/dados-demonstracao.sql` + mídias de exemplo).
Para usar outro arquivo: `java -Dge.db=C:\caminho\outro.db -jar target/gerenciador-eventos.jar`.
Para recomeçar do zero basta apagar o arquivo `eventos.db`.

## 4. Contas de teste (dados de demonstração, não são credenciais reais)
| Perfil | Login | Senha | Observação |
|---|---|---|---|
| Administrador | `admin` | `Admin@123` | gerencia usuários |
| Autor | `ana.autora` | `Autor@123` | 3 eventos (1 privado) com imagens e vídeos |
| Autor | `carlos.autor` | `Autor@123` | 1 evento |
| Visualizador | `bia.visual` | `Visual@123` | recebeu 2 eventos da Ana |
| Visualizador | `davi.visual` | `Visual@123` | recebeu "Formatura" (Ana) e "Trilha" (Carlos); **não** tem acesso a "Viagem" |
| Visualizador | `eva.inativa` | `Visual@123` | conta desativada (login recusado) |

As senhas acima existem **somente neste README**. No código e no script de dados iniciais ficam apenas
os hashes PBKDF2 com salt (o teste `SEG-05` garante isso).

**Problemas comuns: "Login ou senha inválidos" com as contas acima**
- Os dados de demonstração só são criados quando o banco está **vazio**. Se já existir um `eventos.db`
  de uma execução anterior (com usuários ou senhas alterados), ele é reaproveitado. Feche o programa,
  renomeie `%USERPROFILE%\.gerenciador-eventos\eventos.db` (Windows) ou `~/.gerenciador-eventos/eventos.db`
  e abra de novo: um banco novo é criado com as contas desta tabela.
- Use o ícone de olho do campo de senha para conferir o que foi digitado (Caps Lock, Num Lock de notebook
  ou espaço extra ao colar).
- Após 5 tentativas erradas o login fica bloqueado por 1 minuto (proteção contra tentativa e erro).

## 5. Roteiro de verificação (item 11.2 do enunciado)
1. `mvn clean package` e `java -jar target/gerenciador-eventos.jar`.
2. Entrar como **admin**: aba Usuários (filtros por nome/login/perfil, novo, editar, ativar/desativar, redefinir senha, excluir).
3. Entrar como **ana.autora**: *Novo evento* → selecionar → *Mídias* → *Adicionar mídias* (imagens e vídeos).
4. *Compartilhar* → escolher `bia.visual` → *Compartilhar* (o `davi.visual` fica sem acesso).
5. Entrar como **bia.visual**: o evento aparece; *Ver detalhes e mídias* → miniaturas, ampliar imagem, reproduzir vídeo.
6. Entrar como **davi.visual**: o evento não aparece.
7. Voltar como Ana → *Compartilhar* → selecionar Bia → *Revogar acesso*. Bia perde o acesso.
8. Fechar e abrir o programa: tudo continua salvo (as mídias ficam dentro do SQLite).

Esse mesmo roteiro é automatizado em `RoteiroProfessorE2ETest` e `InterfaceGraficaE2ETest`.

## 6. Funcionalidades
- **Login** com senha em hash PBKDF2-SHA256 + salt; bloqueio de 1 minuto após 5 tentativas erradas; *Minha conta* para trocar a própria senha.
- **Administrador**: CRUD de usuários, filtros, perfis, ativar/desativar, redefinir senha. Não vê eventos.
- **Autor**: CRUD dos próprios eventos, filtros (nome, local, período) e ordenação (data, nome, local), mídias, compartilhamento/revogação, exportação/importação.
- **Visualizador**: lista e filtra (nome, local, autor, período) somente os eventos recebidos; detalhes, imagens e vídeos.
- **Permissões verificadas nos Services** (`services/Autorizacao.java`), não só nas telas. A cada operação o
  usuário é relido no banco: uma conta desativada perde o acesso na hora, mesmo com a sessão aberta.
- Confirmação antes de excluir, desativar ou revogar.
- Interface com tema **FlatLaf**, paleta roxo/laranja, **ícones SVG em todos os botões**, campos com dica e ícone,
  tabelas zebradas e cabeçalhos em degradê. Capturas em [`Docs/imagens`](Docs/imagens/).

### Mídias: formatos e limites
| Tipo | Extensões | Limite | Validação | Exibição |
|---|---|---|---|---|
| Imagem | jpg, jpeg, png, gif, bmp | 10 MB | o conteúdo precisa ser lido pelo `ImageIO` | miniaturas + imagem ampliada |
| Vídeo | mp4, m4v | 50 MB | assinatura do arquivo (`ftyp`) | **player embutido** (JavaFX): reproduzir, pausar, parar e barra de progresso |
| Vídeo | mov, avi, mkv, webm | 50 MB | assinatura do arquivo (ftyp, RIFF/AVI, EBML) | reprodutor padrão do sistema (o JavaFX não decodifica esses formatos) |

O **conteúdo binário** das imagens e vídeos fica gravado no SQLite (coluna `BLOB`), então continua
disponível mesmo se o arquivo original for apagado. Para reproduzir, o vídeo é gravado numa pasta temporária
exclusiva, com nome gerado pelo sistema, e apagado ao fechar o player (ou, no pior caso, ao fechar o programa).

### Exportação e importação (aba Meus eventos)
- **Texto (JSON)**: `*.json`, mídias em Base64.
- **Binário**: `*.gev`, formato próprio com assinatura `GEVB` (ver `ArquivoExportacaoBinario`).
- A importação cria novos ids, religa mídias e compartilhamentos (pelo login do visualizador), ignora eventos repetidos e lista avisos para registros inválidos.
- Limites de segurança: arquivo de até 300 MB e quantidades/tamanhos conferidos antes de alocar memória.
- Exemplos prontos em `Docs/exemplos/exportacao-ana.json` e `Docs/exemplos/exportacao-ana.gev`.

## 7. Testes, cobertura e auditoria
| O que | Windows | Linux/macOS |
|---|---|---|
| Todos os testes + cobertura | `Scripts\testes.bat` | `Scripts/testes.sh` |
| Só um teste | `mvn test -Dtest=CaixaPretaTest` | idem |
| Auditoria de segurança | `Scripts\auditoria.bat` | `Scripts/auditoria.sh` |
| CVEs com OWASP (demorado, baixa a NVD) | `mvn -Pseguranca verify` | idem |
| Verificação completa do harness | - | `.agent/hooks/verificar.sh` |

- Relatórios gerados: `target/surefire-reports/` e `target/site/jacoco/index.html`.
- Resumo da execução entregue: [`Docs/relatorios/resumo-execucao.md`](Docs/relatorios/resumo-execucao.md).
- Relatórios completos da execução entregue (cópia de `target/`, que não vai no pacote por ser pasta temporária do build):
  testes em [`Docs/relatorios/testes/`](Docs/relatorios/testes/) (Surefire, TXT e XML) e cobertura em
  [`Docs/relatorios/cobertura/index.html`](Docs/relatorios/cobertura/index.html) (JaCoCo; abrir no navegador).
- Os testes E2E de interface abrem janelas por alguns segundos; não mexa no mouse enquanto rodam.
  Em Linux sem monitor o script usa `xvfb-run`.

Resultado da execução entregue: **131 testes, 0 falhas**; cobertura **75,8% das linhas e 57,7% dos ramos**
(detalhes e interpretação em [`Docs/TESTES_E_COBERTURA.md`](Docs/TESTES_E_COBERTURA.md)).

## 8. Instalador
- **Windows**: `Scripts\gerar-instalador.bat` → `target\instalador\GerenciadorEventos-1.0.0.exe`
  (atalho no menu Iniciar e na área de trabalho; precisa do WiX 3.14). Sem WiX, o script gera a versão
  portátil `GerenciadorEventos-portatil.zip` (pasta com `GerenciadorEventos.exe` e Java embutido).
- **Linux/macOS**: `Scripts/gerar-instalador.sh` (.deb ou .dmg; precisa de `fakeroot` no Linux).
- O instalador leva um Java embutido (jpackage) e grava o banco na pasta do usuário, sem depender de caminhos da máquina de desenvolvimento.

## 9. Estrutura do projeto
```
pom.xml                      build Maven (dependências, JaCoCo, jar executável, perfil de segurança)
README.md, CLAUDE.md, AGENTS.md
.agent/                      harness do agente de IA: skills, hooks e configurações
Docs/                        arquitetura, testes, auditoria, uso de IA, relatórios, capturas, exemplos
Scripts/                     executar, testes, auditoria, instalador, ferramentas
Src/main/java/br/edu/prj/eventos/
  entities/                  Usuario, Evento, Midia, Compartilhamento, Perfil, TipoMidia, FiltroEvento
  repositories/              SQL (JDBC, consultas fixas) e arquivos de exportação
  services/                  regras de negócio, validação e autorização
  controllers/               ponte entre telas e services (Resposta<T>)
  views/                     telas Swing, tema, ícones, player de vídeo
  infra/                     Database, Sessao, PasswordHasher, AppContext, DadosIniciais
  dto/                       estrutura dos arquivos de exportação
Src/main/resources/          tema, ícones SVG, script de dados iniciais, splash, mídias de exemplo
Src/test/java/...            unit, integration, blackbox, e2e, seguranca, ferramentas
```

## 10. Documentação
- [Arquitetura e escolhas técnicas](Docs/ARQUITETURA.md)
- [Testes e cobertura](Docs/TESTES_E_COBERTURA.md) e [casos de caixa-preta](Docs/testes/CASOS_CAIXA_PRETA.md)
- [Auditoria de segurança](Docs/AUDITORIA_SEGURANCA.md)
- [Uso de IA, harness e skills](Docs/USO_DE_IA.md)
- [Resumo do enunciado](Docs/ENUNCIADO_RESUMO.md)
- [Capturas de tela](Docs/imagens/)
