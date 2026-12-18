# RateRadar AI — Architecture Overview

## Runtime flow

1. `macro-scheduler` initiates scheduled economic monitoring.
2. Spring AI MCP clients invoke tools exposed by configured MCP servers.
3. The scheduler publishes normalized observations to Redpanda.
4. `signal-correlator` detects significant changes and publishes correlated signals.
5. `investigation-agent` uses Embabel to plan evidence-based investigations.
6. `rate-impact-agent` evaluates possible financial product implications.
7. `briefing-service` creates investor-facing summaries.
8. `command-api` exposes conversational and notification interfaces.

## Design constraints

- Keep provider adapters behind MCP tools.
- Preserve provenance, timestamps, units, currency and freshness.
- Separate deterministic calculations from LLM-generated interpretation.
- Use idempotent event handling and durable investigation state.
- Do not expose transaction execution tools to agents.
