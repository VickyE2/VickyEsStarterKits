package org.vicky.core.starterkits.platform.item;

import org.vicky.core.starterkits.platform.player.PlatformPlayer;

public interface ItemAction {
    void execute(
            PlatformPlayer player,
            InteractionContext context
    );

}