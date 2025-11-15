# Užitočné SQL príkazy pre Techlingo databázu

## Pripojenie do databázy

```bash
# Cez Docker kontajner
docker exec -it techlingo-postgres psql -U techlingo_user -d techlingo

# Alebo cez lokálny psql klient
psql -h localhost -U techlingo_user -d techlingo
# Heslo: techlingo_pass
```

## Základné príkazy

```sql
-- Zobrazenie všetkých tabuliek
\dt

-- Popis štruktúry tabuľky
\d users
\d terms
\d categories
\d term_categories

-- Ukončenie psql
\q
```

## Štatistiky

```sql
-- Počet záznamov v každej tabuľke
SELECT 'users' AS table_name, COUNT(*) AS count FROM users
UNION ALL
SELECT 'categories', COUNT(*) FROM categories
UNION ALL
SELECT 'terms', COUNT(*) FROM terms
UNION ALL
SELECT 'term_categories', COUNT(*) FROM term_categories
ORDER BY table_name;

-- Termíny podľa kategórií
SELECT tc.category_key, COUNT(*) as count
FROM term_categories tc
GROUP BY tc.category_key
ORDER BY count DESC;

-- Termíny vytvorené dnes
SELECT COUNT(*)
FROM terms
WHERE DATE(created_at) = CURRENT_DATE;
```

## Užívatelia

```sql
-- Všetci užívatelia
SELECT id, email, name, role, created_at
FROM users
ORDER BY id;

-- Len admini
SELECT id, email, name
FROM users
WHERE role = 'ADMIN';

-- Vytvorenie nového admin užívateľa (heslo: admin123)
INSERT INTO users (email, password, name, role, created_at, updated_at)
VALUES (
    'newadmin@techlingo.sk',
    '$2a$10$N9qo8uLOickgx2ZMRZoMye7IMWLqjXMNjJhJ6XLqGxqGXHNlQPGbm',
    'New Admin',
    'ADMIN',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Zmena role užívateľa
UPDATE users SET role = 'ADMIN' WHERE email = 'user@techlingo.sk';
```

## Kategórie

```sql
-- Všetky kategórie
SELECT * FROM categories ORDER BY key;

-- Pridanie novej kategórie
INSERT INTO categories (key, name_sk, name_en, description_sk, description_en)
VALUES (
    'safety',
    'Bezpečnosť',
    'Safety',
    'BOZP a bezpečnostné predpisy',
    'Health and safety regulations'
);

-- Aktualizácia kategórie
UPDATE categories
SET name_sk = 'Nový názov', description_sk = 'Nový popis'
WHERE key = 'material';

-- Zmazanie kategórie (pozor: CASCADE!)
DELETE FROM categories WHERE key = 'other';
```

## Termíny

```sql
-- Všetky termíny
SELECT id, slug, source, target, source_lang, target_lang
FROM terms
ORDER BY created_at DESC;

-- Termíny s kategóriami
SELECT
    t.id,
    t.slug,
    t.source,
    t.target,
    array_agg(tc.category_key) as categories
FROM terms t
LEFT JOIN term_categories tc ON t.id = tc.term_id
GROUP BY t.id, t.slug, t.source, t.target
ORDER BY t.id;

-- Vyhľadávanie termínov
SELECT slug, source, target
FROM terms
WHERE
    LOWER(source) LIKE LOWER('%beton%') OR
    LOWER(target) LIKE LOWER('%beton%') OR
    LOWER(definition) LIKE LOWER('%beton%');

-- Termíny podľa smeru prekladu
SELECT slug, source, target
FROM terms
WHERE source_lang = 'sk' AND target_lang = 'en'
ORDER BY source;

-- Termíny v konkrétnej kategórii
SELECT t.slug, t.source, t.target
FROM terms t
JOIN term_categories tc ON t.id = tc.term_id
WHERE tc.category_key = 'material'
ORDER BY t.source;

-- Termíny s viacerými kategóriami (material ALEBO energy)
SELECT DISTINCT t.slug, t.source, t.target
FROM terms t
JOIN term_categories tc ON t.id = tc.term_id
WHERE tc.category_key IN ('material', 'energy')
ORDER BY t.source;

-- Full-text search (PostgreSQL)
SELECT slug, source, target,
       ts_rank(to_tsvector('simple', source || ' ' || target || ' ' || COALESCE(definition, '')),
               plainto_tsquery('simple', 'tepelná izolácia')) AS rank
FROM terms
WHERE to_tsvector('simple', source || ' ' || target || ' ' || COALESCE(definition, ''))
      @@ plainto_tsquery('simple', 'tepelná izolácia')
ORDER BY rank DESC;
```

## Pridanie nového termínu

