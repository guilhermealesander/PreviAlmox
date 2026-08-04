CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE perfis (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(50) NOT NULL UNIQUE,
    descricao VARCHAR(120)
);

CREATE TABLE setores (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL UNIQUE,
    descricao VARCHAR(300),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    data_cadastro TIMESTAMP NOT NULL,
    data_ultima_atualizacao TIMESTAMP NOT NULL
);

CREATE TABLE usuarios (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(80) NOT NULL UNIQUE,
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    senha_hash VARCHAR(100) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    alterar_senha_primeiro_acesso BOOLEAN NOT NULL DEFAULT FALSE,
    ultimo_acesso TIMESTAMP,
    tentativas_login_invalidas INTEGER NOT NULL DEFAULT 0,
    bloqueado_ate TIMESTAMP,
    setor_id BIGINT REFERENCES setores(id),
    data_cadastro TIMESTAMP NOT NULL,
    data_ultima_atualizacao TIMESTAMP NOT NULL
);

CREATE TABLE usuarios_perfis (
    usuario_id BIGINT NOT NULL REFERENCES usuarios(id),
    perfil_id BIGINT NOT NULL REFERENCES perfis(id),
    PRIMARY KEY (usuario_id, perfil_id)
);

CREATE TABLE categorias (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL UNIQUE,
    descricao VARCHAR(300),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    data_cadastro TIMESTAMP NOT NULL,
    data_ultima_atualizacao TIMESTAMP NOT NULL
);

CREATE TABLE produtos (
    id BIGSERIAL PRIMARY KEY,
    codigo_interno VARCHAR(50) NOT NULL UNIQUE,
    nome VARCHAR(160) NOT NULL,
    descricao VARCHAR(500),
    categoria_id BIGINT NOT NULL REFERENCES categorias(id),
    unidade_medida VARCHAR(30) NOT NULL,
    quantidade_atual INTEGER NOT NULL DEFAULT 0 CHECK (quantidade_atual >= 0),
    estoque_minimo INTEGER NOT NULL DEFAULT 0 CHECK (estoque_minimo >= 0),
    localizacao_almoxarifado VARCHAR(120),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    observacoes VARCHAR(1000),
    data_cadastro TIMESTAMP NOT NULL,
    data_ultima_atualizacao TIMESTAMP NOT NULL
);

CREATE TABLE fornecedores (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(160) NOT NULL,
    documento VARCHAR(20),
    email VARCHAR(160),
    telefone VARCHAR(30),
    ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE solicitacoes (
    id BIGSERIAL PRIMARY KEY,
    protocolo VARCHAR(30) NOT NULL UNIQUE,
    setor_id BIGINT NOT NULL REFERENCES setores(id),
    usuario_solicitante_id BIGINT NOT NULL REFERENCES usuarios(id),
    data_solicitacao TIMESTAMP NOT NULL,
    status VARCHAR(40) NOT NULL,
    observacoes VARCHAR(1000),
    data_atendimento TIMESTAMP,
    usuario_responsavel_atendimento_id BIGINT REFERENCES usuarios(id)
);

CREATE TABLE itens_solicitacao (
    id BIGSERIAL PRIMARY KEY,
    solicitacao_id BIGINT NOT NULL REFERENCES solicitacoes(id),
    produto_id BIGINT NOT NULL REFERENCES produtos(id),
    quantidade_solicitada INTEGER NOT NULL CHECK (quantidade_solicitada > 0),
    quantidade_entregue INTEGER NOT NULL DEFAULT 0 CHECK (quantidade_entregue >= 0),
    observacao VARCHAR(500),
    CONSTRAINT ck_item_entrega_limite CHECK (quantidade_entregue <= quantidade_solicitada)
);

CREATE TABLE movimentacoes_estoque (
    id BIGSERIAL PRIMARY KEY,
    produto_id BIGINT NOT NULL REFERENCES produtos(id),
    tipo VARCHAR(30) NOT NULL,
    quantidade INTEGER NOT NULL CHECK (quantidade > 0),
    quantidade_anterior INTEGER NOT NULL CHECK (quantidade_anterior >= 0),
    quantidade_posterior INTEGER NOT NULL CHECK (quantidade_posterior >= 0),
    data_hora TIMESTAMP NOT NULL,
    usuario_responsavel_id BIGINT NOT NULL REFERENCES usuarios(id),
    solicitacao_id BIGINT REFERENCES solicitacoes(id),
    fornecedor_id BIGINT REFERENCES fornecedores(id),
    numero_nota_fiscal VARCHAR(80),
    motivo VARCHAR(300),
    observacao VARCHAR(1000)
);

CREATE TABLE auditorias (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT REFERENCES usuarios(id),
    data_hora TIMESTAMP NOT NULL,
    tipo_acao VARCHAR(50) NOT NULL,
    entidade_afetada VARCHAR(120) NOT NULL,
    entidade_id VARCHAR(60),
    descricao VARCHAR(1200) NOT NULL,
    endereco_ip VARCHAR(60)
);

CREATE INDEX idx_produtos_nome ON produtos(nome);
CREATE INDEX idx_produtos_codigo ON produtos(codigo_interno);
CREATE INDEX idx_produtos_categoria ON produtos(categoria_id);
CREATE INDEX idx_solicitacoes_setor ON solicitacoes(setor_id);
CREATE INDEX idx_solicitacoes_status ON solicitacoes(status);
CREATE INDEX idx_solicitacoes_data ON solicitacoes(data_solicitacao);
CREATE INDEX idx_movimentacoes_produto ON movimentacoes_estoque(produto_id);
CREATE INDEX idx_movimentacoes_tipo ON movimentacoes_estoque(tipo);
CREATE INDEX idx_movimentacoes_data ON movimentacoes_estoque(data_hora);
CREATE INDEX idx_auditorias_tipo ON auditorias(tipo_acao);
CREATE INDEX idx_auditorias_data ON auditorias(data_hora);
