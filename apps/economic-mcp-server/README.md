# RateRadar AI — Economic MCP Server

**Spring AI · MCP Streamable HTTP · Java 25 · Spring Boot 4**

Read-only economic data tools for the RateRadar AI platform. An MCP host discovers
and calls tools to retrieve observations and compare periods. This module does not
run the scheduler, LLM, investor chat or trade execution.

## Architecture

```mermaid
flowchart LR
  H[Spring AI MCP Host] -->|Bearer / Streamable HTTP| S[Economic MCP Server]
  S --> T[Annotated MCP tools]
  T --> P[Provider interface]
  P --> D[Deterministic demo]
  P --> E[ECB Data API]
```

## Tools

| Tool | Arguments | Result |
|---|---|---|
| list_economic_indicators | none | Supported IDs and units |
| get_latest_observation | indicator | Latest available observation |
| get_indicator_history | indicator, limit (1–24) | Newest first |
| compare_indicator_periods | indicator | Latest and previous, arithmetic difference |

Supported IDs: `ECB_POLICY_RATE`, `EURO_AREA_INFLATION`, `EUR_USD`, `EUR_CHF`.
The policy rate is the ECB main refinancing operations rate, not the deposit
facility rate. Inflation is euro area annual HICP. FX is the ECB reference rate,
not an executable quote. Changes in rates are percentage points, not relative
percent returns. No SNB policy rate or bond yields are implemented yet.

Observations include period, value, unit, source, source URL, retrieval time
and a simulated flag. Period is not the publication time; retrieval time does
not imply freshness. ECB observations may be delayed or revised.

## Run locally

Install JDK 25 and Gradle 9.x, or import this folder as a Gradle project in
IntelliJ with JDK 25. This standalone module has no bundled Gradle wrapper.

```powershell
$env:RATERADAR_MCP_TOKEN = "replace-with-a-long-random-token"
gradle clean test bootRun
```

Linux/macOS:

```bash
export RATERADAR_MCP_TOKEN='replace-with-a-long-random-token'
gradle clean test bootRun
```

Default mode is **synthetic demo data**, fixed to March 2025 and earlier.
For live ECB data (network access required):

```powershell
$env:RATERADAR_PROVIDER = "ecb"
gradle bootRun
```

Linux/macOS: `RATERADAR_PROVIDER=ecb gradle bootRun`.

Server: `http://127.0.0.1:8081/mcp`. Use an MCP client supporting Streamable
HTTP and send `Authorization: Bearer <token>` on every request. The default
local-only token is `local-dev-change-me`; replace it before use. The server
rejects requests with an Origin header. The health endpoint also requires the
token. Authentication is implemented by a servlet filter, not Spring AI.

## Integrate into the existing RateRadar multi-project

Copy this directory's `src` into `apps/economic-mcp-server/src` (replace the
placeholder application and configuration, avoiding duplicate main classes).
Replace `apps/economic-mcp-server/build.gradle` with the contents of
`integration/module-build.gradle`. Merge the catalogue alias for commons-csv
from `integration/catalogue-additions.toml` into the root catalogue.
The starter root already imports Spring Boot and Spring AI BOMs. Keep the
root `settings.gradle` include `apps:economic-mcp-server`. Do not copy this
standalone settings.gradle or root build.gradle over the parent project.

For the host, configure the Spring AI MCP client starter and streamable HTTP
connection to `http://127.0.0.1:8081`, endpoint `/mcp`, with the same bearer
header. See the Spring AI client transport documentation for header customization
for the selected release. The host is a separate application.

## Testing

`gradle test` runs deterministic tool and CSV parsing tests without network access.
For a live smoke test, start the server, connect an MCP client, list tools and
call `get_latest_observation` with `{"indicator":"ECB_POLICY_RATE"}`.
Repeat with demo and ECB providers and inspect the simulated flag. Live
provider availability and series keys should be verified against the ECB
Data Portal before deployment.

## Security and operations

Loopback binding, bearer-token checking and rejection of Origin headers are
local demonstration safeguards, not a production security architecture.
For remote use add TLS, identity-aware authorization, network policies,
rate limits, secret rotation, audit logging and an authenticated gateway.
Do not expose the default token or bind this demo publicly. No arbitrary URLs
or transaction execution tools are exposed. ECB requests have connection and
request timeouts; the response size is checked after download. Failures are surfaced
rather than silently replaced with synthetic data. The host should implement
retries, backoff, caching and freshness checks.

## Project layout

- `src/main/.../tools`: MCP tool definitions
- `src/main/.../provider`: demo and ECB data adapters
- `src/main/.../model`: typed observations and indicator registry
- `src/main/.../security`: local bearer-token filter
- `src/test`: offline tests
- `integration`: snippets for the parent Gradle build

## References

- https://docs.spring.io/spring-ai/reference/mcp/server/index.html
- https://data.ecb.europa.eu/
- https://data.ecb.europa.eu/help/api/overview

Educational market intelligence only; no investment advice or trading.
