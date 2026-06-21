# OTel Basics for Java Developers

Companion repo for the Medium article **"OpenTelemetry in 30 Minutes: What Traces, Spans, and the Collector Concept Actually Mean"** *(link to follow on publication)*.

Goal: make a single HTTP request visible as a trace in Jaeger – across three endpoints that show automatic instrumentation, a manual child span, and an error span.

## Prerequisites

- Java 21
- Maven
- Docker + Docker Compose

## Getting started

### 1. Start Jaeger + the OTel Collector

```bash
docker compose up -d
```

Check the collector log (should start without errors):
```bash
docker compose logs otel-collector
```

### 2. Start the Spring Boot app

```bash
mvn spring-boot:run
```

### 3. Generate some requests

```bash
# Simple request – automatic span
curl http://localhost:8080/hello?name=Michael

# Manual child span with attributes
curl http://localhost:8080/process?input=helloworld

# Error span (ERROR status in Jaeger)
curl http://localhost:8080/fail
```

### 4. Open the Jaeger UI

http://localhost:16686

- Select service: `otel-demo`
- Click "Find Traces"
- Expand a trace → inspect the spans

## What you'll see (and why it matters)

| What | Meaning |
|---|---|
| Root span `GET /hello` | Created automatically by Spring + Micrometer |
| Child span `internal.processing` | Created manually – this is the template for later `gen_ai.*` spans |
| `input.value`, `output.value` | Attributes on a span – the core concept for AI compliance logging |
| Error span at `/fail` | Red highlight in Jaeger, `recordException()` writes the stack trace |
| `trace_id` | Connects every span of a request – the basis of any audit trail |

## Architecture

```
[Spring Boot :8080]
      │ OTLP/HTTP
      ▼
[OTel Collector :4318]
      │ OTLP/gRPC
      ▼
[Jaeger :16686]
```

The collector here is a pure passthrough: it receives spans, batches them, and forwards them to Jaeger.

## More context

The full background – why traces, spans, and attributes are the foundation for every later AI observability setup – is covered in the Medium article that this repo accompanies.

## License

MIT – use the code however you like.

---

**Author:** Michael Seemann · [GitHub](https://github.com/mseemann) · [Medium](https://medium.com/@mseemann.io) · [LinkedIn](https://www.linkedin.com/in/michael-seemann-1478563bb/)
