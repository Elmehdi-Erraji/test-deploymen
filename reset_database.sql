-- Drop all tables to force recreation
DROP TABLE IF EXISTS enrichment_requests CASCADE;
DROP TABLE IF EXISTS export_requests CASCADE;
DROP TABLE IF EXISTS lists_people CASCADE;
DROP TABLE IF EXISTS lists CASCADE;
DROP TABLE IF EXISTS people CASCADE;
DROP TABLE IF EXISTS companies CASCADE;
DROP TABLE IF EXISTS locations CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- Drop any remaining sequences
DROP SEQUENCE IF EXISTS enrichment_requests_id_seq CASCADE;
DROP SEQUENCE IF EXISTS export_requests_id_seq CASCADE;
DROP SEQUENCE IF EXISTS lists_id_seq CASCADE;
DROP SEQUENCE IF EXISTS people_id_seq CASCADE;
DROP SEQUENCE IF EXISTS companies_id_seq CASCADE;
DROP SEQUENCE IF EXISTS locations_id_seq CASCADE;
DROP SEQUENCE IF EXISTS users_id_seq CASCADE;

-- Force recreation on next startup
SELECT 'Database reset complete' as status;