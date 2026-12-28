# 0002 The engine's REST API is the service's API

## Status

Accepted, 2026-12-28.

## Context

The service had its own REST facade under `/{municipalityId}`: deployments, process definitions and instances, message
correlation, decisions and a topic catalog, 18 operations in four modules. Operaton's own REST API at `/engine-rest`
ran next to it and covered the same ground and more: tenants, duplicate filtering, external tasks, incidents and
migration.

By December 2026 the facade had one known call, `POST /decision-definitions/evaluate` from api-service-caremanagement.
All six pw-* services deploy, start, correlate and poll through `/engine-rest`. The facade took `{municipalityId}` and
ignored it, could not deploy with a tenant id, took one file per deployment and created a new version on every deploy.

There is no rule that an API published in WSO2 must follow the dept44 contract. WSO2 is moving to JWT assertion, and
the service will validate that every call came through WSO2 and is validly signed.

## Decision

Remove the facade. `/engine-rest` is the API, published through WSO2. The JWT assertion check covers `/engine-rest`,
and Cockpit (`/operaton/**`) is exempt from it because people reach it in the browser, not through WSO2.

## Consequences

- api-service-caremanagement must move its decision evaluation to `/engine-rest/decision-definition/key/{key}/evaluate`
  before this is deployed. That call takes typed variables and answers in a different shape.
- The service has no OpenAPI document of its own to speak of. Operaton documents `/engine-rest`.
- `/engine-rest` is Jersey, not Spring MVC. A check written as a Spring Security filter reaches it, but an integration
  test has to show that a call without a valid assertion is refused.
- JWT assertion proves the call came through WSO2, not which client sent it. Every subscriber to the API can reach
  every tenant's models and instances until the engine checks tenants.