```sql
-- 1. Vloženie termínu
INSERT INTO terms (slug, source_lang, target_lang, source, target, definition, example_usage, created_at, updated_at)
VALUES (
    'novy-termin',
    'sk',
    'en',
    'Nový termín',
    'New term',
    'Definícia nového termínu.',
    'Príklad použitia v texte.',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
) RETURNING id;

-- Poznamenajte si ID (napr. 13)

-- 2. Priradenie kategórií
INSERT INTO term_categories (term_id, category_key) VALUES
(13, 'material'),
(13, 'other');

-- Alebo v jednom kroku (PostgreSQL WITH):
WITH new_term AS (
    INSERT INTO terms (slug, source_lang, target_lang, source, target, definition, example_usage, created_at, updated_at)
    VALUES (
        'dalsi-termin',
        'sk',
        'en',
        'Ďalší termín',
        'Another term',
        'Ďalšia definícia.',
        'Ďalší príklad.',
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP
    )
    RETURNING id
)
INSERT INTO term_categories (term_id, category_key)
SELECT id, category FROM new_term, unnest(ARRAY['material', 'statics']) category;
```

## Aktualizácia termínu

```sql
-- Aktualizácia základných údajov
UPDATE terms
SET
    source = 'Aktualizovaný názov',
    target = 'Updated name',
    definition = 'Nová definícia',
    updated_at = CURRENT_TIMESTAMP
WHERE slug = 'zelezo-beton';

-- Pridanie kategórie
INSERT INTO term_categories (term_id, category_key)
SELECT id, 'energy'
FROM terms
WHERE slug = 'zelezo-beton'
ON CONFLICT DO NOTHING;

-- Odstránenie kategórie
DELETE FROM term_categories
WHERE term_id = (SELECT id FROM terms WHERE slug = 'zelezo-beton')
  AND category_key = 'energy';

-- Nahradenie všetkých kategórií
BEGIN;
DELETE FROM term_categories WHERE term_id = (SELECT id FROM terms WHERE slug = 'zelezo-beton');
INSERT INTO term_categories (term_id, category_key)
SELECT id, category FROM terms, unnest(ARRAY['material', 'structure']) category
WHERE slug = 'zelezo-beton';
COMMIT;
```

## Zmazanie termínu

```sql
-- Zmazanie termínu (CASCADE automaticky zmaže aj term_categories)
DELETE FROM terms WHERE slug = 'novy-termin';

-- Alebo podľa ID
DELETE FROM terms WHERE id = 13;
```

## Backup a Restore

```bash
# Export databázy (backup)
docker exec techlingo-postgres pg_dump -U techlingo_user techlingo > backup.sql

# Alebo len dáta (bez schémy)
docker exec techlingo-postgres pg_dump -U techlingo_user --data-only techlingo > backup-data.sql

# Import databázy
docker exec -i techlingo-postgres psql -U techlingo_user -d techlingo < backup.sql

# Reset databázy (zmazanie a vytvorenie nanovo)
docker exec techlingo-postgres psql -U techlingo_user -d postgres -c "DROP DATABASE IF EXISTS techlingo"
docker exec techlingo-postgres psql -U techlingo_user -d postgres -c "CREATE DATABASE techlingo"
docker exec -i techlingo-postgres psql -U techlingo_user -d techlingo < src/main/resources/db/init/01-schema.sql
docker exec -i techlingo-postgres psql -U techlingo_user -d techlingo < src/main/resources/db/init/02-seed-data.sql
```

## Performance analýza

```sql
-- Veľkosť tabuliek
SELECT
    schemaname AS schema,
    tablename AS table,
    pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename)) AS size
FROM pg_tables
WHERE schemaname = 'public'
ORDER BY pg_total_relation_size(schemaname||'.'||tablename) DESC;

-- Počet riadkov v tabuľkách
SELECT
    schemaname,
    relname,
    n_live_tup AS row_count
FROM pg_stat_user_tables
ORDER BY n_live_tup DESC;

-- Indexy na tabuľke
SELECT
    indexname,
    indexdef
FROM pg_indexes
WHERE tablename = 'terms';

-- Analyze query performance
EXPLAIN ANALYZE
SELECT t.*
FROM terms t
JOIN term_categories tc ON t.id = tc.term_id
WHERE tc.category_key = 'material'
  AND LOWER(t.source) LIKE '%beton%';
```

## Utility funkcie

```sql
-- Generovanie slug z textu
CREATE OR REPLACE FUNCTION slugify(text) RETURNS text AS $$
    SELECT lower(
        regexp_replace(
            regexp_replace($1, '[^a-zA-Z0-9\s-]', '', 'g'),
            '\s+', '-', 'g'
        )
    );
$$ LANGUAGE SQL IMMUTABLE;

-- Použitie
SELECT slugify('Železobetón');  -- vrati: elezobetn (pozor na diakritiku!)

-- Lepšia verzia s odstránením diakritiky by potrebovala extension unaccent
```

---

💡 **Tip:** Všetky tieto príkazy môžete spustiť priamo v PostgreSQL CLI alebo cez pgAdmin/DBeaver.
