package org.vicky.core.starterkits.network.target;

import org.vicky.core.starterkits.platform.player.PlatformPlayer;

public final class PlayerTarget
        implements PacketTarget {

    private final PlatformPlayer player;

    public PlayerTarget(PlatformPlayer player) {
        this.player = player;
    }

    public PlatformPlayer getPlayer() {
        return player;
    }
}