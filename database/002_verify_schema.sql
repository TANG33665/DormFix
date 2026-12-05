USE dormfix;
SELECT table_name FROM information_schema.tables
WHERE table_schema = DATABASE() AND table_type = 'BASE TABLE' ORDER BY table_name;
SELECT table_name, constraint_name, constraint_type
FROM information_schema.table_constraints WHERE constraint_schema = DATABASE()
ORDER BY table_name, constraint_type, constraint_name;
