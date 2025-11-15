-- Migrate categories to use translations table
-- This removes description fields and moves names to separate translation table

-- Create category_translations table
CREATE TABLE IF NOT EXISTS category_translations (
    category_id BIGINT NOT NULL REFERENCES categories(id) ON DELETE CASCADE,
    language VARCHAR(10) NOT NULL,
    name VARCHAR(200) NOT NULL,
    PRIMARY KEY (category_id, language)
);

-- Migrate existing data from categories to category_translations
INSERT INTO category_translations (category_id, language, name)
SELECT id, 'sk', name_sk FROM categories WHERE name_sk IS NOT NULL
ON CONFLICT (category_id, language) DO NOTHING;

INSERT INTO category_translations (category_id, language, name)
SELECT id, 'en', name_en FROM categories WHERE name_en IS NOT NULL
ON CONFLICT (category_id, language) DO NOTHING;

-- Drop old columns from categories
ALTER TABLE categories DROP COLUMN IF EXISTS name_sk;
ALTER TABLE categories DROP COLUMN IF EXISTS name_en;
ALTER TABLE categories DROP COLUMN IF EXISTS description_sk;
ALTER TABLE categories DROP COLUMN IF EXISTS description_en;

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_category_translations_category_id ON category_translations(category_id);
CREATE INDEX IF NOT EXISTS idx_category_translations_language ON category_translations(language);
CREATE INDEX IF NOT EXISTS idx_category_translations_name ON category_translations(name);

-- Comments
COMMENT ON TABLE category_translations IS 'Translations for category names in different languages';
COMMENT ON COLUMN category_translations.category_id IS 'Reference to the category';
COMMENT ON COLUMN category_translations.language IS 'Language code (e.g., sk, en, de)';
COMMENT ON COLUMN category_translations.name IS 'Translated category name';
