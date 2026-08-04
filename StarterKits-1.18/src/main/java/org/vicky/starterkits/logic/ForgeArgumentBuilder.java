package org.vicky.starterkits.logic;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import org.vicky.core.starterkits.logic.command.PlatformArgumentBuilder;
import org.vicky.core.starterkits.logic.command.PlatformCommandSource;

import java.util.Objects;
import java.util.function.Function;

@SuppressWarnings("unchecked")
public record ForgeArgumentBuilder<S extends CommandSourceStack, T extends PlatformArgumentBuilder<S, T>>(
        LiteralArgumentBuilder<S> argumentBuilder)
        implements PlatformArgumentBuilder<S, T> {

    public ForgeArgumentBuilder(LiteralArgumentBuilder<S> argumentBuilder) {
        this.argumentBuilder = Objects.requireNonNull(argumentBuilder, "ArgumentBuilder cannot be null");
    }

    private T self() {
        return (T) this;
    }

    @Override
    public T then(PlatformArgumentBuilder<S, ?> argument) {
        if (argument instanceof ForgeArgumentBuilder<?, ?> forgeArg) {
            // Brigadier's .then() mutates the underlying builder in place
            this.argumentBuilder.then((ArgumentBuilder) forgeArg.argumentBuilder());
            return self();
        }
        throw new IllegalArgumentException("Expected ForgeArgumentBuilder, but got: " + argument.getClass().getName());
    }

    @Override
    public T executes(Function<PlatformCommandSource, Integer> command) {
        this.argumentBuilder.executes(context ->
                command.apply(new ForgeCommandContext<>(context))
        );
        return self();
    }

    @Override
    public T requires(Function<PlatformCommandSource, Boolean> requirement) {
        this.argumentBuilder.requires(source ->
                Boolean.TRUE.equals(requirement.apply(new ForgeCommandSourceStack(source)))
        );
        return self();
    }
}
