# Module Boundaries

## Applications

Each application is an independently deployable Spring Boot service. Shared code belongs in `libs`, not in cross-application source dependencies.

## Libraries

- `event-contracts`: versioned event DTOs and shared domain identifiers.
- `mcp-common`: MCP metadata and common integration abstractions.
- `observability-starter`: shared tracing, metrics and logging conventions.
- `test-fixtures`: reusable test data and fixtures.

## Event envelope

All integration events should include:

- `eventId`
- `eventType`
- `schemaVersion`
- `occurredAt`
- `source`
- `correlationId`
- `payload`
