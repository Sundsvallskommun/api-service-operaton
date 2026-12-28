# Cleanup

Code and documentation that work but should be simpler or more accurate.

## Code

- The Flyway migration `V1_0__add_shedlock_table.sql` creates a `shedlock` table that nothing uses since the service
  stopped running scheduled workers. Done when a new migration drops it, or Flyway goes if no migration is left that
  the service needs. Code: `src/main/resources/db/migration/`.

## Documentation

- `docs/README.md` has no link to the Confluence service page.

