-- =====================================================================
-- Dados de DEMONSTRAÇÃO do Gerenciador de Eventos (executado somente
-- quando a base está vazia). As senhas NÃO estão aqui: guardamos apenas
-- o hash PBKDF2-SHA256 (210.000 iterações) e o salt de cada conta.
-- As senhas das contas de teste estão documentadas no README.md.
-- =====================================================================

INSERT INTO usuarios (nome, login, senha_hash, salt, perfil, ativo) VALUES
 ('Administrador do Sistema', 'admin',        'wOCHa8w8JLhIcBZHEZwcvBSYA8G4mKahrI88PhpHWgM=', '+knPrAjz1q6syr9DOd4qKw==', 'ADMINISTRADOR', 1),
 ('Ana Souza',                'ana.autora',   'GRN+ymkO3ktJxMLkZkHaC5jjIwi4kJnaBHw6o/bpuLs=', 'OSG6kce2kHAzrbqPub5NWA==', 'AUTOR',         1),
 ('Carlos Lima',              'carlos.autor', 'tPSDne2yVm1J7UGXFfdeHfYNbOOahuGsmezToCRdjTg=', 'wt/9yCWI6n1nvcR0NswzDg==', 'AUTOR',         1),
 ('Beatriz Alves',            'bia.visual',   'cPaH99yWOfS1mhyjKFXoyrcTPSN4HisJ+aDsJ1Sl6IE=', 'dyAH1GvGGtO7MSr0Q4TvjQ==', 'VISUALIZADOR',  1),
 ('Davi Rocha',               'davi.visual',  'IsthREoyYnpZr3ISNLZniM51CnZI6vkkP7oQlNn/8is=', 'gYBTZ+gctLAThwPT/YLj1g==', 'VISUALIZADOR',  1),
 ('Eva Martins',              'eva.inativa',  'jnVnEIZwHoHubnyRN0NCyhU42l4eT8Y7m1xIHNEoGyw=', '6G9PNUrapu+OWJ4WCht9vg==', 'VISUALIZADOR',  0);

INSERT INTO eventos (nome, data, local, descricao, autor_id) VALUES
 ('Viagem a Porto de Galinhas', '2026-01-15', 'Ipojuca - PE',
  'Férias em família na praia, com passeio de jangada.', (SELECT id FROM usuarios WHERE login = 'ana.autora')),
 ('Formatura 2026', '2026-12-18', 'Centro de Convenções',
  'Colação de grau e festa da turma.', (SELECT id FROM usuarios WHERE login = 'ana.autora')),
 ('Reunião do projeto PRJ', '2026-11-20', 'Sala 204 - Bloco B',
  'Evento privado: não compartilhado com ninguém.', (SELECT id FROM usuarios WHERE login = 'ana.autora')),
 ('Trilha na Serra do Mar', '2026-08-09', 'Paranapiacaba - SP',
  'Caminhada de 12 km com o grupo de montanhismo.', (SELECT id FROM usuarios WHERE login = 'carlos.autor'));

-- Bia vê "Viagem" e "Formatura"; Davi vê "Formatura" e "Trilha"; "Reunião" é privado.
INSERT INTO compartilhamentos (evento_id, visualizador_id, data_compartilhamento) VALUES
 ((SELECT id FROM eventos WHERE nome = 'Viagem a Porto de Galinhas'), (SELECT id FROM usuarios WHERE login = 'bia.visual'),  '2026-12-01T10:00:00'),
 ((SELECT id FROM eventos WHERE nome = 'Formatura 2026'),             (SELECT id FROM usuarios WHERE login = 'bia.visual'),  '2026-12-01T10:05:00'),
 ((SELECT id FROM eventos WHERE nome = 'Formatura 2026'),             (SELECT id FROM usuarios WHERE login = 'davi.visual'), '2026-12-01T10:06:00'),
 ((SELECT id FROM eventos WHERE nome = 'Trilha na Serra do Mar'),     (SELECT id FROM usuarios WHERE login = 'davi.visual'), '2026-12-02T09:00:00');
