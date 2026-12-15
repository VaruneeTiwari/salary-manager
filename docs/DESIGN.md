# Design notes

## Architecture
Angular SPA -> Spring Boot REST API (controller -> service -> repository) -> MySQL 8 with Flyway migrations. Shipped as one container: the Angular build is served from Spring Boot's static resources (one URL, no CORS).

Backend is package-by-feature: `employee`, `insights`, `fx`, `seed`, `common`.

## Key decisions
| Decision | Why | Trade-off |
|---|---|---|
| Modular monolith | One team, one domain, 10k rows | Extract insights later if needed |
| Flyway + `ddl-auto=validate` | Reviewable, repeatable schema changes | Slightly more setup than auto DDL |
| MySQL 8 (InnoDB); tests on in-memory H2 in MySQL mode | Familiar, widely hosted; fast tests with no server | H2 and MySQL can differ subtly; add Testcontainers MySQL for full fidelity |
| `BigDecimal` / `NUMERIC(14,2)` | Exact money arithmetic | Verbose API |
| Currency derived from country | Invalid combinations are unrepresentable | Expats paid in another currency need a model change |
| FX at read time, fixed rates | No stale duplicated column; deterministic tests | Rates are illustrative, not live |
| Insights in memory via pure `SalaryStatistics` | MySQL has no `percentile_cont`, so a SQL median is awkward; trivially testable; 10k narrow rows is small | O(n) per request; use window functions (`ROW_NUMBER`), a summary table or a cache at scale |
| JPA Specifications, server-side paging, sort whitelist | Never ship 10k rows; no arbitrary sort paths | Offset paging gets slower for deep pages |
| DTO records, `PageResponse`, RFC 7807 errors | Stable API contract | Mapping code |
| JDBC batch seeder + pure deterministic generator | Fast, repeatable, unit-testable | Bypasses entity lifecycle (timestamps set manually) |

## Performance notes
Indexes on country, department, job_title; unique email. Pagination capped at 100. Insights load a 5-column projection. Seeder inserts in batches of 1,000. **Measure and record real timings here before submitting** (seed time, list endpoint, insights endpoint).

## Improvements
Auth + RBAC + audit log; salary history with effective dates; optimistic locking (`@Version`); insights caching or SQL percentiles; CSV import/export; pay bands and outliers; FULLTEXT index for search; CI pipeline; Playwright E2E; Testcontainers for MySQL.
