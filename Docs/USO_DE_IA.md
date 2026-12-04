# Uso de agentes de IA, harness e skills

## 1. Ferramentas e modelos
| Item | Valor |
|---|---|
| Agente de programação | **Claude Code** (Anthropic), em sessão de projeto no claude.ai |
| Modelo | **Claude Opus 5.5** (`claude-opus-5-5`) |
| Ambiente do agente | Linux com JDK 21, Maven 3.9, Xvfb (tela virtual para testes de GUI), ffmpeg e Python 3 |
| Período | 04/12/2026 |
| Integrantes responsáveis pela revisão | Bruna Pontes Leal, Christian William Cunha Leite |

## 2. Harness (como o trabalho do agente foi estruturado e validado)
| Arquivo | Função |
|---|---|
| `CLAUDE.md` | Instruções permanentes: regras de camadas, comandos, definição de pronto, o que não fazer |
| `AGENTS.md` | Aponta outros agentes (Copilot, Codex, Cline) para as mesmas regras |
| `.agent/settings.json` | Permissões (comandos liberados e proibidos, arquivos sensíveis bloqueados) e **hooks**. Uso: `claude --settings .agent/settings.json` |
| `.agent/hooks/checar-camadas.sh` | Hook `PostToolUse`: roda após cada edição do agente e devolve erro se houver import proibido entre camadas, SQL concatenado, SQL fora de constante ou `Statement` sem parâmetros |
| `.agent/hooks/lembrete-verificacao.sh` | Hook `Stop`: lembra a definição de pronto ao encerrar |
| `.agent/hooks/verificar.sh` | Verificação completa: camadas → compilação → todos os testes → cobertura → `HARNESS OK` |
| `Src/test/.../ArquiteturaTest.java` | A mesma regra de camadas como teste JUnit (roda no `mvn verify`) |

Demonstração:
```bash
.agent/hooks/checar-camadas.sh; echo $?     # 0 = sem violações
.agent/hooks/verificar.sh                   # termina com "HARNESS OK"
```
Resultado registrado em 04/12/2026: 131 testes, 0 falhas; cobertura de 75,8% das linhas e 57,7% dos ramos; `HARNESS OK`.

## 3. Skills
| Skill | Arquivo | Usada para |
|---|---|---|
| testes-automatizados | `.agent/skills/testes-automatizados/SKILL.md` | Rodar a suíte, coletar resultados, árvore de diagnóstico de falhas e orientação de correção |
| cobertura-codigo | `.agent/skills/cobertura-codigo/SKILL.md` | Gerar e interpretar o JaCoCo (o resumo por pacote em `Docs/relatorios/` saiu do script desta skill) |
| auditoria-seguranca | `.agent/skills/auditoria-seguranca/SKILL.md` | Roteiro da auditoria, classificação confirmada/suspeita/ok e atualização do relatório |
| nova-funcionalidade | `.agent/skills/nova-funcionalidade/SKILL.md` | Passo a passo para criar funcionalidades respeitando as camadas |

Cada skill define: tarefa, pré-condições, comandos, critérios de sucesso, coleta de resultados, diagnóstico de falhas e orientação de correção.

## 4. Exemplos de prompts usados
1. Pedido inicial dos integrantes (literal):
   > "preciso desenvolver hoje. o pdf contém todas as informações (foi dado pelo professor). quero que você analise ele todo, explique o que fazer, como fazer e siga os pontos que o professor irá considerar"
2. Informações complementares dadas ao agente: nomes dos integrantes e sistema operacional (Windows), usados na tela Sobre e no script do instalador `.bat`.
3. Pedido de revisão (resumo do texto dos integrantes): código limpo e sem "gambiarras", prioridade
   máxima para segurança (o código seria verificado por um analisador estático de segurança), interface
   bonita com ícones nos botões, entrega com os arquivos da raiz e as pastas `.agent`, `Docs`, `Scripts` e `Src`,
   em repositório público no GitHub, sem inventar nada além do enunciado.
4. Prompts de tarefa no estilo das skills (exemplos para repetir o processo):
   - "Use a skill testes-automatizados: rode a suíte completa e, se houver falha, aplique a árvore de diagnóstico e corrija o código de produção, não o teste."
   - "Use a skill auditoria-seguranca e atualize Docs/AUDITORIA_SEGURANCA.md separando confirmadas, suspeitas e sem problemas."
   - "Use a skill nova-funcionalidade para adicionar um filtro por período em Eventos compartilhados."

