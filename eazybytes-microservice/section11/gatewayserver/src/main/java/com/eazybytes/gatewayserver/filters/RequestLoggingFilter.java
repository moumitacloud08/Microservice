package com.eazybytes.gatewayserver.filters;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Order(1)
@Component
public class RequestLoggingFilter implements GlobalFilter {

    private static final Logger logger = LoggerFactory.getLogger(RequestLoggingFilter.class);

    /**
     *
     * @param exchange [ServerWebExchange contains information about the HTTP request and response]
     * @param chain [Represents the remaining filters and the actual routing process.]
     * @return
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        //This captures the current time in milliseconds.
        long startTimeMillis = System.currentTimeMillis();

        //Log incoming request
        logger.info("Routing request {} {}", exchange.getRequest().getMethod(), exchange.getRequest().getURI());

        // return chain.filter(exchange) : This tells the gateway to continue processing the request.Notice that it returns a Mono<Void>.The important thing is that this is asynchronous. The method doesn't necessarily wait for the request to finish before moving to the next line of code.Instead, we attach a callback to execute when the reactive operation terminates.
        //doFinally() is a Reactor operator. It executes a callback when the Mono terminates.

        return chain.filter(exchange).doFinally(signalType -> {
            long durationMillis = System.currentTimeMillis() - startTimeMillis;
            logger.info("Completed request {} {} with status {} in {} ms", exchange.getRequest().getMethod(),
                    exchange.getRequest().getURI(), exchange.getResponse().getStatusCode(), durationMillis);
        });
    }
}

/*
 * Mono<Void> represents an asynchronous operation without a return value.
 * chain.filter(exchange) continues the gateway filter chain.
 * doFinally() executes when the reactive sequence completes, errors, or is cancelled.
 */


