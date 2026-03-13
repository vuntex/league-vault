package com.leaguevault.application.bus;

public interface CommandHandler<C extends Command<R>, R> {
    R handle(C command);
}