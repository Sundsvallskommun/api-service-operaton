# Architecture

api-service-operaton runs an embedded Operaton BPMN and DMN engine for the Sundsvall microservice landscape. It has no
API of its own. Clients deploy models, start and steer process instances, evaluate decisions and poll external tasks
through the engine's REST API at `/engine-rest`. See
[adr/0002-engine-rest-is-the-api.md](adr/0002-engine-rest-is-the-api.md).

The service tasks in the models are external tasks. The workers that serve them run in the process worker services
(pw-*), see [adr/0001-workers-live-in-process-worker-services.md](adr/0001-workers-live-in-process-worker-services.md).

Known clients: pw-alkt, pw-e-signing, pw-parking-permit, pw-paratransit, pw-land-and-exploitation and pw-drakel
through `/engine-rest`. TODO: api-service-caremanagement still calls `POST /{municipalityId}/decision-definitions/evaluate`,
which is gone, and has to move to `/engine-rest/decision-definition/key/{key}/evaluate`.

## Modules

|     Module      |                                                                                                              Role                                                                                                               |
|-----------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `operaton-app`  | The Spring Boot application. Pulls in `operaton-core` and Cockpit, Tasklist and Admin (`operaton-bpm-spring-boot-starter-webapp`), holds the engine plugins, `application.yml`, the Flyway migrations and the integration tests |
| `operaton-core` | The engine and its REST API (`operaton-bpm-spring-boot-starter-rest`), Spin JSON support and the database starter                                                                                                               |

## Cross-cutting rules

- **The engine is shared.** Every pw-* service deploys to and polls the same engine, separated only by the tenant id
  it deploys with. Anyone who reaches `/engine-rest` sees and can change every tenant's models and instances.
- **Service tasks are external tasks.** A model names a topic, and the worker for that topic polls the engine for it.
  Nothing in a model calls Java code directly.
- **A string variable holds at most 4000 characters.** The engine stores it in a `varchar(4000)` column.
  `VariableSizeGuardPlugin` in `operaton-app` fails a longer write with the variable's name instead of a persistence
  error. Keep large data in the service that owns it and carry a reference.
- **Named variables leave no history.** `SensitiveVariableHistoryPlugin` in `operaton-app` keeps the variables listed
  in `operaton.history.suppressed-variables` out of the engine's history tables, which nothing prunes.
- **Request and response bodies are never logged.** `PayloadLoggerSilencer` in `operaton-app` turns dept44's payload
  logger off, since process variables can carry personnummer and agency data.
- **The engine requires `READ_COMMITTED`.** The service does not set it. See Database Initialization in `README.md`.

## Endpoints

|        Path        |                            Served by                             |                  Used by                   |
|--------------------|------------------------------------------------------------------|--------------------------------------------|
| `/engine-rest/**`  | `operaton-bpm-spring-boot-starter-rest` (Jersey, not Spring MVC) | The pw-* services, through WSO2            |
| `/operaton/app/**` | `operaton-bpm-spring-boot-starter-webapp`                        | Cockpit, Tasklist and Admin in the browser |
| `/operaton/api/**` | `operaton-bpm-spring-boot-starter-webapp`                        | The webapps' own calls, not `/engine-rest` |

None of them is in the OpenAPI document at `/api-docs`. Operaton documents its REST API itself.

- WSO2 answers 404 for a path segment that contains `:`. Process and decision definition ids do (`key:1:abc`), so
  through the gateway use the `key/{key}` routes, such as `/engine-rest/process-definition/key/{key}/start`.

TODO: what protects `/engine-rest` and Cockpit in each environment.

## Deploying models

The repository holds no models. `META-INF/processes.xml` is empty and no `.bpmn` or `.dmn` file is on the classpath,
so nothing deploys at startup. The pw-* services deploy their own models through `/engine-rest/deployment/create`
with a tenant id and duplicate filtering, and a modeler can do the same.

- Deploying a file whose process or decision key already exists creates a new version, unless duplicate filtering is
  on and the file is unchanged. New instances start on the latest version and running instances stay on theirs until
  someone migrates them.
- Deleting a decision from a DMN file and deploying the file again does not remove it from the engine. The
  older deployment still holds it, and it stays the latest version of that key.

