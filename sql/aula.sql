-- Exercícios de SQL feitos em aula (novembro de 2023).
-- Este é o script original da aula, corrigido para rodar do começo ao fim
-- sem erros. Os comandos e a ordem dos exercícios foram mantidos.

-- 1. Criando o banco e a tabela
CREATE DATABASE IF NOT EXISTS alunos;
USE alunos;
SET NAMES utf8mb4;

DROP TABLE IF EXISTS professor;
DROP TABLE IF EXISTS aluno;

CREATE TABLE IF NOT EXISTS aluno (
  id_aluno INT PRIMARY KEY AUTO_INCREMENT,
  nome VARCHAR(100) NOT NULL,
  nota DECIMAL(3,1) NOT NULL,
  ra INT NOT NULL
);
DESCRIBE aluno;
SHOW TABLES;

-- 2. Alterando a estrutura da tabela (ALTER TABLE)
ALTER TABLE aluno ADD COLUMN naturalidade VARCHAR(100) NOT NULL;
ALTER TABLE aluno ADD COLUMN nacionalidade VARCHAR(100) NOT NULL DEFAULT 'Brasileiro' AFTER naturalidade;
ALTER TABLE aluno DROP COLUMN nacionalidade;
ALTER TABLE aluno MODIFY COLUMN ra BIGINT;
ALTER TABLE aluno CHANGE COLUMN ra ra_aluno BIGINT;
ALTER TABLE aluno RENAME TO alunos;
ALTER TABLE alunos RENAME TO aluno;
DESCRIBE aluno;

-- 3. Inserindo dados (INSERT)
INSERT INTO aluno (nome, ra_aluno, nota, naturalidade) VALUES ('Amanda', 4747474747, 21.1, 'Osasco');
INSERT INTO aluno (nome, ra_aluno, nota, naturalidade) VALUES ('Carlos', 4343434343, 76.5, 'Capão Redondo');
INSERT INTO aluno (nome, ra_aluno, nota, naturalidade) VALUES ('Beatriz', 431432421, 34.5, 'Vila Medeiros');
INSERT INTO aluno (nome, ra_aluno, nota, naturalidade) VALUES ('Karla', 12343445354, 56.8, 'Vila Guilherme');
INSERT INTO aluno (nome, ra_aluno, nota, naturalidade) VALUES ('Guilherme', 654324235, 98.7, 'Vila Sabrina');
INSERT INTO aluno (nome, ra_aluno, nota, naturalidade) VALUES ('Felipe', 34546464564, 69.6, 'São José dos Campos');
SELECT * FROM aluno;

-- 4. Alterando e apagando registros (UPDATE e DELETE)
UPDATE aluno SET nome = 'Matheus Belchior' WHERE id_aluno = 6;
DELETE FROM aluno WHERE id_aluno = 2;
SELECT * FROM aluno;

-- 5. Consultas com ordenação e filtro
SELECT * FROM aluno ORDER BY nome ASC;
SELECT * FROM aluno WHERE nota > 69.6;

-- 6. Segunda tabela com chave estrangeira
CREATE TABLE IF NOT EXISTS professor (
  id_professor INT AUTO_INCREMENT PRIMARY KEY,
  nome_professor VARCHAR(30) NOT NULL,
  UF_professor CHAR(2) NOT NULL,
  telefone_professor BIGINT NOT NULL,
  altura_professor DECIMAL(3,2),
  id_aluno INT,
  CONSTRAINT fk_AlunoProfessor FOREIGN KEY (id_aluno) REFERENCES aluno (id_aluno)
);
SHOW TABLES;

INSERT INTO professor (nome_professor, UF_professor, telefone_professor, altura_professor, id_aluno)
VALUES ('Danilo', 'MG', 119090909090, 1.78, 1);
INSERT INTO professor (nome_professor, UF_professor, telefone_professor, altura_professor, id_aluno)
VALUES ('Carlos Noriega', 'SP', 119717432783, 1.60, 3);
SELECT * FROM professor;

-- 7. Juntando as duas tabelas (INNER JOIN)
SELECT professor.nome_professor, aluno.nome
FROM professor
INNER JOIN aluno ON aluno.id_aluno = professor.id_aluno;
