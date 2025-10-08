package com.example.otelmicroservice.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import io.opentelemetry.api.metrics.LongCounter;
import io.opentelemetry.api.metrics.Meter;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;

@Service
public class HelloService {

    private static final Logger logger = LoggerFactory.getLogger(HelloService.class);

    private final Tracer tracer;
    private final LongCounter requestCounter;

    public HelloService(Tracer tracer, Meter meter) {
        this.tracer = tracer;
        this.requestCounter = meter.counterBuilder("hello_requests_total")
                .setDescription("Counts total hello requests")
                .build();
    }

    public String getHelloMessage(String name) {
        Span span = tracer.spanBuilder("getHelloMessage").startSpan();
        try {
            span.setAttribute("name", name);
            span.addEvent("Processing hello message");

            requestCounter.add(1);

            String message = "Hello, " + name + " 👋";
            logger.info("Hello generated for user={} message=\"{}\"", name, message);

            span.addEvent("Message created");
            return message;
        } finally {
            span.end();
        }
    }
}
