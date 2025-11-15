-- Techlingo Database Schema
-- PostgreSQL 16

-- Drop tables if they exist (for clean reinstall)
DROP TABLE IF EXISTS term_categories CASCADE;
DROP TABLE IF EXISTS term_translations CASCADE;
DROP TABLE IF EXISTS terms CASCADE;
DROP TABLE IF EXISTS categories CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- Users table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL CHECK (role IN ('USER', 'ADMIN')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Categories table
CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    key VARCHAR(100) NOT NULL UNIQUE,
    name_sk VARCHAR(255) NOT NULL,
    name_en VARCHAR(255) NOT NULL,
    description_sk TEXT,
    description_en TEXT
);

-- Terms table (base info only)
CREATE TABLE terms (
    id BIGSERIAL PRIMARY KEY,
    slug VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Term translations table (normalized translations per language)
CREATE TABLE term_translations (
    id BIGSERIAL PRIMARY KEY,
    term_id BIGINT NOT NULL REFERENCES terms(id) ON DELETE CASCADE,
    language VARCHAR(10) NOT NULL CHECK (language IN ('sk', 'en', 'de', 'cz')),
    term VARCHAR(500) NOT NULL,
    definition TEXT,
    example_usage TEXT,
    UNIQUE(term_id, language)
);

-- Term categories junction table (many-to-many)
CREATE TABLE term_categories (
    term_id BIGINT NOT NULL REFERENCES terms(id) ON DELETE CASCADE,
    category_key VARCHAR(100) NOT NULL,
    PRIMARY KEY (term_id, category_key)
);

-- Indexes for better query performance
CREATE INDEX idx_terms_slug ON terms(slug);
CREATE INDEX idx_terms_created_at ON terms(created_at);
CREATE INDEX idx_term_translations_term_id ON term_translations(term_id);
CREATE INDEX idx_term_translations_language ON term_translations(language);
CREATE INDEX idx_term_translations_term ON term_translations(term);
CREATE INDEX idx_term_categories_term_id ON term_categories(term_id);
CREATE INDEX idx_term_categories_category_key ON term_categories(category_key);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_categories_key ON categories(key);

-- Full-text search indexes (for better search performance)
CREATE INDEX idx_term_translations_term_fts ON term_translations USING gin(to_tsvector('simple', term));
CREATE INDEX idx_term_translations_definition_fts ON term_translations USING gin(to_tsvector('simple', definition));
CREATE INDEX idx_term_translations_example_fts ON term_translations USING gin(to_tsvector('simple', example_usage));

-- Comments
COMMENT ON TABLE users IS 'Application users with authentication';
COMMENT ON TABLE categories IS 'Construction term categories';
COMMENT ON TABLE terms IS 'Dictionary terms base info';
COMMENT ON TABLE term_translations IS 'Translations for terms in different languages';
COMMENT ON TABLE term_categories IS 'Junction table linking terms to categories';

COMMENT ON COLUMN users.role IS 'User role: USER or ADMIN';
COMMENT ON COLUMN terms.slug IS 'URL-friendly identifier';
COMMENT ON COLUMN term_translations.language IS 'Language code (sk, en, de, cz)';
COMMENT ON COLUMN term_translations.term IS 'Translated term';
