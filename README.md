# ACME Salary Manager

Web app for an HR Manager to manage salaries for 10,000 employees across 10 countries and answer how the organisation pays people.

**Stack:** Java 21, Spring Boot 3.3, Spring Data JPA, Flyway, MySQL 8 (H2 fallback profile and for tests), Angular 19 + Angular Material.

- Live demo: _add your deployed URL_
- Demo video: _add your video link_
- Docs: [requirements](docs/REQUIREMENTS.md) · [design and trade-offs](docs/DESIGN.md) · [AI workflow](docs/AI_WORKFLOW.md)

## Run locally
Prerequisites: Java 21, Maven 3.9+, Node 20+, Angular CLI 19.

```bash
# terminal 0: MySQL (or use your own MySQL 8: create nothing, the app creates the schema)
docker compose up -d mysql

# terminal 1: backend on :8080 (seeds 10,000 employees on first start)
cd backend && mvn spring-boot:run
# no MySQL available? use the embedded database instead:
#   Windows:  set SPRING_PROFILES_ACTIVE=h2 && mvn spring-boot:run
#   Mac/Linux: SPRING_PROFILES_ACTIVE=h2 mvn spring-boot:run

# terminal 2: frontend on :4200 (proxies /api to :8080)
cd frontend && npm install && npx ng serve --proxy-config proxy.conf.json
```
Open http://localhost:4200. To reset data: drop the `salary_manager` database (or `docker compose down -v`); for the H2 profile delete `backend/data/`.

## Run as one container
```bash
docker compose up --build
```
Open http://localhost:8080.

## Tests
```bash
cd backend && mvn test
cd frontend && npx ng test --watch=false --browsers=ChromeHeadless
```

## Configuration
| Variable | Default | Purpose |
|---|---|---|
| `DB_URL` / `DB_USER` / `DB_PASSWORD` | local MySQL, `root`/`root` | MySQL connection |
| `SPRING_PROFILES_ACTIVE` | _(none)_ | `h2` = embedded database, no MySQL needed |
| `SEED_ENABLED` | `true` | Seed when the table is empty |
| `SEED_COUNT` | `10000` | Number of employees to seed |
| `PORT` | `8080` | HTTP port |

## API
`GET/POST /api/employees`, `GET/PUT/DELETE /api/employees/{id}`, `GET /api/metadata`, `GET /api/insights/summary`, `GET /api/insights/pay?groupBy=COUNTRY|DEPARTMENT|JOB_TITLE&country=IN`.

## Performance (fill in after measuring)
Seed time: _?_ ms · list endpoint: _?_ ms · insights endpoint: _?_ ms.

## Known limitations
No authentication (fake data only), fixed illustrative FX rates, insights computed in memory (fine at 10k rows), the H2 profile resets on restart.
