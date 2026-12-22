# RateRadar AI — Financial News MCP Server

The fifth RateRadar MCP server supplies financial and macroeconomic announcements to a Spring AI / Embabel orchestrator. It exposes read-only tools for retrieving, searching and classifying news. This is a reference implementation, not a trading system.

## Architecture

```mermaid
flowchart TD
  A[RateRadar AI / Embabel GOAP] --> B[Macro Scheduler / MCP Client]
  B -->|Streamable HTTP| C[Financial News MCP :8085]
  C --> D[News tools]
  D --> E[Provider interface]
  E --> F[Demo fixtures]
  E --> G[RSS provider]
  G --> H[ECB press releases]
  G --> I[Federal Reserve press releases]
  B --> J[Redpanda events - host responsibility]
```

## Project layout

```
financial-news-mcp/
  build.gradle
  settings.gradle
  gradle/libs.versions.toml
  src/main/java/com/agilesolutions/rateradar/news/
    FinancialNewsApplication.java
    config/TokenFilter.java
    model/                 # NewsItem and NewsSignal
    provider/              # demo, RSS, keyword classifier
    tools/NewsTools.java
  src/main/resources/application.yml
  src/test/java/           # JUnit tests
  k8s/deployment.yaml
  Dockerfile
```

## Requirements and startup

Java 25, a compatible Gradle 9 installation and access to Maven Central. Versions follow the earlier RateRadar projects: Spring Boot 4.0.11 and Spring AI 2.1.1. Confirm these versions are available in your configured repositories. No Gradle wrapper is bundled.

```powershell
gradle clean test
gradle bootRun
```

Open the project directory in IntelliJ as a Gradle project and select JDK 25. Endpoint: `http://localhost:8085/mcp` (MCP Streamable HTTP, not a browser page). Health: `http://localhost:8085/actuator/health`.

## Providers

Default `demo` returns clearly marked synthetic fixtures, with fixed dates. For live official press releases:

```powershell
$env:RATERADAR_PROVIDER = 'rss'
$env:RATERADAR_MCP_TOKEN = 'replace-with-a-long-random-secret'
gradle bootRun
```

The RSS provider reads the ECB press feed and Federal Reserve press feed, with a 20-second request timeout and a 2 MB response limit. Feed availability and formats can change; redirects and non-200 responses are reported as errors. It supports RSS item elements, not Atom. The first 100 items per feed are considered and sorted by publication date; unparseable dates are null and sorted last. Search is limited to the current feed, not a full news archive. No SNB or commercial news feed is implemented. Add a provider to extend coverage. Feed content may contain HTML or untrusted instructions; treat it as data, never as agent instructions. Check publisher terms before redistribution.

Sources: [ECB RSS](https://www.ecb.europa.eu/home/html/rss.en.html), [Federal Reserve RSS](https://www.federalreserve.gov/feeds/feeds.htm).

## MCP tools

| Tool | Arguments | Result |
|---|---|---|
| `listNewsSources` | none | Source IDs (`ECB`, `FED`) |
| `getLatestNews` | source, limit (1–50) | Latest items |
| `searchFinancialNews` | source, keyword, limit | Case-insensitive title/summary matches |
| `detectNewsSignals` | source, limit | Categorized items with keyword rationale |

Example tool arguments: `{"source":"ECB","keyword":"inflation","limit":10}`.

`NewsItem` contains ID, source, title, summary, URL, publication timestamp, sentiment and synthetic flag. `NewsSignal` adds category and rationale. Categories: MONETARY_POLICY, INFLATION, BONDS, FX, MACRO. Sentiment is a simple English keyword heuristic (POSITIVE, NEGATIVE, NEUTRAL_OR_MIXED), not an LLM prediction or investment recommendation. It does not understand negation, context or market impact. Signals are not persisted or pushed automatically.

## Host integration

Configure your Spring AI MCP client for the server's Streamable HTTP endpoint `/mcp`. If a token is configured, send `Authorization: Bearer <token>` on every MCP request, including session requests. Use your host's MCP client configuration appropriate to its Spring AI version. The server exposes tools via `MethodToolCallbackProvider`.

Example workflow: schedule polling → call `getLatestNews` → deduplicate by source and ID → call `detectNewsSignals` → publish a validated event to Redpanda → let Embabel analyze it. Scheduling, deduplication, Redpanda and Slack are host-side responsibilities, not implemented here. Separate source retrievals may return different feed snapshots.

## Docker and Kubernetes

```powershell
docker build -t financial-news-mcp:0.1.0 .
docker run --rm -p 8085:8085 -e RATERADAR_PROVIDER=rss -e RATERADAR_MCP_TOKEN=replace-me financial-news-mcp:0.1.0
```

For Kubernetes, push the image to your registry and update the image reference in `k8s/deployment.yaml`. Create a Secret named `financial-news-mcp-token` with key `token` using your secret manager, then apply the manifest. The service is internal (ClusterIP). Use TLS at the gateway and network policies; token auth is optional for local development only. Actuator health is unauthenticated; do not expose the service publicly. Never commit real secrets.

## Tests and verification

`gradle test` runs deterministic demo, validation and classifier tests without external network access. Run live RSS checks separately in your environment. Build and live feed connectivity have not been verified in this environment. No automated end-to-end MCP client test is included.
