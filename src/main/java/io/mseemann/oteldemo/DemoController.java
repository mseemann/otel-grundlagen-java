package io.mseemann.oteldemo;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DemoController {

    private static final Logger log = LoggerFactory.getLogger(DemoController.class);

    // Inject the OpenTelemetry instance from Spring – GlobalOpenTelemetry is a no-op in Spring Boot
    private final Tracer tracer;

    public DemoController(OpenTelemetry openTelemetry) {
        this.tracer = openTelemetry.getTracer("otel-demo");
    }

    // -------------------------------------------------------------------
    // Endpoint 1: Automatically instrumented
    // Spring + Micrometer create a span here without any extra code.
    // Visible in Jaeger as "GET /hello"
    // -------------------------------------------------------------------
    @GetMapping("/hello")
    public String hello(@RequestParam(defaultValue = "World") String name) {
        log.info("hello called with name={}", name);
        return "Hello, " + name + "!";
    }

    // -------------------------------------------------------------------
    // Endpoint 2: Manual span
    // Shows how to create your own child span with attributes.
    // Useful groundwork for setting gen_ai.* attributes manually later on.
    // -------------------------------------------------------------------
    @GetMapping("/process")
    public String process(@RequestParam(defaultValue = "test-input") String input) {
        // tracer is provided via constructor injection

        // Child span: simulates some internal processing logic
        Span processingSpan = tracer.spanBuilder("internal.processing")
                .setAttribute("input.value", input)
                .setAttribute("input.length", input.length())
                .startSpan();

        try (var scope = processingSpan.makeCurrent()) {
            log.info("Processing input: {}", input);

            // Simulate some work
            String result = input.toUpperCase() + "_PROCESSED";

            // Set an attribute after the fact (as you would with an LLM response)
            processingSpan.setAttribute("output.value", result);

            return result;

        } catch (Exception e) {
            processingSpan.recordException(e);
            throw e;
        } finally {
            processingSpan.end();
        }
    }

    // -------------------------------------------------------------------
    // Endpoint 3: Simulated failure
    // Shows what an error span looks like in Jaeger.
    // -------------------------------------------------------------------
    @GetMapping("/fail")
    public String fail() {
        // tracer is provided via constructor injection
        Span span = tracer.spanBuilder("intentional.failure").startSpan();

        try (var scope = span.makeCurrent()) {
            throw new RuntimeException("Demonstration error – check out the span in Jaeger");
        } catch (Exception e) {
            span.recordException(e);
            span.setStatus(io.opentelemetry.api.trace.StatusCode.ERROR, e.getMessage());
            throw e;
        } finally {
            span.end();
        }
    }
}
