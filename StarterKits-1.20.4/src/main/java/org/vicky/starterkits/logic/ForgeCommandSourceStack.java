package org.vicky.starterkits.logic;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.kyori.adventure.text.Component;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import org.vicky.core.starterkits.logic.command.PlatformCommandSource;
import org.vicky.core.starterkits.platform.player.PlatformPlayer;
import org.vicky.starterkits.platform.ForgeHacks;
import org.vicky.starterkits.platform.ForgePlayer;

public record ForgeCommandSourceStack(CommandSourceStack commandSource) implements PlatformCommandSource {

    @Override
    public PlatformPlayer player() {
        try {
            return new ForgePlayer(commandSource.getPlayerOrException());
        } catch (CommandSyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean isPlayer() {
        return commandSource.getEntity() instanceof ServerPlayer player;
    }

    @Override
    public boolean hasPermission(int level) {
        return commandSource.hasPermission(level);
    }

    @Override
    public void sendSuccess(Component message) {
        commandSource.sendSuccess(() -> ForgeHacks.component(message), true);
    }

    @Override
    public void sendFailure(Component message) {
        commandSource.sendFailure(ForgeHacks.component(message));
    }
}
