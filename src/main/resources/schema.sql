-- Create schema with TEXT columns to avoid BYTEA issues

-- Drop all tables if they exist
DROP TABLE IF EXISTS enrichment_requests CASCADE;
DROP TABLE IF EXISTS export_requests CASCADE;
DROP TABLE IF EXISTS list_items CASCADE;
DROP TABLE IF EXISTS lists CASCADE;
DROP TABLE IF EXISTS keywords CASCADE;
DROP TABLE IF EXISTS keyword_categories CASCADE;
DROP TABLE IF EXISTS import_jobs CASCADE;
DROP TABLE IF EXISTS person_emails CASCADE;
DROP TABLE IF EXISTS person_phones CASCADE;
DROP TABLE IF EXISTS people CASCADE;
DROP TABLE IF EXISTS companies CASCADE;
DROP TABLE IF EXISTS locations CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- Create users table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    first_name TEXT NOT NULL,
    last_name TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    role VARCHAR(50) NOT NULL DEFAULT 'USER',
    export_limit INTEGER DEFAULT 1000,
    enrichment_credits INTEGER DEFAULT 100,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP,
    is_active BOOLEAN DEFAULT true
);

-- Create locations table
CREATE TABLE locations (
    id BIGSERIAL PRIMARY KEY,
    city TEXT,
    state TEXT,
    country TEXT NOT NULL,
    postal_code TEXT,
    geojson TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create companies table
CREATE TABLE companies (
    id BIGSERIAL PRIMARY KEY,
    name TEXT NOT NULL,
    domain TEXT,
    industry TEXT,
    employee_count INTEGER,
    employee_count_range TEXT,
    website TEXT,
    linkedin_url TEXT,
    description TEXT,
    keywords TEXT[],
    vat_number TEXT,
    revenue DECIMAL(15,2),
    last_balance_sheet_date DATE,
    annual_revenue DECIMAL(15,2),
    total_funding DECIMAL(15,2),
    latest_funding DECIMAL(15,2),
    latest_funding_amount DECIMAL(15,2),
    last_raised_at DATE,
    company_address TEXT,
    company_email TEXT,
    company_phone TEXT,
    facebook_url TEXT,
    twitter_url TEXT,
    seo_description TEXT,
    technologies TEXT[],
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create people table
CREATE TABLE people (
    id BIGSERIAL PRIMARY KEY,
    first_name TEXT,
    last_name TEXT,
    title TEXT,
    functions TEXT,
    seniority VARCHAR(100),
    company_id BIGINT REFERENCES companies(id),
    location_id BIGINT REFERENCES locations(id),
    primary_email TEXT,
    email_confidence DECIMAL(3,2),
    primary_phone TEXT,
    linkedin_url TEXT,
    linkedin_connections INTEGER,
    job_start_date DATE,
    is_enriched BOOLEAN DEFAULT false,
    data_quality_score DECIMAL(3,2),
    keywords TEXT[],
    departments TEXT[],
    email_status TEXT,
    mobile_phone TEXT,
    corporate_phone TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create lists table
CREATE TABLE lists (
    id BIGSERIAL PRIMARY KEY,
    name TEXT NOT NULL,
    description TEXT,
    user_id BIGINT NOT NULL REFERENCES users(id),
    is_shared BOOLEAN DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create list_items table (junction table for lists and people)
CREATE TABLE list_items (
    id BIGSERIAL PRIMARY KEY,
    list_id BIGINT NOT NULL REFERENCES lists(id) ON DELETE CASCADE,
    person_id BIGINT REFERENCES people(id),
    company_id BIGINT REFERENCES companies(id),
    added_by_user_id BIGINT NOT NULL REFERENCES users(id),
    added_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    notes TEXT
);

-- Create export_requests table
CREATE TABLE export_requests (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    export_type VARCHAR(50) NOT NULL,
    record_count INTEGER NOT NULL,
    file_name TEXT,
    status VARCHAR(50) DEFAULT 'PROCESSING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP,
    download_url TEXT,
    expires_at TIMESTAMP
);

-- Create enrichment_requests table
CREATE TABLE enrichment_requests (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    person_id BIGINT REFERENCES people(id),
    company_id BIGINT REFERENCES companies(id),
    enrichment_type VARCHAR(50) NOT NULL,
    status VARCHAR(50) DEFAULT 'PENDING',
    credits_used INTEGER DEFAULT 1,
    requested_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP,
    error_message TEXT
);

-- Create keyword_categories table
CREATE TABLE keyword_categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    slug VARCHAR(100) NOT NULL UNIQUE,
    parent_id BIGINT REFERENCES keyword_categories(id),
    type VARCHAR(20) DEFAULT 'multi-select',
    sort_order INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create keywords table
CREATE TABLE keywords (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    slug VARCHAR(100) NOT NULL UNIQUE,
    category_id BIGINT REFERENCES keyword_categories(id),
    aliases TEXT[],
    usage_count INTEGER DEFAULT 0,
    is_trending BOOLEAN DEFAULT false,
    is_featured BOOLEAN DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create import_jobs table
CREATE TABLE import_jobs (
    id BIGSERIAL PRIMARY KEY,
    import_id TEXT UNIQUE,
    user_id BIGINT REFERENCES users(id),
    file_name TEXT,
    file_size BIGINT,
    list_name TEXT,
    status VARCHAR(50) DEFAULT 'PROCESSING',
    total_rows BIGINT,
    processed_rows BIGINT DEFAULT 0,
    successful_rows BIGINT DEFAULT 0,
    skipped_rows BIGINT DEFAULT 0,
    error_rows BIGINT DEFAULT 0,
    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP,
    created_list_id BIGINT REFERENCES lists(id),
    error_message TEXT,
    import_settings TEXT,
    errors_json TEXT
);

-- Create person_emails table
CREATE TABLE person_emails (
    id BIGSERIAL PRIMARY KEY,
    person_id BIGINT NOT NULL REFERENCES people(id),
    email TEXT NOT NULL,
    email_type VARCHAR(50) DEFAULT 'WORK',
    is_primary BOOLEAN DEFAULT false,
    is_verified BOOLEAN DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create person_phones table
CREATE TABLE person_phones (
    id BIGSERIAL PRIMARY KEY,
    person_id BIGINT NOT NULL REFERENCES people(id),
    phone VARCHAR(50) NOT NULL,
    phone_type VARCHAR(50) DEFAULT 'WORK',
    is_primary BOOLEAN DEFAULT false,
    is_verified BOOLEAN DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for better performance
CREATE INDEX idx_companies_name ON companies(name);
CREATE INDEX idx_companies_industry ON companies(industry);
CREATE INDEX idx_companies_domain ON companies(domain);

CREATE INDEX idx_people_first_name ON people(first_name);
CREATE INDEX idx_people_last_name ON people(last_name);
CREATE INDEX idx_people_title ON people(title);
CREATE INDEX idx_people_email ON people(primary_email);
CREATE INDEX idx_people_company_id ON people(company_id);
CREATE INDEX idx_people_location_id ON people(location_id);
CREATE INDEX idx_people_seniority ON people(seniority);

CREATE INDEX idx_locations_country ON locations(country);
CREATE INDEX idx_locations_city ON locations(city);
CREATE INDEX idx_locations_state ON locations(state);

CREATE INDEX idx_keyword_categories_slug ON keyword_categories(slug);
CREATE INDEX idx_keyword_categories_parent ON keyword_categories(parent_id);

CREATE INDEX idx_keywords_slug ON keywords(slug);
CREATE INDEX idx_keywords_category ON keywords(category_id);

CREATE INDEX idx_person_emails_person_id ON person_emails(person_id);
CREATE INDEX idx_person_emails_email ON person_emails(email);

CREATE INDEX idx_person_phones_person_id ON person_phones(person_id);
CREATE INDEX idx_person_phones_phone ON person_phones(phone);

-- Add indexes for the stats queries
CREATE INDEX idx_people_is_enriched ON people (is_enriched);
CREATE INDEX idx_people_primary_email_not_null ON people (primary_email) WHERE primary_email IS NOT NULL;
CREATE INDEX idx_people_primary_phone_not_null ON people (primary_phone) WHERE primary_phone IS NOT NULL;
CREATE INDEX idx_companies_website_not_null ON companies (website) WHERE website IS NOT NULL;
CREATE INDEX idx_companies_linkedin_not_null ON companies (linkedin_url) WHERE linkedin_url IS NOT NULL;



CREATE TABLE dashboard_statistics (
                                      id SERIAL PRIMARY KEY,
                                      stat_name VARCHAR(100) UNIQUE NOT NULL,
                                      stat_value BIGINT NOT NULL DEFAULT 0,
                                      last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Initialize with current counts
INSERT INTO dashboard_statistics (stat_name, stat_value) VALUES
                                                             ('total_people', (SELECT COUNT(*) FROM people)),
                                                             ('total_companies', (SELECT COUNT(*) FROM companies)),
                                                             ('total_locations', (SELECT COUNT(*) FROM locations)),
                                                             ('enriched_people', (SELECT COUNT(*) FROM people WHERE is_enriched = true)),
                                                             ('people_with_email', (SELECT COUNT(*) FROM people WHERE primary_email IS NOT NULL AND primary_email != '')),
                                                             ('people_with_phone', (SELECT COUNT(*) FROM people WHERE primary_phone IS NOT NULL AND primary_phone != '')),
                                                             ('companies_with_website', (SELECT COUNT(*) FROM companies WHERE website IS NOT NULL AND website != '')),
                                                             ('companies_with_linkedin', (SELECT COUNT(*) FROM companies WHERE linkedin_url IS NOT NULL AND linkedin_url != '')),
                                                             ('active_users', (SELECT COUNT(*) FROM users WHERE is_active = true)),
                                                             ('admin_users', (SELECT COUNT(*) FROM users WHERE role = 'ADMIN')),
                                                             ('total_exports', (SELECT COUNT(*) FROM export_requests)),
                                                             ('total_enrichments', (SELECT COUNT(*) FROM enrichment_requests));


-- //////////////////////////////////////////// Companies table triggers start ////////////////////////////////////////////
CREATE OR REPLACE FUNCTION companies_insert_trigger()
    RETURNS TRIGGER AS $$
BEGIN
    PERFORM update_dashboard_stat('total_companies', 1);

    IF NEW.website IS NOT NULL AND NEW.website != '' THEN
        PERFORM update_dashboard_stat('companies_with_website', 1);
END IF;

    IF NEW.linkedin_url IS NOT NULL AND NEW.linkedin_url != '' THEN
        PERFORM update_dashboard_stat('companies_with_linkedin', 1);
END IF;

RETURN NEW;
END;
$$ LANGUAGE plpgsql;


CREATE OR REPLACE FUNCTION companies_delete_trigger()
    RETURNS TRIGGER AS $$
BEGIN
    PERFORM update_dashboard_stat('total_companies', -1);

    IF OLD.website IS NOT NULL AND OLD.website != '' THEN
        PERFORM update_dashboard_stat('companies_with_website', -1);
END IF;

    IF OLD.linkedin_url IS NOT NULL AND OLD.linkedin_url != '' THEN
        PERFORM update_dashboard_stat('companies_with_linkedin', -1);
END IF;

RETURN OLD;
END;
$$ LANGUAGE plpgsql;


CREATE OR REPLACE FUNCTION companies_update_trigger()
    RETURNS TRIGGER AS
$$
BEGIN
    -- Handle website changes
    IF (OLD.website IS NULL OR OLD.website = '') AND (NEW.website IS NOT NULL AND NEW.website != '') THEN
        PERFORM update_dashboard_stat('companies_with_website', 1);
    ELSIF (OLD.website IS NOT NULL AND OLD.website != '') AND (NEW.website IS NULL OR NEW.website = '') THEN
        PERFORM update_dashboard_stat('companies_with_website', -1);
END IF;

    -- Handle LinkedIn changes
    IF (OLD.linkedin_url IS NULL OR OLD.linkedin_url = '') AND
       (NEW.linkedin_url IS NOT NULL AND NEW.linkedin_url != '') THEN
        PERFORM update_dashboard_stat('companies_with_linkedin', 1);
    ELSIF (OLD.linkedin_url IS NOT NULL AND OLD.linkedin_url != '') AND
          (NEW.linkedin_url IS NULL OR NEW.linkedin_url = '') THEN
        PERFORM update_dashboard_stat('companies_with_linkedin', -1);
END IF;

RETURN NEW;
END;
$$ LANGUAGE plpgsql;


CREATE TRIGGER companies_insert_stats_trigger
    AFTER INSERT ON companies
    FOR EACH ROW EXECUTE FUNCTION companies_insert_trigger();

CREATE TRIGGER companies_delete_stats_trigger
    AFTER DELETE ON companies
    FOR EACH ROW EXECUTE FUNCTION companies_delete_trigger();

CREATE TRIGGER companies_update_stats_trigger
    AFTER UPDATE ON companies
    FOR EACH ROW EXECUTE FUNCTION companies_update_trigger();

-- //////////////////////////////////////////// Companies table triggers end ////////////////////////////////////////////

-- //////////////////////////////////////////// people table triggers start ////////////////////////////////////////////
-- People INSERT trigger
CREATE OR REPLACE FUNCTION people_insert_trigger()
    RETURNS TRIGGER AS $$
BEGIN
    PERFORM update_dashboard_stat('total_people', 1);

    IF NEW.is_enriched = true THEN
        PERFORM update_dashboard_stat('enriched_people', 1);
END IF;

    IF NEW.primary_email IS NOT NULL AND NEW.primary_email != '' THEN
        PERFORM update_dashboard_stat('people_with_email', 1);
END IF;

    IF NEW.primary_phone IS NOT NULL AND NEW.primary_phone != '' THEN
        PERFORM update_dashboard_stat('people_with_phone', 1);
END IF;

RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- People DELETE trigger
CREATE OR REPLACE FUNCTION people_delete_trigger()
    RETURNS TRIGGER AS $$
BEGIN
    PERFORM update_dashboard_stat('total_people', -1);

    IF OLD.is_enriched = true THEN
        PERFORM update_dashboard_stat('enriched_people', -1);
END IF;

    IF OLD.primary_email IS NOT NULL AND OLD.primary_email != '' THEN
        PERFORM update_dashboard_stat('people_with_email', -1);
END IF;

    IF OLD.primary_phone IS NOT NULL AND OLD.primary_phone != '' THEN
        PERFORM update_dashboard_stat('people_with_phone', -1);
END IF;

RETURN OLD;
END;
$$ LANGUAGE plpgsql;

-- People UPDATE trigger
CREATE OR REPLACE FUNCTION people_update_trigger()
    RETURNS TRIGGER AS $$
BEGIN
    -- Handle enrichment changes
    IF OLD.is_enriched != NEW.is_enriched THEN
        IF NEW.is_enriched = true THEN
            PERFORM update_dashboard_stat('enriched_people', 1);
ELSE
            PERFORM update_dashboard_stat('enriched_people', -1);
END IF;
END IF;

    -- Handle email changes
    IF (OLD.primary_email IS NULL OR OLD.primary_email = '') AND (NEW.primary_email IS NOT NULL AND NEW.primary_email != '') THEN
        PERFORM update_dashboard_stat('people_with_email', 1);
    ELSIF (OLD.primary_email IS NOT NULL AND OLD.primary_email != '') AND (NEW.primary_email IS NULL OR NEW.primary_email = '') THEN
        PERFORM update_dashboard_stat('people_with_email', -1);
END IF;

    -- Handle phone changes
    IF (OLD.primary_phone IS NULL OR OLD.primary_phone = '') AND (NEW.primary_phone IS NOT NULL AND NEW.primary_phone != '') THEN
        PERFORM update_dashboard_stat('people_with_phone', 1);
    ELSIF (OLD.primary_phone IS NOT NULL AND OLD.primary_phone != '') AND (NEW.primary_phone IS NULL OR NEW.primary_phone = '') THEN
        PERFORM update_dashboard_stat('people_with_phone', -1);
END IF;

RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Attach triggers to people table
CREATE TRIGGER people_insert_stats_trigger AFTER INSERT ON people FOR EACH ROW EXECUTE FUNCTION people_insert_trigger();
CREATE TRIGGER people_delete_stats_trigger AFTER DELETE ON people FOR EACH ROW EXECUTE FUNCTION people_delete_trigger();
CREATE TRIGGER people_update_stats_trigger AFTER UPDATE ON people FOR EACH ROW EXECUTE FUNCTION people_update_trigger();


-- //////////////////////////////////////////// people table triggers end ////////////////////////////////////////////
-- // function to update the statistics dashboard
CREATE OR REPLACE FUNCTION update_dashboard_stat(stat_name_param VARCHAR, delta_value INTEGER)
    RETURNS VOID AS $$
BEGIN
UPDATE dashboard_statistics
SET stat_value = stat_value + delta_value,
    last_updated = CURRENT_TIMESTAMP
WHERE stat_name = stat_name_param;
END;
$$ LANGUAGE plpgsql;
-- /// check for triggers
-- Show all triggers with their tables and functions
SELECT
    n.nspname AS schema_name,
    c.relname AS table_name,
    t.tgname AS trigger_name,
    p.proname AS function_name,
    CASE t.tgtype & 66
    WHEN 2 THEN 'BEFORE'
        WHEN 64 THEN 'INSTEAD OF'
        ELSE 'AFTER'
END AS trigger_timing,
    CASE t.tgtype & 28
        WHEN 4 THEN 'INSERT'
        WHEN 8 THEN 'DELETE'
        WHEN 16 THEN 'UPDATE'
        WHEN 12 THEN 'INSERT OR DELETE'
        WHEN 20 THEN 'INSERT OR UPDATE'
        WHEN 24 THEN 'DELETE OR UPDATE'
        WHEN 28 THEN 'INSERT OR DELETE OR UPDATE'
END AS trigger_event
FROM pg_trigger t
         JOIN pg_class c ON c.oid = t.tgrelid
         JOIN pg_namespace n ON n.oid = c.relnamespace
         JOIN pg_proc p ON p.oid = t.tgfoid
WHERE n.nspname = 'public'  -- Change to your schema
  AND NOT t.tgisinternal
ORDER BY c.relname, t.tgname;


--