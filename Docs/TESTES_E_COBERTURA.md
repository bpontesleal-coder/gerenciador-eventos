# Testes automatizados e cobertura

## Como executar
| Comando | O que faz |
|---|---|
| `Scripts\testes.bat` / `Scripts/testes.sh` | `mvn clean verify`: todos os testes + relatório JaCoCo |
| `mvn test -Dtest=NomeDaClasse` | uma classe de teste |
| `.agent/hooks/verificar.sh` | camadas + compilação + testes + cobertura (usado pelo agente) |

Todos os testes usam um banco SQLite **temporário** por teste (`@TempDir` + `TestSupport`), isolado do banco
de produção em `~/.gerenciador-eventos/`.

## Níveis e técnicas
| Nível / técnica | Classe(s) | Qtd | O que verifica |
|---|---|---|---|
| Unitário (JUnit 5 + Mockito) | `UsuarioServiceTest`, `EventoServiceTest`, `MidiaServiceTest` | 21 | Regras e autorização dos services com os repositórios **mockados** (ex.: autor forjado é ignorado, login duplicado, último admin, arquivo falso com extensão de imagem) |
| Unitário | `PasswordHasherTest`, `ValidacoesTest` | 8 | Hash com salt; limites de texto, login, senha e data |
| Unitário (arquitetura) | `ArquiteturaTest` | 5 | Nenhuma camada importa o que não deve (ex.: telas não importam services, repositories nem infra) |
| Integração (SQLite real) | `RepositoriosIntegrationTest` | 6 | CRUD, UNIQUE, cascade, BLOB gravado como `blob`, filtros e ordenação, aspas/SQL malicioso tratado como texto |
| Integração | `ServicosIntegrationTest` | 7 | Services + repositories: login com hash, compartilhar/revogar, mídia acessível após apagar o original e reabrir o banco |
| Integração | `ExportacaoIntegrationTest` | 5 | Exporta (JSON e binário) de uma base e importa em OUTRA; arquivos corrompidos; avisos |
| Caixa-preta | `CaixaPretaTest` | 63 | Casos derivados só do enunciado: partições, valores limite e tabela de decisão das permissões. Ver [CASOS_CAIXA_PRETA.md](testes/CASOS_CAIXA_PRETA.md) |
| E2E (camadas) | `RoteiroProfessorE2ETest` | 1 | Os 9 passos do roteiro 11.2, incluindo "fechar e reabrir" |
| E2E (interface gráfica) | `InterfaceGraficaE2ETest` | 6 | Preenche campos e clica nos botões reais: login inválido, abas por perfil, criar evento, adicionar mídias, compartilhar, visualizador vê e outro não vê, revogar, cadastro de usuário pelo admin, troca da própria senha, player de vídeo (abre e apaga o temporário ao fechar) |
| Segurança | `AuditoriaSegurancaTest` | 9 | Itens SEG-01..09 da auditoria |
| **Total** | | **131** | **0 falhas** na execução entregue |

Resultados reais: [`Docs/relatorios/resumo-execucao.md`](relatorios/resumo-execucao.md)
(gerado por `Scripts/resumo-relatorios.py` a partir de `target/surefire-reports` e do CSV do JaCoCo).
Relatórios completos da mesma execução: [`relatorios/testes/`](relatorios/testes/) (Surefire) e
[`relatorios/cobertura/index.html`](relatorios/cobertura/index.html) (JaCoCo em HTML, CSV e XML).

### Como o E2E de interface funciona
- Os componentes recebem nomes (`Tema.comNome(campo, "campoLogin")`) e o teste os localiza percorrendo a janela.
- As telas recebem um `ContextoTela` com a interface `Mensagens`. No programa ela abre caixas de diálogo
  (`MensagensSwing`); no teste é uma classe que **guarda** as mensagens e confirma automaticamente, para não
  travar em janelas modais. Nenhum código de teste fica dentro das telas.
- Precisa de tela: no Windows roda normalmente; em Linux sem monitor, `xvfb-run`. Em ambiente totalmente
  headless os testes de GUI são marcados como "ignorados" (não falham), e o `RoteiroProfessorE2ETest` continua cobrindo o fluxo.

## Cobertura (JaCoCo)
Relatório navegável: `target/site/jacoco/index.html` (gerado por `mvn verify`).

| Pacote | Linhas | Ramos |
|---|---|---|
| services | 91,3% | 72,7% |
| repositories | 84,8% | 81,1% |
| infra | 83,5% | 66,7% |
| controllers | 76,6% | 56,2% |
| entities | 94,8% | 50,0% |
| dto | 95,2% | 50,0% |
| views | 66,1% | 32,9% |
| App (main) | 6,7% | - |
| **Total** | **75,8%** | **57,7%** |

### Interpretação
1. **As regras de negócio estão bem cobertas**: services (91%) e repositories (85%) concentram as regras e o SQL,
   que era o objetivo principal. Os ramos de services (73%) cobrem os caminhos de sucesso, validação e acesso negado.
2. **Partes não testadas e por quê**:
   - `App.main` e `SplashScreenView`: inicialização da aplicação; testada manualmente e pelo instalador.
   - `DetalhesEventoDialog`, `SobreDialog`, `ImagemDialog`: diálogos modais abertos com `setVisible(true)`,
     que bloqueiam o teste. A lógica que eles chamam (controllers/services) está coberta.
   - `MensagensSwing`: abre caixas `JOptionPane` reais; nos testes ela é substituída de propósito.
   - `ReprodutorVideo`: escolhe entre o player interno e o do sistema operacional; o player interno
     (`VideoDialog`) é testado diretamente, o externo não é automatizável de forma confiável.
   - Ramos de `views` (33%): renderizadores de lista e tratamento de cliques duplos.
   - Ramos de `controllers` (56%): tratamento de `DataAccessException` e erros inesperados.
3. **Próximos testes recomendados** (por prioridade): (a) simular falha de banco para cobrir o tratamento de
   erro do `BaseController`; (b) abrir `DetalhesEventoDialog` sem modalidade para testar a galeria do visualizador;
   (c) cliques duplos nas listas de mídias.
