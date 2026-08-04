package org.vicky.core.starterkits.logic.command;

public interface PlatformCommandDispatcher<P> {
    <S extends P, T extends PlatformArgumentBuilder<S, T>> void register(PlatformArgumentBuilder<S, T> builder);
}
