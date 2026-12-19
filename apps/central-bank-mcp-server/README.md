# RateRadar AI — Central Bank MCP Server

**Server 2 of 5** · Java 25 · Spring Boot 4 · Spring AI · Gradle · Streamable HTTP MCP

Read-only central-bank rate tools for the RateRadar AI macro scheduler and Embabel orchestrator. This standalone project follows the Economic MCP Server package and version-catalogue conventions.

## Architecture

```mermaid
flowchart TD
  A[RateRadar AI / Embabel GOAP] --> B[Macro Scheduler MCP Host]
  B -->|MCP Streamable HTTP| C[Central Bank MCP :8082]
  C --> T[Rate tools]
  T --> P[RateProvider]
  P --> D[Demo fixtures]
  P --> L[Live provider]
  L --> F[FRED CSV: ECB and Fed series]
  L --> S[SNB Data Portal API]
  B -. future integration .-> R[Redpanda events]
```

The host, not this server, owns scheduling, event publication and AI reasoning. No trading or investment execution is performed.

## Supported series

| ID | Meaning | Live source |
|---|---|---|
| `ECB_DEPOSIT` | ECB deposit facility | [ECBDFR](https://fred.stlouisfed.org/series/ECBDFR) |
| `ECB_REFINANCING` | ECB main refinancing operations | [ECBMRRFR](https://fred.stlouisfed.org/series/ECBMRRFR) |
| `FED_EFFECTIVE` | Effective federal funds rate | [DFF](https://fred.stlouisfed.org/series/DFF) |
| `FED_UPPER` | Federal funds target upper bound | [DFEDTARU](https://fred.stlouisfed.org/series/DFEDTARU) |
| `FED_LOWER` | Federal funds target lower bound | [DFEDTARL](https://fred.stlouisfed.org/series/DFEDTARL) |
| `SNB_POLICY` | SNB policy rate | [SNB official data](https://data.snb.ch/en/topics/ziredev/cube/snbgwdzid), cube `snbgwdzid`, LZ |

All values are percentage points (e.g. 2.5 means 2.5%). Fed effective rate is not the policy target range. FRED is a distributor for ECB/Fed series, not a direct central-bank connection. SNB is queried directly. Dates are observation dates, not necessarily announcement or publication dates. Historical series may have gaps and different frequencies. Check upstream licensing and attribution before redistribution. No API keys are configured for these public endpoints.

## MCP tools

| Tool | Arguments | Result |
|---|---|---|
| `listCentralBankRates` | none | Series metadata |
| `getLatestRate` | `seriesId` | Latest observation within 365 days of UTC today |
| `getRateHistory` | `seriesId`, `from`, `to` | Inclusive chronological observations, max 10 years |
| `compareRateDates` | `seriesId`, `earlier`, `later` | As-of observations and change in basis points |

Dates use `YYYY-MM-DD`. Comparison selects the most recent observation on or before each date within a 365-day lookback. A 0.25 percentage-point rise equals +25 basis points. Empty results and upstream errors are errors, never silently replaced by demo data. The tool output includes source and demo flags. History requests return all observations within the range; use shorter windows for daily series.

## Run on Windows (PowerShell)

Install JDK 25 and a compatible Gradle 9 distribution. Open the extracted directory in IntelliJ as a Gradle project, selecting JDK 25 as Gradle JVM. No Gradle wrapper binary is bundled.

```powershell
gradle --version
gradle clean test
gradle bootRun
```

Default: demo provider, `http://127.0.0.1:8082/mcp`. Demo observations are synthetic monthly data for 2026, not real rates. Latest queries use the current UTC date and may return no data outside the fixture window. Historical demo queries can use 2026 dates.

Live mode:

```powershell
$env:RATERADAR_PROVIDER = 'live'
$env:RATERADAR_MCP_TOKEN = 'replace-with-a-long-random-secret'
gradle bootRun
```

For local development only, the default bearer token is `local-dev-change-me`. Send `Authorization: Bearer <token>` on every request. The filter rejects requests with an Origin header; this is intended for non-browser MCP clients. The filter also protects actuator endpoints. Do not expose this development filter or default token to the public internet. For remote deployment use TLS, a proper authenticated gateway, network restrictions and secret management. Bind address defaults to loopback. No browser CORS is enabled.

## Example MCP client configuration

Use a client supporting Streamable HTTP and custom headers. Endpoint: `http://127.0.0.1:8082/mcp`; header: `Authorization: Bearer <token>`. Discover tools after MCP initialization. Example tool arguments:

```json
{"seriesId":"SNB_POLICY"}
```

```json
{"seriesId":"ECB_DEPOSIT","earlier":"2026-01-01","later":"2026-06-01"}
```

## Integration with RateRadar-AI

Copy `src` into a new `apps/central-bank-mcp-server` subproject. Add `include 'apps:central-bank-mcp-server'` to the root settings, and use `integration/module-build.gradle` as a template for the module build. Merge version catalogue entries rather than duplicating aliases. This module is self-contained and does not require a `:common` project. If the root already applies the Boot plugin, follow its plugin convention. Keep port 8082 distinct from Economic MCP (8081).

## Container

```powershell
gradle bootJar
docker build -t rateradar-central-bank-mcp:0.1.0 .
```

The container needs `SERVER_ADDRESS=0.0.0.0` and a secret token. Example (local only):

```powershell
docker run --rm -p 127.0.0.1:8082:8082 -e SERVER_ADDRESS=0.0.0.0 -e RATERADAR_PROVIDER=live -e RATERADAR_MCP_TOKEN rateradar-central-bank-mcp:0.1.0
```

## Kubernetes

See `k8s/` for a deployment and service. Create the referenced Secret before deployment; do not commit secrets. Probes use TCP because HTTP health endpoints require authentication. Configure an authenticated gateway and network policy before exposing the service. Image must be built and pushed to your registry; update the image reference first.

## Tests and limitations

Unit tests cover parsing, validation and basis-point comparison using synthetic fixtures. Live upstream requests are not part of the test suite. Build and live connectivity have not been verified in the generation environment (JDK 21, no Gradle). Check dependency availability and upstream response formats with your local Java 25 build. No caching, rate limiting, persistence, release calendar or news analysis is implemented. FRED and SNB availability and publication delays apply. This is a development starter, not a production-certified service.

## Project layout

```text
src/main/java/com/agilesolutions/rateradar/centralbank/
  model/       rate metadata, observations and changes
  provider/    catalogue, demo and live adapters
  security/    bearer-token filter
  tools/       Spring AI MCP tools
src/test/      unit tests
integration/   multi-project integration template
k8s/           deployment and service
```
