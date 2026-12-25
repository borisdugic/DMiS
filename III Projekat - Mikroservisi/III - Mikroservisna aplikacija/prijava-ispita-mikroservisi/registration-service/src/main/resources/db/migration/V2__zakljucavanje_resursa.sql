-- Tabela za kontrolu konkurentnog pristupa resursima
CREATE TABLE zakljucavanje_resursa
(
    tip_resursa VARCHAR(20) NOT NULL,
    resurs_id   BIGINT      NOT NULL,

    PRIMARY KEY (tip_resursa, resurs_id)
) ENGINE=InnoDB;