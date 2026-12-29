# Cleanup

Code and documentation that work but should be simpler or more accurate.

## Code

- Flyway only creates and then drops the unused `shedlock` table (`V1_0` and `V1_1`); the engine creates its own
  tables. Once `V1_1` has run in every environment, remove Flyway, `spring.flyway.enabled` and
  `src/main/resources/db/migration/`. Done when the service starts without Flyway and `README.md` no longer describes
  it. `flyway_schema_history` stays in each database until someone drops it by hand.

## Documentation

- `docs/README.md` has no link to the Confluence service page.

