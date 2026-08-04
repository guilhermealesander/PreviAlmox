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

INSERT INTO usuarios (
    username,
    nome,
    email,
    senha_hash,
    ativo,
    alterar_senha_primeiro_acesso,
    tentativas_login_invalidas,
    data_cadastro,
    data_ultima_atualizacao
) VALUES (
    'admin',
    'Administrador',
    'admin@previpaulista.gov.br',
    crypt('Admin@123', gen_salt('bf', 10)),
    TRUE,
    TRUE,
    0,
    NOW(),
    NOW()
);

INSERT INTO usuarios_perfis (usuario_id, perfil_id)
SELECT u.id, p.id
FROM usuarios u
JOIN perfis p ON p.nome = 'ROLE_ADMIN'
WHERE u.username = 'admin';
