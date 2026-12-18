# ADR-0001: Gradle multi-project build

- Status: Accepted
- Decision: Use a Gradle multi-project build with a centralized version catalogue.
- Rationale: Keep independently deployable applications and shared libraries in one repository while centralizing dependency and plugin versions.
- Consequences: Module boundaries must remain explicit; application modules must not depend on one another directly.
