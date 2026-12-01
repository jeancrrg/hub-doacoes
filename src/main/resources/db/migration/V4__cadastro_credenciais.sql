ALTER TABLE doador ADD COLUMN senha_hash VARCHAR(255);
UPDATE doador SET senha_hash = '!' WHERE senha_hash IS NULL;
ALTER TABLE doador ALTER COLUMN senha_hash SET NOT NULL;
UPDATE doador SET email = LOWER(email);
ALTER TABLE doador ADD CONSTRAINT uk_doador_email UNIQUE (email);

ALTER TABLE instituicao_receptora ADD COLUMN email VARCHAR(255);
UPDATE instituicao_receptora SET email = 'sem-email-' || codigo || '@invalido.local' WHERE email IS NULL;
ALTER TABLE instituicao_receptora ALTER COLUMN email SET NOT NULL;
ALTER TABLE instituicao_receptora ADD CONSTRAINT uk_instituicao_email UNIQUE (email);

ALTER TABLE instituicao_receptora ADD COLUMN senha_hash VARCHAR(255);
UPDATE instituicao_receptora SET senha_hash = '!' WHERE senha_hash IS NULL;
ALTER TABLE instituicao_receptora ALTER COLUMN senha_hash SET NOT NULL;

ALTER TABLE instituicao_receptora ADD COLUMN orientacoes_recebimento VARCHAR(500);
UPDATE instituicao_receptora SET orientacoes_recebimento = '' WHERE orientacoes_recebimento IS NULL;
ALTER TABLE instituicao_receptora ALTER COLUMN orientacoes_recebimento SET NOT NULL;

ALTER TABLE instituicao_receptora ADD COLUMN horarios_recebimento VARCHAR(255);
UPDATE instituicao_receptora SET horarios_recebimento = '' WHERE horarios_recebimento IS NULL;
ALTER TABLE instituicao_receptora ALTER COLUMN horarios_recebimento SET NOT NULL;

ALTER TABLE instituicao_receptora ADD COLUMN bairro VARCHAR(255);
UPDATE instituicao_receptora SET bairro = '' WHERE bairro IS NULL;
ALTER TABLE instituicao_receptora ALTER COLUMN bairro SET NOT NULL;

ALTER TABLE instituicao_receptora DROP COLUMN nome_responsavel;
ALTER TABLE instituicao_receptora DROP COLUMN contato_responsavel;
