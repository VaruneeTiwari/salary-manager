# AI workflow

**Principle:** AI accelerates; I decide and verify.

1. **Challenge the plan first.** I wrote the problem, persona and scope, then asked AI to find weak assumptions and over-scoping. I kept what I agreed with.
2. **Acceptance criteria -> tests first.** AI drafted failing tests from Given/When/Then; I reviewed that they failed for the right reason before implementing (red, green, refactor).
3. **Small vertical slices.** One prompt, one behaviour, explicit constraints (BigDecimal only, no new dependencies, no Spring in pure logic).
4. **Review every diff** as if from a new teammate; run the tests and the app.
5. **Record prompts** below, including those that went wrong.

## Prompts used (edit to match what you actually used)
- *Challenge:* "Senior engineer and product thinker: list the three weakest assumptions in this one-page requirements for an HR salary tool (10k employees, multi-country) and what I should cut. No code."
- *Tests first:* "JUnit 5 + AssertJ, no Spring: write failing tests for SalaryStatistics.of(Collection<BigDecimal>): odd/even median, rounding to 2 dp, empty input. No implementation."
- *Implement:* "Make these tests pass with the simplest code, BigDecimal only. Explain any design choice in one sentence."
- *Review:* "Review this diff for correctness, naming, error handling and test gaps. Be critical; list concrete changes."

## Where AI was wrong / what I changed (fill in with your real examples)
- e.g. suggested `double` for money -> replaced with `BigDecimal`, added rounding tests.
- e.g. generated tests that only verified mock interactions -> rewrote to assert behaviour.
- e.g. relied on a Hibernate enum mapping that failed schema validation -> stored the country code as a string and validated it in the domain.
