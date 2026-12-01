INSERT INTO doador (nome, tipo, telefone, email, senha_hash)
VALUES
    ('Mariana Souza', 'PESSOA_FISICA', '(34) 99999-0001', 'mariana.souza@hubdoacoes.com',
     '$2b$10$xREKFYk9Dq7UVrIoCu0fA.xLIPYeowGuCRazL53QXISPnYQOuSfTa'),
    ('Supermercado Bom Preço', 'EMPRESA', '(34) 3222-0002', 'bom.preco@hubdoacoes.com',
     '$2b$10$xREKFYk9Dq7UVrIoCu0fA.xLIPYeowGuCRazL53QXISPnYQOuSfTa'),
    ('Grupo Solidário Uberlândia', 'ORGANIZACAO', '(34) 3222-0003', 'grupo.solidario@hubdoacoes.com',
     '$2b$10$xREKFYk9Dq7UVrIoCu0fA.xLIPYeowGuCRazL53QXISPnYQOuSfTa');

INSERT INTO doacao
    (quantidade_doada, data_doacao, data_confirmacao, status, codigo_doador, codigo_necessidade)
VALUES
    (20, DATEADD('DAY', -12, CURRENT_DATE), DATEADD('DAY', -11, CURRENT_DATE), 'CONFIRMADA',
     (SELECT codigo FROM doador WHERE email = 'mariana.souza@hubdoacoes.com'),
     (SELECT n.codigo FROM necessidade n JOIN instituicao_receptora i ON i.codigo = n.codigo_instituicao
      WHERE n.item = 'Arroz' AND i.email = 'instituto.caminhos@hubdoacoes.com')),
    (15, DATEADD('DAY', -9, CURRENT_DATE), DATEADD('DAY', -8, CURRENT_DATE), 'CONFIRMADA',
     (SELECT codigo FROM doador WHERE email = 'bom.preco@hubdoacoes.com'),
     (SELECT n.codigo FROM necessidade n JOIN instituicao_receptora i ON i.codigo = n.codigo_instituicao
      WHERE n.item = 'Arroz' AND i.email = 'instituto.caminhos@hubdoacoes.com')),
    (10, DATEADD('DAY', -5, CURRENT_DATE), DATEADD('DAY', -4, CURRENT_DATE), 'CONFIRMADA',
     (SELECT codigo FROM doador WHERE email = 'grupo.solidario@hubdoacoes.com'),
     (SELECT n.codigo FROM necessidade n JOIN instituicao_receptora i ON i.codigo = n.codigo_instituicao
      WHERE n.item = 'Arroz' AND i.email = 'instituto.caminhos@hubdoacoes.com')),
    (12, DATEADD('DAY', -10, CURRENT_DATE), DATEADD('DAY', -9, CURRENT_DATE), 'CONFIRMADA',
     (SELECT codigo FROM doador WHERE email = 'grupo.solidario@hubdoacoes.com'),
     (SELECT n.codigo FROM necessidade n JOIN instituicao_receptora i ON i.codigo = n.codigo_instituicao
      WHERE n.item = 'Cobertores' AND i.email = 'abraco.local@hubdoacoes.com')),
    (20, DATEADD('DAY', -6, CURRENT_DATE), DATEADD('DAY', -5, CURRENT_DATE), 'CONFIRMADA',
     (SELECT codigo FROM doador WHERE email = 'mariana.souza@hubdoacoes.com'),
     (SELECT n.codigo FROM necessidade n JOIN instituicao_receptora i ON i.codigo = n.codigo_instituicao
      WHERE n.item = 'Cobertores' AND i.email = 'abraco.local@hubdoacoes.com')),
    (40, DATEADD('DAY', -14, CURRENT_DATE), DATEADD('DAY', -13, CURRENT_DATE), 'CONFIRMADA',
     (SELECT codigo FROM doador WHERE email = 'bom.preco@hubdoacoes.com'),
     (SELECT n.codigo FROM necessidade n JOIN instituicao_receptora i ON i.codigo = n.codigo_instituicao
      WHERE n.item = 'Sabonetes' AND i.email = 'novos.lacos@hubdoacoes.com')),
    (30, DATEADD('DAY', -3, CURRENT_DATE), DATEADD('DAY', -2, CURRENT_DATE), 'CONFIRMADA',
     (SELECT codigo FROM doador WHERE email = 'mariana.souza@hubdoacoes.com'),
     (SELECT n.codigo FROM necessidade n JOIN instituicao_receptora i ON i.codigo = n.codigo_instituicao
      WHERE n.item = 'Sabonetes' AND i.email = 'novos.lacos@hubdoacoes.com')),
    (10, DATEADD('DAY', -1, CURRENT_DATE), NULL, 'PENDENTE',
     (SELECT codigo FROM doador WHERE email = 'mariana.souza@hubdoacoes.com'),
     (SELECT n.codigo FROM necessidade n JOIN instituicao_receptora i ON i.codigo = n.codigo_instituicao
      WHERE n.item = 'Feijão' AND i.email = 'instituto.caminhos@hubdoacoes.com')),
    (20, CURRENT_DATE, NULL, 'PENDENTE',
     (SELECT codigo FROM doador WHERE email = 'grupo.solidario@hubdoacoes.com'),
     (SELECT n.codigo FROM necessidade n JOIN instituicao_receptora i ON i.codigo = n.codigo_instituicao
      WHERE n.item = 'Pasta de dente' AND i.email = 'novos.lacos@hubdoacoes.com'));
