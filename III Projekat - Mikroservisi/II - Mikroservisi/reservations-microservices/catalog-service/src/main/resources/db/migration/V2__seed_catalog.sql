INSERT INTO categories (name, description) VALUES
    ('Sale',   'Sale za sastanke i obuke'),
    ('Vozila', 'Službena vozila'),
    ('Oprema', 'Prenosiva oprema');

INSERT INTO resources (name, inventory_code, description, location, capacity, active, category_id, version, created_at) VALUES
    ('Sala A',              'SALA-A',  'Velika sala sa projektorom', 'Prizemlje',    20,   TRUE, 1, 0, CURRENT_TIMESTAMP),
    ('Sala B',              'SALA-B',  'Mala sala za sastanke',      'Prvi sprat',   6,    TRUE, 1, 0, CURRENT_TIMESTAMP),
    ('Škoda Octavia',       'VOZ-001', 'Putničko vozilo',            'Garaža',       5,    TRUE, 2, 0, CURRENT_TIMESTAMP),
    ('Kombi Ford Transit',  'VOZ-002', 'Kombi za prevoz opreme',     'Garaža',       9,    TRUE, 2, 0, CURRENT_TIMESTAMP),
    ('Projektor Epson',     'OPR-001', 'Prenosivi projektor',        'Magacin',      NULL, TRUE, 3, 0, CURRENT_TIMESTAMP);
