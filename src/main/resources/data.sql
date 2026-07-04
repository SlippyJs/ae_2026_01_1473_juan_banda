INSERT INTO parking_spaces (code, status)
SELECT 'A1', 'DISPONIBLE' WHERE NOT EXISTS (SELECT 1 FROM parking_spaces WHERE code = 'A1');
INSERT INTO parking_spaces (code, status)
SELECT 'A2', 'DISPONIBLE' WHERE NOT EXISTS (SELECT 1 FROM parking_spaces WHERE code = 'A2');
INSERT INTO parking_spaces (code, status)
SELECT 'A3', 'DISPONIBLE' WHERE NOT EXISTS (SELECT 1 FROM parking_spaces WHERE code = 'A3');
INSERT INTO parking_spaces (code, status)
SELECT 'A4', 'DISPONIBLE' WHERE NOT EXISTS (SELECT 1 FROM parking_spaces WHERE code = 'A4');
