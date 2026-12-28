# Documentation

Getting started and configuration are in the [root README](../README.md). The API is Operaton's REST API at `/engine-rest`.
Changes are listed in the [changelog](../CHANGELOG.md).

|                                                  Document                                                  |                             Covers                             |
|------------------------------------------------------------------------------------------------------------|----------------------------------------------------------------|
| [architecture.md](architecture.md)                                                                         | Modules, cross-cutting rules, endpoints, deploying models      |
| [adr/0001-workers-live-in-process-worker-services.md](adr/0001-workers-live-in-process-worker-services.md) | Why workers that call other services live in the pw-* services |
| [adr/0002-engine-rest-is-the-api.md](adr/0002-engine-rest-is-the-api.md)                                   | Why the engine's REST API replaced the service's own facade    |
| [todo/decisions-needed.md](todo/decisions-needed.md)                                                       | Behaviour that needs a decision before it changes              |
| [todo/cleanup.md](todo/cleanup.md)                                                                         | Code and documentation to simplify or correct                  |

Ownership, environments and contacts: Confluence. TODO: link to the service page.
