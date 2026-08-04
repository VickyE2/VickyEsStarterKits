package org.vicky.core.starterkits.logic.command;

public interface ArgumentCreator<P> {
    <S extends P, T extends PlatformArgumentBuilder<S, T>> PlatformArgumentBuilder<S, T> literal(String name);
}
