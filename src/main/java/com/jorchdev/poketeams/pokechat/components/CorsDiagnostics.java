package com.jorchdev.poketeams.pokechat.components;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.reactive.config.WebFluxConfigurer;

@Component
public class CorsDiagnostics implements ApplicationRunner {

    private static final Logger log =
            LoggerFactory.getLogger(CorsDiagnostics.class);

    private final ApplicationContext context;

    public CorsDiagnostics(ApplicationContext context) {
        this.context = context;
    }

    @Override
    public void run(ApplicationArguments args) {

        log.info("========== CORS DIAGNOSTICS ==========");

        context.getBeansOfType(CorsConfigurationSource.class)
                .forEach((name, bean) ->
                        log.info("CorsConfigurationSource: {} -> {}",
                                name, bean.getClass().getName()));

        context.getBeansOfType(CorsWebFilter.class)
                .forEach((name, bean) ->
                        log.info("CorsWebFilter: {} -> {}",
                                name, bean.getClass().getName()));

        context.getBeansOfType(WebFluxConfigurer.class)
                .forEach((name, bean) ->
                        log.info("WebFluxConfigurer: {} -> {}",
                                name, bean.getClass().getName()));

        log.info("=====================================");
    }
}