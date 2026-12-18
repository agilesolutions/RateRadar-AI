# RateRadar AI
### Autonomous Macro Intelligence & Investor Briefing Platform

**Spring Boot 4 · Spring AI · MCP · Embabel · Redpanda · Kubernetes · Terraform**

> An always-on agentic AI platform that monitors global economic developments, correlates financial market signals, evaluates their potential impact on financial product rates, and delivers intelligent investor briefings through conversational AI.

[![Java](https://img.shields.io/badge/Java-25-orange)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.x-brightgreen)](https://spring.io/projects/spring-boot)
[![Spring AI](https://img.shields.io/badge/Spring%20AI-MCP-blue)](https://spring.io/projects/spring-ai)
[![Embabel](https://img.shields.io/badge/Agent%20Framework-Embabel-purple)](https://embabel.com/)
[![Redpanda](https://img.shields.io/badge/Event%20Streaming-Redpanda-red)](https://redpanda.com/)
[![Kubernetes](https://img.shields.io/badge/Cloud-Kubernetes-326CE5)](https://kubernetes.io/)

---

## 1. Introduction

**UNDER CONSTRUCTION** — This project is under active development. The README will be updated as the platform evolves.

RateRadar AI demonstrates how modern Java and Spring technologies can be combined with Model Context Protocol (MCP) and goal-oriented agentic AI to build an autonomous financial market intelligence platform.
The platform continuously monitors global economic indicators, central bank announcements, financial market developments and macroeconomic trends.

An autonomous Spring Boot application acts as an MCP Host, connecting to specialized MCP servers that expose financial and economic information as discoverable tools.

Spring AI provides the MCP integration and LLM capabilities. Embabel provides goal-oriented agent orchestration for complex investigations. The collected information is correlated through an event-driven architecture. AI agents investigate significant developments and generate explanations of their possible implications for financial products.

Investors receive these insights through a modern conversational interface, automated briefings and configurable notifications.

<img title="Architecture" alt="Architecture" src="/docs/images/architecture.jpg" width="800">

### Core objectives

- Demonstrate Spring AI MCP Client and MCP Server implementations.
- Implement an autonomous 24/7 scheduled MCP Host.
- Demonstrate Embabel goal-oriented agent orchestration (GOAP).
- Integrate real-world economic and financial information providers.
- Correlate macroeconomic indicators with potential financial rate movements.
- Build an event-driven architecture using Redpanda.
- Provide a modern conversational investor experience.
- Deploy the complete platform using Docker and Kubernetes.
- Demonstrate production-oriented observability, resilience and security.

**This project is an educational market-intelligence and decision-support platform. It does not execute financial transactions or provide personalized investment advice.**

---

## 2. High-Level Architecture

```mermaid
flowchart TB
    subgraph EXT["External Economic Information"]
        ECB["ECB"]
        SNB["SNB"]
        FED["Federal Reserve"]
        FRED["FRED"]
        WB["World Bank"]
        NEWS["Financial News"]
    end

    subgraph MCP["MCP Integration Layer"]
        EMCP["Economic MCP Server"]
        BMCP["Bond Market MCP Server"]
        FMCP["FX MCP Server"]
        NMCP["News MCP Server"]
    end

    subgraph HOST["Autonomous Spring AI MCP Host"]
        SCHED["Macro Scheduler"]
        CLIENT["Spring AI MCP Client"]
        ORCH["Investigation Orchestrator"]
    end

    subgraph STREAM["Event Streaming"]
        RP[("Redpanda")]
    end

    subgraph AI["Agent Intelligence"]
        SC["Signal Correlator"]
        RI["Rate Impact Agent"]
        EA["Embabel Investigation Agent"]
        BS["Briefing Service"]
    end

    subgraph DATA["Persistence"]
        PG[("PostgreSQL")]
    end

    subgraph UX["Investor Experience"]
        API["Command API"]
        CHAT["Investor Chat"]
        ALERT["Investor Notifications"]
    end

    ECB --> EMCP
    SNB --> EMCP
    FED --> EMCP
    FRED --> EMCP
    WB --> EMCP
    NEWS --> NMCP

    EMCP --> CLIENT
    BMCP --> CLIENT
    FMCP --> CLIENT
    NMCP --> CLIENT

    SCHED --> CLIENT
    CLIENT --> ORCH
    ORCH --> RP

    RP --> SC
    SC --> RI
    RI --> EA
    EA --> BS

    SC --> PG
    RI --> PG
    EA --> PG
    BS --> PG

    BS --> API
    API --> CHAT
    API --> ALERT
```

### Architectural principles

- Domain-oriented application boundaries.
- Event-driven communication.
- MCP-based external tool integration.
- Goal-oriented agent orchestration.
- Separation of deterministic financial calculations and LLM reasoning.
- Persistent investigation history.
- Observable and resilient background processing.
- Cloud-native deployment.

The initial implementation will favor independently testable Spring Boot applications with clear domain boundaries, while avoiding unnecessary distributed-system complexity.

---

## 3. Technology Stack

| Component | Technology |
|---|---|
| Language | Java 25 |
| Application framework | Spring Boot 4 |
| AI integration | Spring AI |
| MCP | Spring AI MCP Client / Server |
| Agent orchestration | Embabel |
| Build | Gradle multi-project |
| Event streaming | Redpanda / Kafka |
| Database | PostgreSQL |
| Database migrations | Flyway |
| API | Spring Web / OpenAPI |
| Investor communication | Spring WebSocket / SSE |
| Testing | JUnit 5 / Mockito / Testcontainers |
| Containers | Docker |
| Orchestration | Kubernetes |
| Packaging | Helm |
| Infrastructure | Terraform |
| GitOps | FluxCD |
| Security | Spring Security / OAuth2 / OIDC |
| LLM local | Ollama |
| LLM gateway | LiteLLM |
| Monitoring | OpenTelemetry / Prometheus |
| Observability | Grafana / Loki / Tempo / Mimir |
| CI/CD | GitHub Actions |

### LLM provider architecture

The platform uses an abstraction layer to support different LLM providers.

Default configuration:

- Ollama for local development.
- OpenAI as an optional provider.
- Azure OpenAI as an optional provider.
- LiteLLM as the Kubernetes LLM gateway.

No application should be coupled to a specific LLM provider.

---

## 4. MCP Integration

MCP is the primary integration mechanism for external economic and financial information.

RateRadar implements both sides of the protocol:

1. MCP Host: the autonomous Spring Boot application.
2. MCP Clients: Spring AI components connecting to MCP servers.
3. MCP Servers: specialized economic information providers.

### MCP Server landscape

| MCP Server | Responsibilities |
|---|---|
| Economic Indicators MCP | Inflation, CPI, GDP and unemployment |
| Central Bank MCP | Policy rates, monetary policy and announcements |
| Bond Market MCP | Government yields and yield curves |
| FX Market MCP | Exchange rates and currency trends |
| Financial News MCP | Economic announcements and financial news |

### Example MCP tools

```text
CentralBankMCP
  getPolicyRate(country)
  getPolicyRateHistory(country)
  getRateDecision(bank)
  getCentralBankAnnouncements(bank)

EconomicIndicatorsMCP
  getInflation(country)
  getGDPGrowth(country)
  getUnemployment(country)
  getConsumerPriceIndex(country)

BondMarketMCP
  getGovernmentBondYield(country, maturity)
  getYieldCurve(country)
  compareBondYields(countries)

FXMarketMCP
  getExchangeRate(base, quote)
  getCurrencyTrend(base, quote, period)

FinancialNewsMCP
  searchEconomicNews(topic, period)
  getCentralBankAnnouncements(bank)
```

### Example MCP integration

The following illustrates the intended Spring AI integration. Exact APIs and configuration should be aligned with the selected Spring AI release.

```java
@Configuration
public class EconomicMcpConfiguration {

    @Bean
    ToolCallbackProvider economicTools(
            List<McpSyncClient> mcpClients) {

        return McpToolUtils.getToolCallbackProvider(
                mcpClients
        );
    }
}
```

The application dynamically discovers available MCP tools and makes them available to the AI investigation workflow.

The implementation should support:

- MCP server discovery.
- Tool discovery and invocation.
- Structured tool responses.
- Connection lifecycle management.
- Request timeouts.
- Error handling and retry policies.
- Source and timestamp metadata.
- MCP server health monitoring.

---

## 5. Autonomous 24/7 Macro Scheduler

The central component is the `macro-scheduler` application.

It acts as the autonomous MCP Host and orchestrates recurring economic investigations.

Spring Scheduling initiates the monitoring cycles. Spring AI invokes MCP tools, and the resulting observations are published to Redpanda.

### Monitoring schedule

| Process | Frequency |
|---|---|
| Economic indicator polling | Every 5 minutes |
| Market movement monitoring | Every 15 minutes |
| Macro signal correlation | Hourly |
| Rate impact investigations | On significant signals |
| Investor market briefing | Daily |
| Economic trend analysis | Weekly |
| Central bank event investigation | Event-driven |

Intervals are configurable and must respect individual provider rate limits and data publication schedules.

### Example scheduler

```java
@Component
@RequiredArgsConstructor
@Slf4j
public class MacroMonitoringScheduler {

    private final MacroInvestigationService investigationService;

    @Scheduled(
        fixedDelayString =
            "${rateradar.monitoring.interval:300000}"
    )
    public void monitorEconomicIndicators() {

        log.info("Starting economic monitoring cycle");

        investigationService
            .collectEconomicIndicators();
    }

    @Scheduled(
        cron = "${rateradar.briefing.cron:0 0 7 * * *}",
        zone = "${rateradar.timezone:Europe/Amsterdam}"
    )
    public void generateDailyBriefing() {

        log.info("Generating daily investor briefing");

        investigationService
            .generateDailyBriefing();
    }
}
```

The scheduler must not directly perform lengthy AI processing inside its scheduling thread.

Instead, it should create durable investigation jobs, publish events and allow downstream workers to execute the processing asynchronously.

Additional production considerations:

- Distributed scheduler locking.
- Idempotent execution.
- Persistent job state.
- Retry and dead-letter handling.
- Circuit breakers.
- Data freshness validation.
- Graceful shutdown and recovery.

---

## 6. Agent Intelligence Layer

The intelligence layer combines deterministic analytics, Spring AI and Embabel.

### Signal Correlator

Responsible for detecting significant changes in economic indicators.

Examples:

- Inflation acceleration.
- Central bank policy changes.
- Bond yield movements.
- Currency volatility.
- Changes in employment data.

The correlator uses deterministic rules and statistical calculations to identify relevant developments.

### Rate Impact Agent

Investigates the possible implications of economic signals for financial products.

Example product categories:

- Residential mortgages.
- Savings accounts.
- Government bonds.
- Corporate lending.
- Consumer loans.
- Currency-related financial products.

It distinguishes between direct policy-rate effects, market funding costs, risk premiums and institution-specific pricing.

### Embabel Investigation Agent

Uses goal-oriented planning to investigate complex questions.

Example goal:

```text
Goal:
  InvestigatePotentialMortgageRateMovement

Required information:
  - Central bank policy rate
  - Government bond yields
  - Inflation trend
  - Money market indicators
  - Relevant economic announcements

Actions:
  - CollectEconomicIndicators
  - CompareInterestRateTrends
  - InvestigateMarketDevelopments
  - EvaluatePotentialRateImpact
  - GenerateEvidenceBasedAssessment

Result:
  StructuredMarketInvestigation
```

The agent should be able to select the necessary investigation steps based on the information already available.

### Briefing Service

Transforms structured investigations into investor-friendly communication.

A briefing includes:

- Executive summary.
- Important economic developments.
- Supporting indicators.
- Potential financial rate implications.
- Confidence and uncertainty.
- Source references.
- Data freshness.
- Further monitoring recommendations.

---

## 7. Event-Driven Architecture

Redpanda provides asynchronous communication between the platform's applications.

### Proposed event contracts

```text
economic.observation.collected
economic.observation.updated

market.signal.detected
market.signal.correlated

investigation.requested
investigation.started
investigation.completed
investigation.failed

rate.impact.assessed

briefing.generated
investor.notification.requested
investor.notification.sent
```

### Example event flow

```mermaid
sequenceDiagram
    participant S as Macro Scheduler
    participant M as MCP Servers
    participant R as Redpanda
    participant C as Signal Correlator
    participant A as AI Agent
    participant B as Briefing Service
    participant I as Investor

    S->>M: Invoke economic tools
    M-->>S: Structured observations
    S->>R: Publish observations
    R->>C: Economic observation event
    C->>R: Publish correlated signal
    R->>A: Investigation requested
    A->>A: Execute investigation plan
    A->>R: Publish impact assessment
    R->>B: Generate investor briefing
    B->>I: Deliver chat notification
```

Events should use versioned schemas and include correlation identifiers, timestamps, provenance and relevant data references.

---

## 8. Investor Chat Experience

The platform provides a conversational interface for interacting with market intelligence.

### Example interaction

**Investor:**

"What is happening with European interest rates, and how could it influence mortgage pricing?"

**RateRadar AI:**

"Several economic indicators are relevant to the European interest-rate environment.

My latest investigation identifies:

1. Inflation developments and ECB policy expectations.
2. German government bond yield movements.
3. EUR money market funding conditions.

These indicators provide context for potential changes in mortgage funding costs.

However, mortgage rates also depend on lender funding strategies, margins, competition and individual product characteristics.

Would you like a comparison of the ECB policy rate and the German 10-year government bond yield?"

### Additional capabilities

- Ask questions about current economic conditions.
- Compare central bank policies.
- Request country-specific market briefings.
- Explore historical economic trends.
- Investigate potential rate movements.
- Subscribe to selected market alerts.
- Request explanations of AI-generated assessments.

### Communication architecture

```text
Investor Browser
      |
      v
Command API
      |
      +-- REST endpoints
      |
      +-- WebSocket chat
      |
      +-- SSE notifications
      |
      v
Investor Conversation Service
      |
      v
Spring AI / Embabel
      |
      v
Market Intelligence Services
```

The conversational API should provide authenticated access and maintain conversation context without exposing sensitive investor information to external MCP providers.

---

## 9. Repository Structure

```text
RateRadar-AI/
│
├── apps/
│   ├── economic-mcp-server/
│   ├── market-simulator/
│   ├── macro-scheduler/
│   ├── signal-correlator/
│   ├── rate-impact-agent/
│   ├── investigation-agent/
│   ├── briefing-service/
│   └── command-api/
│
├── libs/
│   ├── event-contracts/
│   ├── observability-starter/
│   ├── mcp-common/
│   └── test-fixtures/
│
├── deploy/
│   ├── docker/
│   ├── helm/
│   └── kind/
│
├── terraform/
│   └── environments/
│       └── local/
│
├── docs/
│   ├── architecture/
│   ├── adr/
│   ├── security/
│   ├── mcp/
│   ├── agent-workflows/
│   └── runbooks/
│
├── monitoring/
│   └── grafana/
│
├── scripts/
│
├── docker-compose.yml
├── settings.gradle
├── build.gradle
├── gradle.properties
└── README.md
```

### Application responsibilities

| Application | Description |
|---|---|
| economic-mcp-server | Economic data MCP server |
| market-simulator | Synthetic economic and market events |
| macro-scheduler | Autonomous scheduled MCP Host |
| signal-correlator | Economic signal detection |
| rate-impact-agent | Financial rate impact analysis |
| investigation-agent | Embabel goal-oriented investigations |
| briefing-service | Investor briefing and notification generation |
| command-api | REST API and investor chat |

---

## 10. Infrastructure and Deployment

The platform should support a complete local development environment and a Kubernetes deployment.

### Local environment

```text
Docker Compose
  |
  +-- PostgreSQL
  |
  +-- Redpanda
  |
  +-- Ollama
  |
  +-- Economic MCP Server
  |
  +-- Macro Scheduler
  |
  +-- AI Agent Applications
  |
  +-- Command API
  |
  +-- Grafana / Prometheus / Loki / Tempo
```

### Kubernetes deployment

Helm charts provide deployable application components.

Terraform provisions the infrastructure and supporting services.

GitOps deployment can be implemented using FluxCD.

### LLM integration

```text
Spring AI Applications
        |
        v
   LiteLLM Gateway
        |
        +-- Ollama
        |
        +-- OpenAI
        |
        +-- Azure OpenAI
```

The local development environment should work without paid LLM services.

---

## 11. Observability

Operational transparency is essential for an autonomous AI system.

The platform uses OpenTelemetry and the LGTM observability stack.

### Metrics

```text
rateradar_mcp_requests_total
rateradar_mcp_request_duration
rateradar_mcp_server_status
rateradar_observations_collected_total
rateradar_observation_age_seconds
rateradar_signals_detected_total
rateradar_investigations_total
rateradar_investigation_duration
rateradar_agent_failures_total
rateradar_briefings_generated_total
```

### Monitoring dashboards

- MCP server availability.
- MCP tool invocation performance.
- Economic data freshness.
- Market signal detection.
- Agent investigation performance.
- LLM usage and latency.
- Redpanda consumer lag.
- Scheduled job execution.
- Notification delivery.

Distributed tracing should correlate scheduled jobs, MCP invocations, event processing and agent investigations.

---

## 12. Security and Financial Safeguards

The platform is designed for market intelligence and investor education.

Security principles:

- OAuth2 / OpenID Connect authentication.
- Role-based authorization.
- Secure external API credentials.
- Kubernetes secret management.
- MCP server allowlisting.
- Input validation and tool authorization.
- Protection against prompt injection.
- Audit logging.
- No unrestricted external tool execution.

Financial safeguards:

1. Every observation must retain its original source and timestamp.
2. AI-generated conclusions must be traceable to supporting evidence.
3. Stale or incomplete information must be identified.
4. Deterministic calculations must be separated from LLM interpretation.
5. Uncertainty and alternative explanations must be presented.
6. Hypothetical scenarios must not be represented as forecasts.
7. The platform must not execute investment transactions.
8. Investor-specific recommendations are outside the project's scope.

---

## 13. Testing Strategy

Testing is organized at several levels.

| Level | Technologies |
|---|---|
| Unit tests | JUnit 5 / Mockito |
| Integration tests | Spring Boot Test |
| MCP contract tests | MCP client/server integration |
| Event tests | Redpanda / Testcontainers |
| Persistence tests | PostgreSQL / Testcontainers |
| Agent tests | Deterministic fixtures and evaluation datasets |
| API tests | REST Assured / MockMvc |
| End-to-end tests | Docker Compose / Kubernetes |
| Resilience tests | Failure simulation and recovery tests |

External economic providers should be replaceable with deterministic fixtures for repeatable tests.

LLM-dependent tests should distinguish structural correctness from subjective answer quality.

---

## 14. Development Roadmap

### Phase 1 — Foundation

- Multi-project Gradle setup.
- Spring Boot application modules.
- Docker Compose environment.
- PostgreSQL and Redpanda.
- Shared event contracts.
- Observability starter.

### Phase 2 — MCP Integration

- Implement Economic MCP Server.
- Connect Spring AI MCP Client.
- Implement external provider adapters.
- Add MCP tool discovery and invocation.
- Implement market simulator.

### Phase 3 — Autonomous Monitoring

- Implement Macro Scheduler.
- Add recurring monitoring jobs.
- Publish economic observations.
- Add deduplication and retry handling.
- Implement data freshness tracking.

### Phase 4 — Agentic Intelligence

- Implement Signal Correlator.
- Implement Rate Impact Agent.
- Add Embabel GOAP workflows.
- Generate structured investigation results.
- Add evidence and confidence assessment.

### Phase 5 — Investor Experience

- Implement Command API.
- Add conversational AI.
- Add WebSocket/SSE.
- Generate daily briefings.
- Add configurable investor notifications.

### Phase 6 — Cloud Native

- Docker images.
- Kubernetes manifests.
- Helm charts.
- Terraform local environment.
- Optional LiteLLM gateway.
- GitHub Actions CI/CD.

### Phase 7 — Production Readiness

- Security hardening.
- Resilience and chaos testing.
- Performance testing.
- Operational dashboards.
- Runbooks and architecture decision records.

---

## 15. Getting Started

### Prerequisites

- Java 25
- Gradle
- Docker Desktop
- Kubernetes (optional for initial development)
- Git

### Clone

```bash
git clone https://github.com/agilesolutions/RateRadar-AI.git

cd RateRadar-AI
```

### Start infrastructure

```bash
docker compose up -d
```

### Build

```bash
./gradlew clean build
```

### Run applications

```bash
./gradlew :apps:economic-mcp-server:bootRun

./gradlew :apps:macro-scheduler:bootRun

./gradlew :apps:command-api:bootRun
```

Application configuration, provider credentials and individual startup profiles will be documented as the modules are implemented.

---

## 16. Project Vision

RateRadar AI demonstrates a practical evolution from conventional Spring Boot microservices towards autonomous, event-driven, MCP-enabled agentic applications.

It brings together:

- Spring AI MCP for external knowledge and tool integration.
- Embabel for goal-oriented AI orchestration.
- Spring Scheduling for autonomous continuous monitoring.
- Redpanda for event-driven communication.
- Modern Java engineering and cloud-native deployment.
- Conversational AI for human interaction.

The result is an always-on financial market intelligence platform capable of collecting information, identifying economic developments, investigating their implications and communicating the results to investors.

**Collect. Correlate. Investigate. Explain.**

---

### Disclaimer

RateRadar AI is an educational software engineering project for financial market intelligence and research. Its output is informational, may be incomplete or inaccurate, and is not financial, investment, legal or tax advice. It does not provide guaranteed forecasts or execute financial transactions. Always independently verify financial information against authoritative sources.