---
name: auditoria-seguranca
description: Executa a auditoria de segurança do Gerenciador de Eventos (senhas, login, permissões, acesso após revogação, SQL, arquivos de mídia e dependências), classifica os achados em confirmados, suspeitos e sem problemas e atualiza Docs/AUDITORIA_SEGURANCA.md. Use antes de entregas ou quando mexer em autenticação, autorização, SQL ou arquivos.
---

# Skill: auditoria de segurança

## Escopo (item 7.6 do enunciado)
Somente a própria aplicação e o ambiente de teste local. Nunca testar sistemas de terceiros.

## Pré-condições
- Projeto compilando. Python 3 e internet são opcionais (consulta de CVEs na base OSV).

## Procedimento
1. Rodar `Scripts/auditoria.sh` (ou `Scripts\auditoria.bat`). Ele executa:
   - `AuditoriaSegurancaTest` (SEG-01..07), `CaixaPretaTest` (matriz de permissões CP-PM e login CP-AU),
     `ServicosIntegrationTest`, `RoteiroProfessorE2ETest` e `RepositoriosIntegrationTest`;
   - lista de dependências (`target/dependencias.txt`) + consulta OSV (`Scripts/verificar-dependencias.py`);
   - com `--owasp`, o OWASP Dependency-Check (`mvn -Pseguranca verify`).
2. Revisao manual dirigida (o agente deve LER o código, não só confiar nos testes):
   | Area | Onde olhar | Pergunta |
   |---|---|---|
   | Senhas | `PasswordHasher`, `AuthService`, `UsuarioRepository` | Algum caminho grava/loga senha em texto? |
   | Login | `AuthService.autenticar` | Mensagem revela se o login existe? Ha limite de tentativas? |
   | Permissões | `Autorizacao` + todo método público de `services` | Algum método público não chama `exigir*`? |
   | Revogação | `CompartilhamentoService.revogar`, `Autorizacao.exigirLeituraDoEvento` | A checagem consulta o banco a cada acesso? |
   | SQL | `repositories` | Ha concatenação de entrada? `ORDER BY` vem de lista fixa? |
   | Arquivos | `MidiaService`, `ReprodutorVideo`, `ArquivoExportacaoBinario` | Extensão + conteúdo validados? Limite de tamanho? Nome sem caminho? |
   | Segredos | todo o repositório | Ha token, chave ou senha real? |
3. Classificar cada achado:
   - **Confirmada**: reproduzida por teste ou passo manual (anotar o comando).
   - **Suspeita**: risco plausível sem reprodução (anotar por que não foi confirmada).
   - **Sem problemas**: verificação feita e aprovada (anotar a evidência).
4. Para cada vulnerabilidade confirmada: escrever teste que falha, corrigir, ver o teste passar,
   registrar "corrigida" com o commit/arquivo. Se não der para corrigir, registrar "pendente" com mitigação.
5. Atualizar `Docs/AUDITORIA_SEGURANCA.md` e copiar `target/auditoria/*` para `Docs/relatorios/`.

## Critérios de sucesso
- Todos os testes de segurança passando.
- Relatório com as três categorias e o "como foi obtido" de cada conclusão.
- Dependências verificadas por OSV ou OWASP, ou registrado explicitamente que não foi possível e por que.

## Diagnóstico
| Sintoma | Ação |
|---|---|
| `SEG-04` falhou | Ha SQL concatenado: trocar por `?` + `ps.setX` |
| `SEG-05` falhou | Segredo no código: remover e usar variável de ambiente/arquivo fora do repositório |
| `CP-PM-xx` falhou | Permissão divergente da matriz 2.4: corrigir em `Autorizacao`/service |
| OSV "NÃO VERIFICADO" | Sem internet ou proxy bloqueando `api.osv.dev`: rodar em outra rede ou usar `--owasp` |
