package org.vicky.starterkits.logic;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import org.vicky.core.starterkits.logic.command.PlatformArgumentBuilder;
import org.vicky.core.starterkits.logic.command.PlatformCommandDispatcher;

public record NeoForgeCommandDispatcher(
        CommandDispatcher<CommandSourceStack> dispatcher) implements PlatformCommandDispatcher<CommandSourceStack> {

    @Override
    @SuppressWarnings("unchecked")
    public <S extends CommandSourceStack, T extends PlatformArgumentBuilder<S, T>> void register(PlatformArgumentBuilder<S, T> builder) {
        if (builder instanceof NeoForgeArgumentBuilder<S, T> indent)
            dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>) indent.argumentBuilder());
    }
}
