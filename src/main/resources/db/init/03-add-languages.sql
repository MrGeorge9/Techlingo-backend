-- Techlingo Database Migration: Dynamic Language Support
-- This script adds support for dynamic language management

-- Languages table
CREATE TABLE languages (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(10) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    native_name VARCHAR(100),
    flag VARCHAR(10),
    is_active BOOLEAN NOT NULL DEFAULT true,
    display_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for better performance
CREATE INDEX idx_languages_code ON languages(code);
CREATE INDEX idx_languages_is_active ON languages(is_active);

-- Insert default languages (Slovak, English, German, Czech)
-- IMPORTANT: Must insert BEFORE adding foreign key constraints
INSERT INTO languages (code, name, native_name, flag, is_active, display_order) VALUES
('sk', 'Slovak', 'Slovenčina', '🇸🇰', true, 1),
('en', 'English', 'English', '🇬🇧', true, 2),
('de', 'German', 'Deutsch', '🇩🇪', true, 3),
('cz', 'Czech', 'Čeština', '🇨🇿', true, 4);

-- Remove CHECK constraint from term_translations to allow dynamic languages
ALTER TABLE term_translations DROP CONSTRAINT IF EXISTS term_translations_language_check;

-- Add foreign key to languages table (after languages are inserted!)
ALTER TABLE term_translations
ADD CONSTRAINT fk_term_translations_language
FOREIGN KEY (language) REFERENCES languages(code) ON DELETE RESTRICT;

-- Category translations table (for multi-language category names)
CREATE TABLE category_translations (
    id BIGSERIAL PRIMARY KEY,
    category_key VARCHAR(100) NOT NULL,
    language_code VARCHAR(10) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    UNIQUE(category_key, language_code),
    FOREIGN KEY (language_code) REFERENCES languages(code) ON DELETE CASCADE
);

CREATE INDEX idx_category_translations_category_key ON category_translations(category_key);
CREATE INDEX idx_category_translations_language_code ON category_translations(language_code);

-- Migrate existing category data to category_translations
INSERT INTO category_translations (category_key, language_code, name, description)
SELECT
    key,
    'sk',
    name_sk,
    description_sk
FROM categories
WHERE name_sk IS NOT NULL;

INSERT INTO category_translations (category_key, language_code, name, description)
SELECT
    key,
    'en',
    name_en,
    description_en
FROM categories
WHERE name_en IS NOT NULL;

-- Add German and Czech translations for existing categories
INSERT INTO category_translations (category_key, language_code, name, description) VALUES
-- German translations
('material', 'de', 'Materialien', 'Baustoffe und Materialien'),
('statics', 'de', 'Statik', 'Tragwerksplanung und strukturelle Analyse'),
('structure', 'de', 'Struktur', 'Gebäudestruktur und strukturelle Elemente'),
('finishing', 'de', 'Ausbau', 'Innenausbau und Oberflächen'),
('energy', 'de', 'Energie', 'Energieeffizienz und Nachhaltigkeit'),
('hvac', 'de', 'HLK', 'Heizung, Lüftung und Klimatechnik'),
('other', 'de', 'Sonstiges', 'Andere verwandte Begriffe'),

-- Czech translations
('material', 'cz', 'Materiály', 'Stavební materiály'),
('statics', 'cz', 'Statika', 'Statika staveb'),
('structure', 'cz', 'Konstrukce', 'Konstrukce budov'),
('finishing', 'cz', 'Dokončení', 'Dokončovací práce'),
('energy', 'cz', 'Energie', 'Energetická účinnost'),
('hvac', 'cz', 'HVAC', 'Vytápění, větrání a klimatizace'),
('other', 'cz', 'Ostatní', 'Ostatní související termíny');

-- Comments
COMMENT ON TABLE languages IS 'Supported languages in the application';
COMMENT ON TABLE category_translations IS 'Category names and descriptions in different languages';
COMMENT ON COLUMN languages.code IS 'ISO language code (e.g., sk, en, de)';
COMMENT ON COLUMN languages.is_active IS 'Whether the language is currently active';
COMMENT ON COLUMN languages.display_order IS 'Order for displaying languages in UI';
