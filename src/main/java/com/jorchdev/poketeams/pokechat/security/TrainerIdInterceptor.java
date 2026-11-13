package com.jorchdev.poketeams.pokechat.security;

import com.jorchdev.poketeams.pokechat.exceptions.ForbiddenException;
import org.jspecify.annotations.NonNull;
import org.springframework.graphql.server.WebGraphQlInterceptor;
import org.springframework.graphql.server.WebGraphQlRequest;
import org.springframework.graphql.server.WebGraphQlResponse;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.Objects;
import java.util.UUID;

@Component
public class TrainerIdInterceptor implements WebGraphQlInterceptor {

    public static final String CONTEXT_KEY = "currentTrainerId";

    @Override
    public Mono<WebGraphQlResponse> intercept(@NonNull WebGraphQlRequest request, @NonNull Chain chain) {
        return ReactiveSecurityContextHolder.getContext()
                .map(SecurityContext::getAuthentication)
                .filter(auth -> auth instanceof JwtAuthenticationToken)
                .map(auth -> UUID.fromString(Objects.requireNonNull(((JwtAuthenticationToken) auth).getToken().getSubject())))
                .flatMap(trainerId -> {
                    request.configureExecutionInput((input, builder) ->
                            builder.graphQLContext(ctx -> ctx.put(CONTEXT_KEY, trainerId)).build());
                    return chain.next(request);
                })
                .switchIfEmpty(Mono.error(new ForbiddenException("Authorization Denied")));
    }
}