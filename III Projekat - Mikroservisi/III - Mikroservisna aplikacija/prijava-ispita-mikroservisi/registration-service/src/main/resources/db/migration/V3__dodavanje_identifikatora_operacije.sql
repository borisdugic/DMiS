-- Dodavanje identifikatora operacije za potrebe saga obrasca
ALTER TABLE prijava_ispita
    ADD COLUMN operacija_id VARCHAR(36) UNIQUE;