ALTER TABLE doacao ADD COLUMN status VARCHAR(20);
UPDATE doacao SET status = 'CONFIRMADA' WHERE status IS NULL;
ALTER TABLE doacao ALTER COLUMN status SET NOT NULL;

ALTER TABLE doacao ADD COLUMN data_confirmacao DATE;
UPDATE doacao SET data_confirmacao = data_doacao WHERE data_confirmacao IS NULL;

ALTER TABLE doacao ADD CONSTRAINT fk_doacao_necessidade
    FOREIGN KEY (codigo_necessidade) REFERENCES necessidade (codigo);
