package com.school.gateway.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@Component
public class RequestLoggingFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // Generate unique request ID
        String requestId = UUID.randomUUID().toString();

        // Add request ID to response headers
        exchange.getResponse().getHeaders().add("X-Request-Id", requestId);

        // Log request details
        log.info("Request [{}] - Method: {}, Path: {}, Query: {}",
                requestId,
                exchange.getRequest().getMethod(),
                exchange.getRequest().getURI().getPath(),
                exchange.getRequest().getURI().getQuery()
        );

        long startTime = System.currentTimeMillis();

        // Continue processing and log response
        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            long duration = System.currentTimeMillis() - startTime;
            log.info("Response [{}] - Status: {}, Duration: {}ms",
                    requestId,
                    exchange.getResponse().getStatusCode(),
                    duration
            );
        }));
    }

    @Override
    public int getOrder() {
        // Execute first
        return -200;
    }
}