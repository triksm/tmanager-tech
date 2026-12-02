SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS tmanager_tech
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE tmanager_tech;

CREATE TABLE IF NOT EXISTS cliente (
  id_cliente INT AUTO_INCREMENT PRIMARY KEY,
  nome VARCHAR(100) NOT NULL,
  telefone VARCHAR(20) NOT NULL,
  email VARCHAR(100),
  INDEX idx_cliente_nome (nome)
);

CREATE TABLE IF NOT EXISTS tecnico (
  id_tecnico INT AUTO_INCREMENT PRIMARY KEY,
  nome VARCHAR(100) NOT NULL,
  especialidade VARCHAR(100) NOT NULL,
  telefone VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS equipamento (
  id_equipamento INT AUTO_INCREMENT PRIMARY KEY,
  id_cliente INT NOT NULL,
  tipo VARCHAR(50) NOT NULL,
  marca VARCHAR(50) NOT NULL,
  modelo VARCHAR(50) NOT NULL,
  numero_serie VARCHAR(100),
  CONSTRAINT fk_equipamento_cliente
    FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  INDEX idx_equipamento_cliente (id_cliente),
  INDEX idx_equipamento_serie (numero_serie)
);

CREATE TABLE IF NOT EXISTS ordem_servico (
  id_ordem INT AUTO_INCREMENT PRIMARY KEY,
  id_equipamento INT NOT NULL,
  id_tecnico INT NOT NULL,
  data_abertura DATE NOT NULL,
  problema_relatado VARCHAR(500) NOT NULL,
  status ENUM('ABERTA','EM_ANALISE','AGUARDANDO_APROVACAO','EM_MANUTENCAO','FINALIZADA','ENTREGUE') NOT NULL DEFAULT 'ABERTA',
  CONSTRAINT fk_ordem_equipamento
    FOREIGN KEY (id_equipamento) REFERENCES equipamento(id_equipamento)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_ordem_tecnico
    FOREIGN KEY (id_tecnico) REFERENCES tecnico(id_tecnico)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  INDEX idx_ordem_status (status),
  INDEX idx_ordem_data (data_abertura)
);

INSERT INTO cliente (nome, telefone, email)
SELECT 'João Silva', '(38) 99999-0001', 'joao@email.com'
WHERE NOT EXISTS (SELECT 1 FROM cliente WHERE email = 'joao@email.com');

INSERT INTO cliente (nome, telefone, email)
SELECT 'Maria Souza', '(38) 99999-0002', 'maria@email.com'
WHERE NOT EXISTS (SELECT 1 FROM cliente WHERE email = 'maria@email.com');

INSERT INTO tecnico (nome, especialidade, telefone)
SELECT 'Carlos Técnico', 'Hardware', '(38) 99999-1111'
WHERE NOT EXISTS (SELECT 1 FROM tecnico WHERE nome = 'Carlos Técnico');

INSERT INTO tecnico (nome, especialidade, telefone)
SELECT 'Ana Técnica', 'Software', '(38) 99999-2222'
WHERE NOT EXISTS (SELECT 1 FROM tecnico WHERE nome = 'Ana Técnica');

INSERT INTO equipamento (id_cliente, tipo, marca, modelo, numero_serie)
SELECT c.id_cliente, 'Notebook', 'Dell', 'Inspiron', 'SN001'
FROM cliente c
WHERE c.email = 'joao@email.com'
  AND NOT EXISTS (SELECT 1 FROM equipamento WHERE numero_serie = 'SN001');

INSERT INTO equipamento (id_cliente, tipo, marca, modelo, numero_serie)
SELECT c.id_cliente, 'Desktop', 'HP', 'EliteDesk', 'SN002'
FROM cliente c
WHERE c.email = 'maria@email.com'
  AND NOT EXISTS (SELECT 1 FROM equipamento WHERE numero_serie = 'SN002');

INSERT INTO ordem_servico (id_equipamento, id_tecnico, data_abertura, problema_relatado, status)
SELECT e.id_equipamento, t.id_tecnico, CURRENT_DATE, 'Equipamento não liga.', 'EM_ANALISE'
FROM equipamento e CROSS JOIN tecnico t
WHERE e.numero_serie = 'SN001' AND t.nome = 'Carlos Técnico'
  AND NOT EXISTS (SELECT 1 FROM ordem_servico WHERE id_equipamento = e.id_equipamento);

INSERT INTO ordem_servico (id_equipamento, id_tecnico, data_abertura, problema_relatado, status)
SELECT e.id_equipamento, t.id_tecnico, CURRENT_DATE, 'Computador apresenta lentidão.', 'EM_MANUTENCAO'
FROM equipamento e CROSS JOIN tecnico t
WHERE e.numero_serie = 'SN002' AND t.nome = 'Ana Técnica'
  AND NOT EXISTS (SELECT 1 FROM ordem_servico WHERE id_equipamento = e.id_equipamento);

