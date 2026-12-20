CREATE TABLE evento_outbox (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    topico       TEXT        NOT NULL,
    chave        TEXT        NOT NULL,
    payload      TEXT        NOT NULL,
    criado_em    TIMESTAMPTZ NOT NULL,
    publicado_em TIMESTAMPTZ
);

CREATE INDEX idx_evento_outbox_pendente ON evento_outbox (id) WHERE publicado_em IS NULL;
