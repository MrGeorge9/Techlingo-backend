# Techlingo Backend - Quick Start Guide

## Rýchle spustenie (3 kroky)

### 1. Spustite PostgreSQL v Dockeri

```bash
cd D:/Projects/TechlingoApp/Techlingo-backend
docker-compose up -d
```

✅ Databáza sa automaticky vytvorí a naplní seed dátami!

### 2. Spustite Spring Boot aplikáciu

```bash
mvn spring-boot:run
```

### 3. Testujte API

Otvorte prehliadač: http://localhost:8080/api/terms

Alebo použite cURL:

```bash
# Prihlásenie
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@techlingo.sk","password":"admin123"}'

# Získanie termínov
curl http://localhost:8080/api/terms
```

## Demo prihlasovacie údaje

- **Admin:** admin@techlingo.sk / admin123
- **User:** user@techlingo.sk / user123

## Databázové údaje

- Host: localhost:5432
- Database: techlingo
- Username: techlingo_user
- Password: techlingo_pass

## Užitočné príkazy

```bash
# Zastavenie databázy
docker-compose down

# Reset databázy (zmazanie všetkých dát)
docker-compose down -v
docker-compose up -d

# Pripojenie do PostgreSQL
docker exec -it techlingo-postgres psql -U techlingo_user -d techlingo

# Zobrazenie logov
docker-compose logs -f postgres
```

## SQL príkazy v databáze

```sql
-- Zobrazenie tabuliek
\dt

-- Počet záznamov
SELECT 'users' AS table_name, COUNT(*) FROM users
UNION ALL SELECT 'categories', COUNT(*) FROM categories
UNION ALL SELECT 'terms', COUNT(*) FROM terms;

-- Všetci užívatelia
SELECT id, email, name, role FROM users;

-- Všetky termíny
SELECT slug, source, target FROM terms;
```

## Čo sa stane pri prvom spustení?

1. Docker Compose vytvorí PostgreSQL 16 kontajner
2. Spustia sa SQL skripty z `src/main/resources/db/init/`:
   - `01-schema.sql` - vytvorí 4 tabulky (users, categories, terms, term_categories)
   - `02-seed-data.sql` - naplní databázu:
     - 2 užívatelia (admin, user)
     - 7 kategórií (material, statics, structure, ...)
     - 12 stavebných termínov (SK→EN)
3. Spring Boot aplikácia sa pripojí na databázu
4. API je dostupné na http://localhost:8080

## Troubleshooting

**Problém: Port 5432 je už obsadený**
```bash
netstat -ano | findstr :5432
# Zastavte existujúci PostgreSQL alebo zmeňte port v docker-compose.yml
```

**Problém: Backend sa nemôže pripojiť na databázu**
```bash
# Overte že kontajner beží
docker ps

# Reštartujte kontajner
docker-compose restart
```

**Problém: Databáza je prázdna**
```bash
# Znova inicializujte databázu
docker-compose down -v
docker-compose up -d
```

## Ďalšie kroky

- Prečítajte si kompletný [README.md](README.md) pre detailnú dokumentáciu
- Testujte API endpointy pomocou Postman alebo Insomnia
- Prepojte frontend aplikáciu na backend

---

🚀 Happy coding!
