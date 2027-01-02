# The 15-Factor App Methodology

The **15-Factor App** is a set of practices for designing, building, releasing, and operating applications in cloud environments. This guide follows the *Beyond the Twelve-Factor App* model associated with Kevin Hoffman. It revises the original Twelve-Factor guidance and gives added attention to APIs, telemetry, and authentication/authorization. These are principles to guide design, not a strict compliance checklist.

References: [IBM's overview of the 15 factors](https://developer.ibm.com/articles/15-factor-applications/) · [The original Twelve-Factor App](https://12factor.net/)

## The factors at a glance

The factors are grouped below to make them easier to study. The group names are learning aids; the numbered factor names follow the 15-factor model.

## 1–5: Build and organize

![Factors 1–5: build and organize](resources/03-15-factor-Methodolgy/1-15.png)

### 1. One codebase, one application

Keep an application's source in version control and give it a clear responsibility. In a microservice system, Accounts and Loans can be separate applications with separate deployable artifacts.

### 2. API first

Design and document the API contract early. Teams can agree on routes, request formats, and responses before they depend on one another's implementation. OpenAPI is one way to describe a REST API.

### 3. Dependency management

Declare dependencies explicitly and use a repeatable way to resolve them. For a Java application, Maven dependencies are listed in `pom.xml`.

### 4. Design, build, release, and run

Treat these as separate stages: design the change, build an artifact, combine it with release-specific configuration, then run it. The same built image can be promoted through environments while configuration changes by environment.

### 5. Configuration, credentials, and code

Keep environment-specific settings and secrets out of source code and container images. Provide them securely at runtime. For example, database URLs may vary by environment, and passwords should come from a secret store rather than Git.

## 6–10: Operate and connect

![Factors 6–10: operate and connect](resources/03-15-factor-Methodolgy/2-15.png)

### 6. Logs

The application emits useful log events; the platform collects, stores, and searches them. Containerized applications commonly write logs to standard output and standard error.

### 7. Disposability

Processes should start quickly and shut down gracefully. On shutdown, a service should stop accepting new work, finish or safely release in-flight work, and exit.

### 8. Backing services

Treat databases, queues, caches, object storage, and similar dependencies as attached resources. Configure the connection so a resource can be replaced without rewriting core application logic.

### 9. Environment parity

Keep development, test, and production as similar as practical. Container images help keep runtime dependencies consistent, while environment-specific settings are supplied separately.

### 10. Administrative processes

Run one-off work, such as database migrations or data maintenance, as controlled tasks using the same application code and configuration as the service.

## 11–15: Scale, observe, and secure

![Factors 11–15: scale, observe, and secure](resources/03-15-factor-Methodolgy/3-15.png)

### 11. Port binding

The application exposes its service on a port. For example, an Accounts service can listen on port `8080`; Docker can publish that container port to a host port for local access.

### 12. Stateless processes

Do not rely on one instance's memory or local filesystem for durable, shared data. Store persistent state in a database or another backing service so requests can be handled by different instances.

### 13. Concurrency

Handle more demand by adding service instances when appropriate. Multiple instances can share work behind a load balancer. This works best when processes are stateless.

### 14. Telemetry

Collect information about the running application: metrics, traces, and health signals. Logs tell you about events; metrics can show rates and latency; traces help follow a request through multiple services. OpenTelemetry is a common instrumentation standard.

### 15. Authentication and authorization

Authentication verifies who or what is making a request. Authorization checks whether that identity can perform the requested action. Security should be part of the service design, not added only after deployment.

## Applying the ideas to our microservices

For the Accounts, Loans, and Cards services:

1. Keep each service's code and dependencies versioned and reproducible.
2. Define the APIs that other services and clients will use.
3. Build a versioned image, then provide ports, service URLs, and secrets through deployment configuration.
4. Use Compose locally to run the services together; use an orchestrator for larger deployments.
5. Store durable data in backing services rather than inside a container's writable layer.
6. Emit logs and expose health/metrics/tracing information for operations.
7. Verify identity and permissions at API boundaries and between services.

## How this relates to Docker

- A **Dockerfile, Buildpacks, or Jib** creates an image artifact (factors 3–5).
- A **container** runs that artifact (factor 4).
- **Compose** describes local services, ports, and networks (factors 8 and 11).
- Running multiple containers illustrates concurrency (factor 13).
- Container logs are a starting point for logs and telemetry (factors 6 and 14).

Docker alone does not make an application cloud-native. The application and its operating practices also need to handle configuration, state, resilience, observability, and security.

## Memory aid

**Build and organize → Operate and connect → Scale, observe, and secure.**

In short: package consistently, configure safely, connect through clear APIs, keep durable state outside replaceable processes, scale deliberately, observe behavior, and secure access.
