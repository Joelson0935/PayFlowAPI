CREATE TABLE pagamento (
    id        UUID           PRIMARY KEY,
    conta_id  UUID           NOT NULL,
    valor     NUMERIC(19, 2) NOT NULL CHECK (valor > 0),
    criado_em TIMESTAMPTZ    NOT NULL
);
