-- Fix term_translations to use composite primary key (term_id, language)

-- Drop the old id column and create composite primary key
ALTER TABLE term_translations DROP CONSTRAINT IF EXISTS term_translations_pkey;
ALTER TABLE term_translations DROP COLUMN IF EXISTS id;
ALTER TABLE term_translations ADD PRIMARY KEY (term_id, language);
