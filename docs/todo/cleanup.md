# Cleanup

Code and documentation that work but should be simpler or more accurate.

## Code

- `operaton.history.suppressed-variables` in `application.yml` names `financialAidBasis` and
  `coApplicantFinancialAidBasis`, which no worker writes since `fetch-financial-aid-basis` was removed. The Javadoc of
  `SensitiveVariableHistoryLevel` still names the removed `EvaluateIncomeRulesWorker`. Done when the property is
  emptied or removed once no running instance holds those variables, and the Javadoc no longer names the worker.
  Code: `operaton-app/src/main/java/se/sundsvall/operaton/app/configuration/SensitiveVariableHistoryLevel.java`.

## Documentation

- `README.md` Configuration does not describe `operaton.cors.allowed-origins` or the `scheduler.<topic>.cron` key
  every worker reads.
- `docs/README.md` has no link to the Confluence service page.

