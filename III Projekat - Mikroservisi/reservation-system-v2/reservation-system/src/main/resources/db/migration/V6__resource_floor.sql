ALTER TABLE resources ADD COLUMN floor_number INT;

UPDATE resources SET floor_number = 0 WHERE inventory_code = 'SALA-A';

UPDATE resources SET floor_number = 1 WHERE inventory_code = 'SALA-B';