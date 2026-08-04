package org.vicky.starterkits.logic;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.kyori.adventure.text.Component;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import org.vicky.core.starterkits.logic.command.PlatformCommandSource;
import org.vicky.core.starterkits.platform.player.PlatformPlayer;
import org.vicky.starterkits.platform.NeoForgeHacks;
import org.vicky.starterkits.platform.NeoForgePlayer;

public record NeoForgeCommandContext<S extends CommandSourceStack>(
        CommandContext<S> commandSource) implements PlatformCommandSource {

    @Override
    public PlatformPlayer player() {
        try {
            return new NeoForgePlayer(commandSource.getSource().getPlayerOrException());
        } catch (CommandSyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean isPlayer() {
        return commandSource.getSource().getEntity() instanceof ServerPlayer player;
    }

    @Override
    public boolean hasPermission(int level) {
        return commandSource.getSource().hasPermission(level);
    }

    @Override
    public void sendSuccess(Component message) {
        commandSource.getSource().sendSuccess(() -> NeoForgeHacks.component(message), true);
    }

    @Override
    public void sendFailure(Component message) {
        commandSource.getSource().sendFailure(NeoForgeHacks.component(message));
    }
}
