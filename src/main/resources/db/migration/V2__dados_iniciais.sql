INSERT INTO perfis (nome, descricao) VALUES
('ROLE_ADMIN', 'Administrador do sistema'),
('ROLE_ALMOXARIFADO', 'Operador do almoxarifado'),
('ROLE_SETOR', 'Usuário solicitante vinculado a um setor');

INSERT INTO setores (nome, descricao, ativo, data_cadastro, data_ultima_atualizacao) VALUES
('Jurídico', 'Setor Jurídico', TRUE, NOW(), NOW()),
('Folha', 'Setor de Folha de Pagamento', TRUE, NOW(), NOW()),
('Financeiro', 'Setor Financeiro', TRUE, NOW(), NOW()),
('Gabinete da Diretora Presidente', 'Gabinete da Diretora Presidente', TRUE, NOW(), NOW());

INSERT INTO categorias (nome, descricao, ativo, data_cadastro, data_ultima_atualizacao) VALUES
('Material de escritório', 'Itens de expediente e escritório', TRUE, NOW(), NOW()),
('Material de limpeza', 'Itens utilizados para limpeza e conservação', TRUE, NOW(), NOW()),
('Informática', 'Itens e suprimentos de informática', TRUE, NOW(), NOW()),
('Copa e cozinha', 'Itens para copa e cozinha', TRUE, NOW(), NOW()),
('Arquivo', 'Itens para organização e arquivamento', TRUE, NOW(), NOW()),
('Outros', 'Itens não classificados nas demais categorias', TRUE, NOW(), NOW());
