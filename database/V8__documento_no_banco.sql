-- =====================================================================
-- V8: guarda o ARQUIVO do documento (foto, certidão, PDF...) dentro do banco.
-- Execute DEPOIS do V7.
--
-- conteudo: os bytes do arquivo (PDF, JPEG ou PNG de até 5 MB).
-- Documentos antigos ficam com conteudo NULL e continuam sendo
-- procurados na pasta de documentos (coluna arquivo = caminho).
-- =====================================================================

ALTER TABLE documento ADD COLUMN conteudo BYTEA;
