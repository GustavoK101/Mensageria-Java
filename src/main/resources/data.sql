-- Dados iniciais para demonstração
INSERT INTO cursos (nome, carga_horaria, categoria, ativo) VALUES
  ('Java com Spring Boot', 60, 'Programação', TRUE),
  ('Banco de Dados Relacional', 40, 'Banco de Dados', TRUE),
  ('Desenvolvimento Web Front-end', 80, 'Programação', TRUE),
  ('Redes de Computadores', 45, 'Infraestrutura', FALSE),
  ('Engenharia de Requisitos', 30, 'Engenharia de Software', TRUE);

INSERT INTO alunos (nome, email, idade, telefone) VALUES
  ('Ana Souza', 'ana.souza@email.com', 19, '(41) 99999-1111'),
  ('Bruno Lima', 'bruno.lima@email.com', 22, NULL),
  ('Carla Mendes', 'carla.mendes@email.com', 17, '(42) 98888-2222'),
  ('Diego Rocha', 'diego.rocha@email.com', 30, '(41) 97777-3333');

INSERT INTO matriculas (data_matricula, status, aluno_id, curso_id) VALUES
  ('2026-03-01', 'ATIVA', 1, 1),
  ('2026-03-02', 'ATIVA', 1, 2),
  ('2026-03-05', 'CONCLUIDA', 2, 1),
  ('2026-04-10', 'TRANCADA', 3, 3);
