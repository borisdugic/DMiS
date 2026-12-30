-- Svi korisnici imaju lozinku: lozinka
INSERT INTO app_users (username, password_hash, full_name, email, role, active, created_at) VALUES
    ('ana',    '{bcrypt}$2a$10$a4ph9LF0i3b6D1teGKniaOc3SFr5ie/AET6UhmKChni5Knu63ESR.', 'Ana Petrović',    'ana.petrovic@firma.rs',  'USER',     TRUE, CURRENT_TIMESTAMP),
    ('marko',  '{bcrypt}$2a$10$a4ph9LF0i3b6D1teGKniaOc3SFr5ie/AET6UhmKChni5Knu63ESR.', 'Marko Ilić',      'marko.ilic@firma.rs',    'USER',     TRUE, CURRENT_TIMESTAMP),
    ('jelena', '{bcrypt}$2a$10$a4ph9LF0i3b6D1teGKniaOc3SFr5ie/AET6UhmKChni5Knu63ESR.', 'Jelena Simić',    'jelena.simic@firma.rs',  'APPROVER', TRUE, CURRENT_TIMESTAMP),
    ('admin',  '{bcrypt}$2a$10$a4ph9LF0i3b6D1teGKniaOc3SFr5ie/AET6UhmKChni5Knu63ESR.', 'Administrator',   'admin@firma.rs',         'ADMIN',    TRUE, CURRENT_TIMESTAMP);
