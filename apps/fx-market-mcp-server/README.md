# RateRadar AI | FX Market MCP Server

A standalone Spring AI MCP server for the RateRadar AI financial research platform. It exposes EUR-based reference exchange rates to the Macro Scheduler and Embabel/GOAP orchestrator through MCP Streamable HTTP.

## Architecture

```mermaid
flowchart TD
  A[RateRadar AI / Embabel GOAP] --> B[Macro Scheduler MCP Host]
  B -->|MCP HTTP /mcp| C[FX Market MCP Server :8084]
  C --> D[FX tools]
  D --> E{Provider}
  E -->|demo| F[Synthetic weekday data]
  E -->|frankfurter| G[Frankfurter v1 API]
  B --> H[Redpanda market events]
```

This server supplies data; scheduling, event publishing and AI analysis belong to the host. It does not place trades or supply executable quotes.

## Tools

| Tool | Purpose |
|---|---|
| `listFxPairs` | EUR base and supported quote currencies |
| `getLatestFxRate` | Most recent available observation within 14 days |
| `getFxRateHistory` | Inclusive date range, up to 366 calendar days |
| `compareFxRates` | Percentage change between first and last available observations |

Supported quotes: USD, CHF, GBP, JPY, CAD, AUD, NOK, SEK. A EUR/CHF rate of 0.95 means CHF 0.95 per EUR 1. Rates are reference observations, not bid/ask prices. Changes are quote-per-EUR changes, not inverse returns. Missing dates are not filled. Each observation includes its date and `synthetic` flag. Demo values are fabricated and must not be used for investment decisions.

## Project layout

```
fx-market-mcp/
  build.gradle
  settings.gradle
  gradle/libs.versions.toml
  src/main/java/com/agilesolutions/rateradar/fx/
    FxMarketApplication.java
    model/       # observations and changes
    provider/    # demo and Frankfurter adapters
    security/    # optional bearer filter
    tools/       # MCP tool methods
  src/main/resources/application.yml
  src/test/java/
  k8s/deployment.yaml
  Dockerfile
```

## Build and run

Install JDK 25 and a compatible Gradle 9 release (9.1 or later with Java 25 support). Open `settings.gradle` in IntelliJ as a Gradle project. No wrapper is bundled.

```powershell
gradle clean test
gradle bootRun
```

MCP endpoint: `http://localhost:8084/mcp`. Default provider is `demo`; health: `http://localhost:8084/actuator/health`.

### Live reference rates

```powershell
$env:RATERADAR_PROVIDER = 'frankfurter'
$env:RATERADAR_MCP_TOKEN = 'replace-with-a-long-random-secret'
gradle bootRun
```

The live adapter calls the Frankfurter v1 time-series API at `https://api.frankfurter.dev/v1/` with EUR base and one quote. See https://frankfurter.dev/ for provider coverage, attribution, terms and availability. Network access is required. Reference data can be delayed and is not real-time trading data. No API key is configured. HTTP errors are surfaced, not silently replaced with demo data. Provider availability and API compatibility must be verified in your environment.

## MCP host integration

Configure your Spring AI MCP client to connect to `http://localhost:8084/mcp` using Streamable HTTP (not SSE). If a token is set, send `Authorization: Bearer <token>` on every MCP request, including initialization and subsequent session requests. Use an MCP client compatible with the server protocol. Example tool arguments after discovery:

```json
{"quote":"CHF"}
```

```json
{"quote":"USD","from":"2025-01-01","to":"2025-01-31"}
```

The host can use changes as inputs to a signal detector, then publish events to Redpanda. No event producer is included here. Use observation dates and synthetic flags when generating signals.

## Container and Kubernetes

```powershell
gradle clean bootJar
docker build -t fx-market-mcp:0.1.0 .
kubectl create secret generic fx-market-mcp-auth --from-literal=token='replace-with-a-long-random-secret'
kubectl apply -f k8s/deployment.yaml
kubectl port-forward service/fx-market-mcp 8084:8084
```

For a remote cluster, push the image to your registry and update the manifest image. Deployment defaults to demo mode; set `RATERADAR_PROVIDER` to `frankfurter` for live data. The secret must exist before deployment. The service is internal ClusterIP. Add TLS, network policies, secret management and appropriate authentication/authorization before production use. The simple bearer filter is not an OAuth implementation. If no token is configured, MCP is unauthenticated; use only in a trusted local environment.

## Configuration

| Environment variable | Default | Meaning |
|---|---|---|
| `SERVER_PORT` | 8084 | HTTP port |
| `RATERADAR_PROVIDER` | demo | `demo` or `frankfurter` |
| `RATERADAR_MCP_TOKEN` | empty | Optional bearer token |

## Tests and verification

Unit tests cover synthetic data, currency validation, date validation and rate comparison. Run `gradle clean test`. The archive was generated without a Java 25/Gradle build environment; compilation, dependency resolution, MCP client interoperability and live API access require verification. Dependency versions follow the RateRadar starter catalogue; adjust to your organization's supported releases if needed.

## Extending

Implement `FxProvider` for additional data sources, register a conditional Spring component and extend the pair catalog. Add provider contract tests and preserve date, units and synthetic provenance. Keep live and synthetic data separate. The server intentionally limits base currency to EUR; cross rates and volatility calculations are future extensions.
