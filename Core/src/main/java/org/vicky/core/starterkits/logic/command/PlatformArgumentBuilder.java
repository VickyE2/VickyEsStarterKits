package org.vicky.core.starterkits.logic.command;

import java.util.function.Function;

public interface PlatformArgumentBuilder<S, T extends PlatformArgumentBuilder<S, T>> {

    T then(final PlatformArgumentBuilder<S, ?> argument);

    T executes(final Function<PlatformCommandSource, Integer> command);

    T requires(final Function<PlatformCommandSource, Boolean> requirement);
}