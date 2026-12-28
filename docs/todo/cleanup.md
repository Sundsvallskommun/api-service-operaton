# Cleanup

Code and documentation that work but should be simpler or more accurate.

## Code

- `operaton.history.suppressed-variables` in `application.yml` names `financialAidBasis` and
  `coApplicantFinancialAidBasis`, which no worker writes since `fetch-financial-aid-basis` was removed. The Javadoc of
  `SensitiveVariableHistoryLevel` still names the removed `EvaluateIncomeRulesWorker`. Done when the property is
  emptied or removed once no running instance holds those variables, and the Javadoc no longer names the worker.
  Code: `operaton-app/src/main/java/se/sundsvall/operaton/app/configuration/SensitiveVariableHistoryLevel.java`.
- The Flyway migration `V1_0__add_shedlock_table.sql` creates a `shedlock` table that nothing uses since the service
  stopped running scheduled workers. Done when a new migration drops it, or Flyway goes if no migration is left that
  the service needs. Code: `operaton-app/src/main/resources/db/migration/`.

## Documentation

- `docs/README.md` has no link to the Confluence service page.