## 5. O que foi delegado ao agente
| Etapa | O que o agente fez |
|---|---|
| Análise de requisitos | Leu o PDF inteiro, resumiu requisitos, pontuação e núcleo mínimo (`Docs/ENUNCIADO_RESUMO.md`) |
| Planejamento e modelagem | Definiu camadas, tabelas e relacionamentos (`Docs/ARQUITETURA.md`) |
| Implementação | Entidades, repositories, services, controllers, 11 telas Swing, splash, player de vídeo, exportação/importação |
| Interface | Tema FlatLaf, paleta roxo/laranja, ícones SVG Tabler em todos os botões, acentuação de todas as telas |
| Testes | 131 testes (unitários, integração, caixa-preta, E2E de GUI, segurança) e tabela de casos |
| Depuração | Corrigiu as falhas listadas na seção 6 |
| Segurança | Auditoria, correção de V-01 a V-04, revisão de versões e CVEs das dependências |
| Distribuição | Scripts do jpackage; versão portátil testada no Linux |
| Documentação | README, arquitetura, testes, auditoria, este registro, capturas de tela geradas automaticamente |

## 6. Decisões e correções importantes (registro real do desenvolvimento)
| # | Situação | Decisão / correção |
|---|---|---|
| 1 | Toolkit de interface | Swing (pedido no enunciado como opção) com tema FlatLaf para ficar moderno |
| 2 | Onde guardar mídias | BLOB no SQLite, para pontuar "conteúdo no banco" e sobreviver à remoção do original |
| 3 | Vídeo no Swing | O Swing não reproduz vídeo. 1ª versão: abria no player do sistema. Versão final: **player embutido** com JavaFX Media (`VideoDialog`) para mp4/m4v; os demais formatos continuam no player do sistema, porque o JavaFX não os decodifica |
| 4 | Dois testes de caixa-preta com erro de parâmetro | O `@CsvSource` usa `'` como aspas por padrão e os casos de injeção tinham `'`; configurado `quoteCharacter = '"'` |
| 5 | Teste de segredos **travou** a suíte (mais de 10 minutos) | `jstack` mostrou backtracking catastrófico numa expressão regular; regex simplificada |
| 6 | Teste de segredos acusou falso positivo (`ATUALIZAR_SENHA = "UPDATE ..."`) | Padrão passou a exigir o nome exato (`senha = "..."`), sem prefixo |
| 7 | `ArquiteturaTest` encontrou views importando `MidiaService` | Constantes expostas pelo `MidiaController` |
| 8 | Consulta OSV bloqueada pela rede | Script passou a informar "NAO VERIFICADO" em vez de "0"; verificação manual documentada com fontes |
| 9 | Auditoria apontou ausência de limite de tentativas | Bloqueio de 1 minuto após 5 falhas + teste SEG-02 |
| 10 | Revisão "sem gambiarras" | Removidos: `Thread.sleep` na abertura do programa, classe global `Dialogos` trocável por testes (virou a interface `Mensagens` injetada), `catch (NullPointerException)`, `catch (Exception)` genéricos, mensagens de erro com nome de classe, SQL montado com `StringBuilder` |
| 11 | Revisão de segurança | Todo SQL em constantes; autorização relendo o usuário no banco; hash/salt fora das telas; senhas de demonstração trocadas por hashes em script SQL; limite de 300 MB na importação (V-02 a V-04 e SEG-04/05/08/09) |
| 12 | Telas recebiam o `AppContext` inteiro (com services e repositories) | Passaram a receber só o `ContextoTela` (controllers + mensagens); `ArquiteturaTest` agora proíbe views de importar `infra` |
| 13 | Teste do player apagando o temporário falhou | O evento "janela fechada" do Swing chega depois do `dispose()`; o teste passou a esperar a fila do Swing antes de conferir, sem `sleep` |
| 14 | Script de acentuação alterou nomes de colunas e arquivos (`conteúdo`, `vídeo-praia.mp4`) | Nomes técnicos restaurados manualmente; nos testes a acentuação foi aplicada só em comentários e títulos |
| 15 | Organização exigida (`.agent`, `Docs`, `Scripts`, `Src`) | `pom.xml` configurado com `sourceDirectory`/`testSourceDirectory` em `Src/`; scripts, hooks e documentos atualizados |
| 16 | Relatórios de execução real ficavam só em `target/` (pasta temporária, fora da entrega) | Cópia dos relatórios Surefire e JaCoCo em `Docs/relatorios/`, sem as propriedades da máquina |
| 17 | "Login inválido" no Windows com as contas de teste | O agente extraiu o programa do instalador e confirmou o login num banco novo; a causa era um `eventos.db` antigo reaproveitado. Sem mudança de código: README ganhou a seção "Problemas comuns" |

## 7. Revisão humana (preencher pelos integrantes antes da entrega)
O enunciado deixa a responsabilidade pelo código com o grupo. Checklist sugerido:
- [x] Executamos `Scripts\testes.bat` no nosso computador (Windows, 04/12/2026): 131 testes, 0 falhas (`BUILD SUCCESS`, 1 min 48 s).
- [ ] Executamos o roteiro do README com as contas de teste.
- [x] Geramos o instalador com `Scripts\gerar-instalador.bat` e instalamos no Windows (publicado na Release v1.0.0).
- [ ] Lemos `Autorizacao`, `PasswordHasher`, `EventoRepository`, `MidiaService` e `VideoDialog` e sabemos explicar cada um.
- Alterações que fizemos depois do agente: nenhuma.
