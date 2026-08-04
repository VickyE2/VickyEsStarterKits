package org.vicky.core.starterkits.logic.command;

import net.kyori.adventure.text.Component;
import org.vicky.core.starterkits.platform.player.PlatformPlayer;

public interface PlatformCommandSource {

    PlatformPlayer player();

    boolean isPlayer();

    boolean hasPermission(int level);

    void sendSuccess(Component message);

    void sendFailure(Component message);
}