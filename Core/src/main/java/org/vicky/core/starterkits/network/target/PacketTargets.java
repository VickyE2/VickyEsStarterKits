package org.vicky.core.starterkits.network.target;

import org.vicky.core.starterkits.platform.player.PlatformPlayer;

public final class PacketTargets {

    public static PacketTarget player(
            PlatformPlayer player
    ) {
        return new PlayerTarget(player);
    }
}