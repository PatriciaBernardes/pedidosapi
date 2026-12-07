ALTER TABLE idempotencia ADD COLUMN hash_requisicao VARCHAR(64);

UPDATE idempotencia SET hash_requisicao = '' WHERE hash_requisicao IS NULL;

ALTER TABLE idempotencia ALTER COLUMN hash_requisicao SET NOT NULL;