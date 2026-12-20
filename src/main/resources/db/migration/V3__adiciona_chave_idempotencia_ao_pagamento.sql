ALTER TABLE pagamento
    ADD COLUMN chave_idempotencia UUID NOT NULL DEFAULT gen_random_uuid() UNIQUE;

ALTER TABLE pagamento ALTER COLUMN chave_idempotencia DROP DEFAULT;
