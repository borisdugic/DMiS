-- Početni podaci. Svi korisnici imaju lozinku: lozinka
INSERT INTO users (username, password, full_name, email, role, enabled, created_at, created_by) VALUES
    ('ana',    '{bcrypt}$2a$10$a4ph9LF0i3b6D1teGKniaOc3SFr5ie/AET6UhmKChni5Knu63ESR.', 'Ana Petrović',   'ana.petrovic@firma.rs',   'USER',     TRUE, CURRENT_TIMESTAMP, 'flyway'),
    ('marko',  '{bcrypt}$2a$10$a4ph9LF0i3b6D1teGKniaOc3SFr5ie/AET6UhmKChni5Knu63ESR.', 'Marko Ilić',     'marko.ilic@firma.rs',     'USER',     TRUE, CURRENT_TIMESTAMP, 'flyway'),
    ('jelena', '{bcrypt}$2a$10$a4ph9LF0i3b6D1teGKniaOc3SFr5ie/AET6UhmKChni5Knu63ESR.', 'Jelena Simić',   'jelena.simic@firma.rs',   'APPROVER', TRUE, CURRENT_TIMESTAMP, 'flyway'),
    ('admin',  '{bcrypt}$2a$10$a4ph9LF0i3b6D1teGKniaOc3SFr5ie/AET6UhmKChni5Knu63ESR.', 'Administrator',  'admin@firma.rs',          'ADMIN',    TRUE, CURRENT_TIMESTAMP, 'flyway');

INSERT INTO categories (name, description, created_at, created_by) VALUES
    ('Sale za sastanke', 'Sale i učionice', CURRENT_TIMESTAMP, 'flyway'),
    ('Vozila', 'Službena vozila', CURRENT_TIMESTAMP, 'flyway'),
    ('Oprema', 'Projektori, laptopovi, kamere', CURRENT_TIMESTAMP, 'flyway');

INSERT INTO resources (name, inventory_code, description, location, capacity, active, category_id, created_at, created_by) VALUES
    ('Sala A',              'SALA-A',  'Velika sala sa projektorom', 'Prizemlje',  20, TRUE, 1, CURRENT_TIMESTAMP, 'flyway'),
    ('Sala B',              'SALA-B',  'Mala sala',                  '1. sprat',    6, TRUE, 1, CURRENT_TIMESTAMP, 'flyway'),
    ('Škoda Octavia',       'VOZ-001', 'BG-123-AB',                  'Garaža',      5, TRUE, 2, CURRENT_TIMESTAMP, 'flyway'),
    ('Kombi Ford Transit',  'VOZ-002', 'BG-456-CD',                  'Garaža',      9, TRUE, 2, CURRENT_TIMESTAMP, 'flyway'),
    ('Projektor Epson',     'OPR-001', 'Prenosni projektor',         'Magacin', NULL, TRUE, 3, CURRENT_TIMESTAMP, 'flyway');
