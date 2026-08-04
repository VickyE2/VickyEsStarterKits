package org.vicky.starterkits.logic;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.vicky.core.starterkits.logic.command.ArgumentCreator;
import org.vicky.core.starterkits.logic.command.PlatformArgumentBuilder;

public class NeoForgeArgumentCreator implements ArgumentCreator<CommandSourceStack> {

    @Override
    @SuppressWarnings("unchecked")
    public <S extends CommandSourceStack, T extends PlatformArgumentBuilder<S, T>> PlatformArgumentBuilder<S, T> literal(String name) {
        return new NeoForgeArgumentBuilder<S, T>((LiteralArgumentBuilder<S>) Commands.literal(name));
    }
}
