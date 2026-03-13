package com.leaguevault.application.bus;

public interface QueryHandler<Q extends Query<R>, R> {
    R handle(Q query);
}