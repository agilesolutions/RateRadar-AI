# RateRadar AI — Bond Market MCP Server

A Spring AI Model Context Protocol (MCP) server for the RateRadar AI financial intelligence platform. It exposes US Treasury daily par yields and yield-curve spreads to an MCP host or AI agent. This is server 3 of the five-server design, alongside Economic Indicators, Central Bank, FX Market and Financial News.

## Purpose

Help the Macro Scheduler and Embabel/GOAP orchestrator retrieve bond-market evidence, identify yield-curve inversion and compare maturities. This service supplies data, not trading recommendations or autonomous trading. A negative 10Y–2Y spread indicates an inverted segment of the curve, not a guaranteed recession.

```mermaid
flowchart LR
  A[RateRadar AI Orchestrator / Embabel] --> B[Macro Scheduler / MCP Host]
  B -->|Streamable HTTP| C[Bond Market MCP]
  C --> D[Bond tools]
  D --> E[Provider interface]
  E --> F[US Treasury XML feed]
  E --> G[Deterministic demo data]
  B --> H[Redpanda events]
```

## Scope and data

- US Treasury daily **par** yields, not individual bond prices or total returns.
- Tenors: 1M, 2M, 3M, 4M, 6M, 1Y, 2Y, 3Y, 5Y, 7Y, 10Y, 20Y, 30Y. Availability varies by historical date.
- Percent units: `4.25` means 4.25%. Spreads are long minus short in basis points (100 bp = 1 percentage point).
- Live provider: [US Treasury daily interest rate data](https://home.treasury.gov/resource-center/data-chart-center/interest-rates). Uses the Treasury XML feed by calendar year. No API key required. Publication may lag; weekends and holidays have no new observations.
- Default demo data are synthetic and explicitly marked `synthetic: true`. Never use them as market data.
- This initial implementation does not include Swiss Confederation bonds, German Bunds, corporate bonds, prices or credit spreads. Add providers and a series catalogue for these in a later iteration.

## MCP tools

| Tool | Inputs | Output |
|---|---|---|
| `listBondSeries` | none | Supported tenors and source |
| `getLatestBondYield` | `series` | Latest observation within 14 calendar days |
| `getBondYieldHistory` | `series`, `from`, `to` | Inclusive daily observations, maximum 366 days |
| `getYieldSpread` | `longSeries`, `shortSeries` | Latest common-date spread within 14 days |

Example arguments: `{"longSeries":"10Y","shortSeries":"2Y"}`. Dates use ISO `YYYY-MM-DD`; future dates and reversed ranges are rejected. Missing observations are not interpolated. No common date produces an error. The spread uses the same observation date for both legs.

## Project layout

```text
bond-market-mcp/
├── build.gradle
├── settings.gradle
├── gradle/libs.versions.toml
├── src/main/java/com/agilesolutions/rateradar/bond/
│   ├── BondMarketApplication.java
│   ├── model/       # records
│   ├── provider/    # catalog, demo, Treasury HTTP and XML parser
│   ├── security/    # optional bearer-token filter
│   └── tools/       # Spring AI tool methods
├── src/main/resources/application.yml
├── src/test/        # unit tests and XML fixture
├── integration/     # host and multi-module examples
├── k8s/             # deployment and service
└── Dockerfile
```

## Build and run

Requirements: JDK 25 and a compatible Gradle 9.x installation. The version catalog matches the RateRadar starter's Spring Boot 4.0.11 and Spring AI 2.1.1 pins; verify availability in your artifact repository. No Gradle wrapper binaries are included.

```powershell
gradle clean test
gradle bootRun
```

Open IntelliJ IDEA, select **Open** on `settings.gradle`, use the Gradle wrapper or local Gradle installation, and select JDK 25 as the Gradle JVM. The MCP endpoint is `http://localhost:8083/mcp`; it is a protocol endpoint, not a browser dashboard. Health: `http://localhost:8083/actuator/health`.

### Live Treasury data

```powershell
$env:RATERADAR_PROVIDER = 'treasury'
$env:RATERADAR_MCP_TOKEN = 'replace-with-a-long-random-secret'
gradle bootRun
```

Use `Authorization: Bearer <token>` on MCP requests when the token is configured. With no token, the endpoint is open: use demo mode locally only, or configure authentication and network controls before exposing it. Use TLS at an ingress or reverse proxy. The filter protects `/mcp` only; actuator health is intentionally public. Do not commit secrets. `SERVER_PORT` overrides 8083.

### Docker and Kubernetes

```powershell
docker build -t bond-market-mcp:0.1.0 .
docker run --rm -p 8083:8083 -e RATERADAR_PROVIDER=treasury -e RATERADAR_MCP_TOKEN=replace-me bond-market-mcp:0.1.0
```

For Kubernetes, publish the image to your registry and update `k8s/deployment.yaml`. Create the `bond-mcp-auth` Secret with key `token` using your secret manager, then apply the manifest. The service is internal by default. Add TLS, network policies, resource sizing and production observability before deployment.

### MCP host integration

See `integration/mcp-client.yml` for a Spring AI Streamable HTTP client connection example. Configure the host's authentication headers when token protection is enabled. `integration/settings.gradle.example` describes how to include the module in the larger RateRadar project. The host owns scheduling and Redpanda publication; neither is implemented in this server.

## Extension points

Implement `BondProvider` for additional sources, extend `SeriesCatalog` and the data model as necessary, and register a conditional Spring component. Add tests for provider failures, missing dates and unit conversions. For international curves, preserve currency, issuer, instrument type and observation conventions before comparing yields.

## Verification and limitations

The archive contains unit tests for demo data, spread handling, validation and XML parsing. Build and live feed connectivity have not been verified in the generation environment. Test with your JDK/Gradle setup before deployment. Treasury requests are synchronous and uncached; production deployments should add caching, rate limiting, retry/backoff, monitoring and source schema checks. A missing or changed upstream feed may produce no observations or an error. Do not treat demo observations as live data.
