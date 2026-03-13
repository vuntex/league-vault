package com.leaguevault.application.bus;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.core.GenericTypeResolver;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Zentraler CommandBus – findet automatisch den passenden Handler
 * via Spring ApplicationContext und Generic Type Resolution.
 *
 * Usage im Controller:
 *   commandBus.dispatch(new CreateAccountCommand(...))
 */
@Slf4j
@Component
public class CommandBus {

    private final Map<Class<?>, CommandHandler<?, ?>> handlers = new HashMap<>();

    @SuppressWarnings("unchecked")
    public CommandBus(ApplicationContext context) {
        context.getBeansOfType(CommandHandler.class).values().forEach(handler -> {
            Class<?>[] typeArgs = GenericTypeResolver.resolveTypeArguments(
                    handler.getClass(), CommandHandler.class
            );
            if (typeArgs != null && typeArgs.length > 0) {
                handlers.put(typeArgs[0], handler);
                log.debug("CommandBus: Registered handler {} for command {}",
                        handler.getClass().getSimpleName(), typeArgs[0].getSimpleName());
            }
        });
    }

    @SuppressWarnings("unchecked")
    public <R> R dispatch(Command<R> command) {
        CommandHandler<Command<R>, R> handler =
                (CommandHandler<Command<R>, R>) handlers.get(command.getClass());

        if (handler == null) {
            throw new IllegalStateException(
                    "Kein CommandHandler gefunden für: " + command.getClass().getSimpleName()
            );
        }

        log.debug("CommandBus: Dispatching {}", command.getClass().getSimpleName());
        return handler.handle(command);
    }
}
