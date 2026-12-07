CREATE TABLE produto (
    id         BIGSERIAL PRIMARY KEY,
    nome       VARCHAR(120)  NOT NULL,
    descricao  VARCHAR(500),
    preco      NUMERIC(12,2) NOT NULL CHECK (preco >= 0),
    estoque    INTEGER       NOT NULL DEFAULT 0 CHECK (estoque >= 0),
    ativo      BOOLEAN       NOT NULL DEFAULT TRUE,
    criado_em  TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE TABLE pedido (
    id             BIGSERIAL PRIMARY KEY,
    status         VARCHAR(30)   NOT NULL,
    total          NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (total >= 0),
    criado_em      TIMESTAMPTZ   NOT NULL DEFAULT now(),
    atualizado_em  TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT ck_pedido_status
        CHECK (status IN ('AGUARDANDO_PAGAMENTO', 'PAGO', 'CANCELADO'))
);

CREATE TABLE item_pedido (
    id              BIGSERIAL PRIMARY KEY,
    pedido_id       BIGINT        NOT NULL REFERENCES pedido(id) ON DELETE CASCADE,
    produto_id      BIGINT        NOT NULL REFERENCES produto(id),
    quantidade      INTEGER       NOT NULL CHECK (quantidade > 0),
    preco_unitario  NUMERIC(12,2) NOT NULL CHECK (preco_unitario >= 0)
);

CREATE TABLE pagamento (
    id         BIGSERIAL PRIMARY KEY,
    pedido_id  BIGINT        NOT NULL REFERENCES pedido(id) ON DELETE CASCADE,
    valor      NUMERIC(12,2) NOT NULL CHECK (valor >= 0),
    metodo     VARCHAR(30)   NOT NULL,
    status     VARCHAR(30)   NOT NULL,
    criado_em  TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT ck_pagamento_metodo
        CHECK (metodo IN ('PIX', 'CARTAO_CREDITO', 'BOLETO')),
    CONSTRAINT ck_pagamento_status
        CHECK (status IN ('PENDENTE', 'APROVADO', 'RECUSADO'))
);

CREATE TABLE idempotencia (
    chave      VARCHAR(80) PRIMARY KEY,
    pedido_id  BIGINT      NOT NULL REFERENCES pedido(id),
    criado_em  TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- impede dois pagamentos APROVADOS para o mesmo pedido, direto no banco
CREATE UNIQUE INDEX uq_pagamento_aprovado
    ON pagamento (pedido_id) WHERE status = 'APROVADO';

CREATE INDEX idx_item_pedido_pedido ON item_pedido (pedido_id);
CREATE INDEX idx_pagamento_pedido    ON pagamento (pedido_id);
CREATE INDEX idx_pedido_status       ON pedido (status);