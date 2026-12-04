# Casos de teste de caixa-preta

Derivados **apenas do enunciado** (itens 2.4, 3.1, 3.2 e 3.4), sem olhar o código. Automatizados em
`Src/test/java/br/edu/prj/eventos/blackbox/CaixaPretaTest.java` (entrada pelos controllers, como faria a tela).
Técnicas: **partição de equivalência (PE)**, **análise de valor limite (VL)** e **tabela de decisão (TD)**.

## CP-EV: cadastro de evento (arquivo `Src/test/resources/caixa-preta/eventos.csv`)
Limites adotados e documentados: nome/local até 150 caracteres, descrição até 2000, data entre 01/01/1900 e 31/12/2100.

| Id | Técnica | Entrada | Esperado |
|---|---|---|---|
| CP-EV-01 | PE válida | todos os campos | aceito |
| CP-EV-02 | PE válida | sem descrição (opcional) | aceito |
| CP-EV-03 / 04 | PE inválida | nome vazio / só espaços | recusado |
| CP-EV-05 | PE inválida | sem data | recusado |
| CP-EV-06 | PE inválida | 31/02/2026 (data inexistente) | recusado |
| CP-EV-07 / 08 | PE inválida | local vazio / só espaços | recusado |
| CP-EV-09 / 10 | VL | 01/01/1900 / 31/12/1899 | aceito / recusado |
| CP-EV-11 / 12 | VL | 31/12/2100 / 01/01/2101 | aceito / recusado |
| CP-EV-13 / 14 | VL | nome com 150 / 151 caracteres | aceito / recusado |
| CP-EV-15 / 16 | VL | descrição com 2000 / 2001 | aceito / recusado |
| CP-EV-17 / 18 | VL | 29/02/2028 (bissexto) / 29/02/2027 | aceito / recusado |
| CP-EV-19 | PE (segurança) | nome com `'); DROP TABLE eventos;--` | aceito como texto comum |

## CP-SN: política de senha (6 a 64 caracteres, com letra e número)
| Id | Entrada | Esperado |
|---|---|---|
| CP-SN-01 | `abc12` (5) | recusado (VL) |
| CP-SN-02 | `abc123` (6) | aceito (VL) |
| CP-SN-03 | `abcdef` | recusado (sem número) |
| CP-SN-04 | `123456` | recusado (sem letra) |
| CP-SN-05 / 06 | 64 / 65 caracteres | aceito / recusado (VL) |

## CP-LG: login (único, 3 a 30 caracteres: letras, números, `.`, `-`, `_`)
| Id | Entrada | Esperado |
|---|---|---|
| CP-LG-01 | `novo.usuario` | aceito |
| CP-LG-02 / 03 | 2 / 3 caracteres | recusado / aceito (VL) |
| CP-LG-04 / 05 | 30 / 31 caracteres | aceito / recusado (VL) |
| CP-LG-06 | `ana.autora` (já existe) | recusado (login duplicado) |
| CP-LG-07 | `ANA.AUTORA` | recusado (duplicado sem diferenciar maiúsculas) |
| CP-LG-08 | `com espaco` | recusado |
| CP-LG-09 | `' OR 1=1 --` | recusado |

## CP-AU: autenticação
| Id | Entrada | Esperado |
|---|---|---|
| CP-AU-01 | admin / senha correta | entra |
| CP-AU-02 | `ADMIN` / senha correta | entra (login sem diferenciar maiúsculas) |
| CP-AU-03 | senha com letra minúscula diferente | recusado |
| CP-AU-04 | login inexistente | recusado com a mesma mensagem |
| CP-AU-05 | conta desativada | recusado |
| CP-AU-06 / 07 | injeção `' OR '1'='1` no login/senha | recusado |

## CP-PM: matriz de permissões (tabela de decisão do item 2.4)
| Id | Usuário | Operação | Esperado |
|---|---|---|---|
| CP-PM-01..03 | admin / autor / visualizador | gerenciar usuários | sim / não / não |
| CP-PM-04..06 | admin / autor / visualizador | criar evento | não / sim / não |
| CP-PM-07 | autor dono | editar próprio evento | sim |
| CP-PM-08, 09 | outro autor | editar / excluir evento de terceiro | não |
| CP-PM-10 | admin | editar evento | não |
| CP-PM-11 | autor dono | compartilhar próprio evento | sim |
| CP-PM-12, 13 | outro autor / visualizador | compartilhar evento de terceiro | não |
| CP-PM-14, 15 | autor / admin | consultar eventos próprios | sim / não |
| CP-PM-16, 17 | visualizador / autor | consultar eventos recebidos | sim / não |
| CP-PM-18, 19 | admin / visualizador sem acesso | detalhar evento privado | não |
| CP-PM-20 | visualizador autorizado | detalhar evento compartilhado | sim |
| CP-PM-21 | visualizador sem acesso | abrir mídia privada pelo id | não |
| CP-PM-22 | visualizador | excluir evento | não |

Resultado da execução entregue: 63 casos, 63 aprovados.
