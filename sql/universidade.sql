-- Banco de dados usado pelo programa em Java (e recriado na versão web).
-- Pode ser executado mais de uma vez: ele apaga e recria a tabela com os dados de exemplo.

CREATE DATABASE IF NOT EXISTS universidade
  DEFAULT CHARACTER SET utf8mb4;

USE universidade;
SET NAMES utf8mb4;

DROP TABLE IF EXISTS aluno;

CREATE TABLE aluno (
  id_aluno     INT AUTO_INCREMENT PRIMARY KEY,
  nome         VARCHAR(100) NOT NULL,
  ra           BIGINT       NOT NULL UNIQUE,
  telefone     VARCHAR(20),
  naturalidade VARCHAR(100),
  nota         DECIMAL(3,1),
  CONSTRAINT ck_aluno_nota CHECK (nota BETWEEN 0 AND 10)
);

INSERT INTO aluno (nome, ra, telefone, naturalidade, nota) VALUES
  ('Amanda Souza',     823114507, '(11) 98123-4501', 'Osasco',              2.1),
  ('Carlos Lima',      823114522, '(11) 97456-1290', 'Capão Redondo',       7.6),
  ('Beatriz Ramos',    823114538, '(11) 99310-7782', 'Vila Medeiros',       3.5),
  ('Karla Mendes',     823114541, '(11) 96620-3415', 'Vila Guilherme',      5.7),
  ('Guilherme Rocha',  823114556, '(11) 98877-0943', 'Vila Sabrina',        9.9),
  ('Felipe Nogueira',  823114560, '(12) 99654-2208', 'São José dos Campos', 7.0),
  ('Matheus Belchior', 823114573, '(11) 95543-8861', 'Santana',             8.2);

SELECT * FROM aluno ORDER BY nome;
