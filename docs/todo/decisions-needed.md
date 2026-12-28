# Decisions needed

Behaviour that looks wrong but needs a decision before anyone changes it.

## Where the models live

No BPMN or DMN file is kept here, and the financial assistance models exist only in the Drakel engine and a working
copy in the team handover folder. The engine has been the master since 2026-10-05, edited through a modeler. Decide on
a repository for them and how it deploys.

## Every client sees every tenant

The pw-* services deploy with their own tenant ids, but the engine does not check tenants. Any client that reaches
`/engine-rest` can read, change and delete every tenant's models and instances, Drakel's personal data included.
JWT assertion will not change that, since it proves the call came through WSO2 and not which client sent it. Decide
whether the engine maps the WSO2 subscription to a tenant and turns on Operaton's tenant check.

## What protects the engine's own REST API and Cockpit

dept44's security chain permits every request, so `/engine-rest` and the webapps answer to anyone who reaches the
service. In Drakel `/engine-rest` was open to the internet until basic auth was put on the route on 2026-10-01.
`application.yml` no longer creates an admin user, so an environment that wants one sets it itself. The plan is JWT
assertion from WSO2 on `/engine-rest`, with Cockpit (`/operaton/**`) exempt and behind its own login.

Decide what each environment exposes.
