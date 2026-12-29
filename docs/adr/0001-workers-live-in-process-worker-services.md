# 0001 Workers live in the process worker services

## Status

Accepted, 2026-12-28.

## Context

This service used to hold workers for messaging, support-management, care-management and financial-aid, one Maven
module per integration, plus `operaton-workers-ekonomisktbistand` for the financial assistance process. By December
2026 no deployed model used their topics:

- pw-drakel runs the financial assistance processes (`rakel-ekonomiskt-bistand-ateransokan`, `-nyansokan`,
  `-tillaggsansokan`) with its own workers and topics (`UpdateErrandTask`, `PrepareIncomeBasisTask` and others),
  and has its own copy of the income rules.
- The other pw-* services (alkt, e-signing, parking-permit, paratransit, land-and-exploitation) poll their own topics
  through `/engine-rest`.
- Our topics (`update-errand`, `prepare-income-basis` and the rest) appeared only in the Drakel handover models from
  September and October 2026.

Keeping both copies meant two implementations of the same income rules drifting apart, and OAuth clients towards four
services that the running processes never needed.

## Decision

Workers live in the pw-* service that owns the process, and this service runs none. The integration modules are
removed. The worker framework, the topic catalog and the example `log-message` worker went with the REST facade, see
[0002](0002-engine-rest-is-the-api.md).

## Consequences

- The service calls no other api-service-* and needs no client credentials.
- A model that still names one of the removed topics stops at that task and waits. The engine raises no incident for
  it, so check for open external tasks on the removed topics before deploying this to an environment.
- A worker that no pw-* service owns needs a new home. Running it here means writing a worker framework again.

