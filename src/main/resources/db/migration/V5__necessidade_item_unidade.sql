ALTER TABLE necessidade ADD COLUMN item VARCHAR(255);
UPDATE necessidade SET item = descricao WHERE item IS NULL;
ALTER TABLE necessidade ALTER COLUMN item SET NOT NULL;

ALTER TABLE necessidade ADD COLUMN unidade VARCHAR(20);
UPDATE necessidade SET unidade = 'UNIDADES' WHERE unidade IS NULL;
ALTER TABLE necessidade ALTER COLUMN unidade SET NOT NULL;

UPDATE necessidade SET categoria = 'OUTROS'
WHERE categoria NOT IN ('ALIMENTOS', 'ROUPAS', 'HIGIENE', 'OUTROS');

CREATE INDEX idx_necessidade_categoria ON necessidade (categoria);
