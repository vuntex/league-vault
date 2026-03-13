package com.leaguevault.application.bus;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.core.GenericTypeResolver;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Zentraler QueryBus – analog zum CommandBus, aber für lesende Operationen.
 *
 * Usage im Controller:
 *   queryBus.dispatch(new GetAccountsByUserQuery(...))
 */
@Slf4j
@Component
public class QueryBus {

    private final Map<Class<?>, QueryHandler<?, ?>> handlers = new HashMap<>();

    @SuppressWarnings("unchecked")
    public QueryBus(ApplicationContext context) {
        context.getBeansOfType(QueryHandler.class).values().forEach(handler -> {
            Class<?>[] typeArgs = GenericTypeResolver.resolveTypeArguments(
                    handler.getClass(), QueryHandler.class
            );
            if (typeArgs != null && typeArgs.length > 0) {
                handlers.put(typeArgs[0], handler);
                log.debug("QueryBus: Registered handler {} for query {}",
                        handler.getClass().getSimpleName(), typeArgs[0].getSimpleName());
            }
        });
    }

    @SuppressWarnings("unchecked")
    public <R> R dispatch(Query<R> query) {
        QueryHandler<Query<R>, R> handler =
                (QueryHandler<Query<R>, R>) handlers.get(query.getClass());

        if (handler == null) {
            throw new IllegalStateException(
                    "Kein QueryHandler gefunden für: " + query.getClass().getSimpleName()
            );
        }

        log.debug("QueryBus: Dispatching {}", query.getClass().getSimpleName());
        return handler.handle(query);
    }
}