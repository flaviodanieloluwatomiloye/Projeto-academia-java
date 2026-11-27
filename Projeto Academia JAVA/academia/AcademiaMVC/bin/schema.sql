-- Execute no MySQL Workbench antes de rodar o sistema
CREATE DATABASE IF NOT EXISTS dbAcademia CHARACTER SET utf8mb4;
USE dbAcademia;

CREATE TABLE IF NOT EXISTS tbPlano (
    idPlano INT AUTO_INCREMENT PRIMARY KEY,
    nome    VARCHAR(100) NOT NULL,
    valor   DECIMAL(10,2) NOT NULL,
    duracao INT NOT NULL,
    tipo    VARCHAR(30) NOT NULL
);

CREATE TABLE IF NOT EXISTS tbInstrutor (
    idInstrutor INT AUTO_INCREMENT PRIMARY KEY,
    nome     VARCHAR(100) NOT NULL,
    email    VARCHAR(100) NOT NULL UNIQUE,
    telefone VARCHAR(20)  NOT NULL,
    cpf      VARCHAR(14)  NOT NULL UNIQUE,
    idade    VARCHAR(3)   NOT NULL,
    endereco VARCHAR(200) NOT NULL,
    sexo     VARCHAR(20)  NOT NULL,
    senha    VARCHAR(100) NOT NULL,
    funcao   VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS tbAluno (
    idAluno  INT AUTO_INCREMENT PRIMARY KEY,
    nome     VARCHAR(100) NOT NULL,
    email    VARCHAR(100) NOT NULL UNIQUE,
    telefone VARCHAR(20)  NOT NULL,
    cpf      VARCHAR(14)  NOT NULL UNIQUE,
    idade    VARCHAR(3)   NOT NULL,
    endereco VARCHAR(200) NOT NULL,
    sexo     VARCHAR(20)  NOT NULL,
    senha    VARCHAR(100) NOT NULL,
    idPlano     INT NULL,
    idInstrutor INT NULL,
    FOREIGN KEY (idPlano)     REFERENCES tbPlano(idPlano),
    FOREIGN KEY (idInstrutor) REFERENCES tbInstrutor(idInstrutor)
);

CREATE TABLE IF NOT EXISTS tbAula (
    idAula     INT AUTO_INCREMENT PRIMARY KEY,
    nome       VARCHAR(100) NOT NULL,   -- nome do aluno
    dataAula   DATE         NOT NULL,
    horario    VARCHAR(5)   NOT NULL,
    modalidade VARCHAR(30)  NOT NULL,
    idInstrutor INT NULL,
    FOREIGN KEY (idInstrutor) REFERENCES tbInstrutor(idInstrutor)
);

-- Se a tabela tbAula ja existia com o formato antigo (diaSemana / vagas),
-- execute uma vez (e remova o CREATE acima se der conflito):
-- DROP TABLE tbAula;   -- apaga as aulas antigas; depois rode o CREATE TABLE acima
