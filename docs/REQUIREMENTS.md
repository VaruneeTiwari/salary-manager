# Requirements: Employee Salary Management

## Goal
Let ACME's HR Manager manage salary data for 10,000 employees across multiple countries in a web app instead of Excel, and answer questions about how the organisation pays people.

## Persona
HR Manager. Non-technical. Needs to find and fix employee records and answer leadership questions such as "median pay for Software Engineers in India?" or "which department pays most?".

## Problem
Excel is slow at this size, has no validation (duplicates, negative salaries, wrong currency), and every insight needs a manual pivot.

## Scope and features
1. **Employee directory**: search (name/email), filter (country, department, job title), sort, server-side pagination.
2. **Add / edit / delete** employees with validation (required fields, valid and unique email, salary > 0, known country, hire date not in the future).
3. **Pay insights**: organisation summary (headcount, countries, total payroll, average, median) and breakdown by country / department / job title (headcount, min, max, average, median).
4. **Multi-currency**: salary stored in local currency; currency derived from country; USD-normalised value for cross-country comparison using fixed, configurable rates. Country-scoped insights stay in local currency.
5. **Seed script**: 10,000 deterministic, realistic employees across 10 countries; idempotent.

## Success criteria
- HR answers the example questions in under 30 seconds without training.
- Directory and insights respond well under a second with 10,000 rows.
- Business rules (validation, statistics, FX) covered by fast, deterministic unit tests.

## Deliberately left out (and why)
| Left out | Reason |
|---|---|
| Authentication / roles | Single persona, fake data. First thing to add before real data (OIDC, RBAC, audit log). |
| Payroll, tax, payslips | Different problem (per-country compliance). |
| Salary history, bonuses, equity | Valuable v2 data model; schema leaves room for a history table. |
| Excel/CSV import | One-off migration; the seed script stands in. CSV export is on the roadmap. |
| Live FX rates | External dependency and non-deterministic tests; fixed, labelled rates instead. |
| Pay-gap / diversity analytics | Needs sensitive attributes and legal/privacy review. |
| Charting library | Tables with inline bars answer the questions with fewer dependencies. |

## Assumptions
One country, department and job title per employee. Salary is annual base salary in local currency. Ten countries are enough to demonstrate the multi-country need.
