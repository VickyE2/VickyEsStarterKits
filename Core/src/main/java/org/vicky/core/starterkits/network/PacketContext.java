package org.vicky.core.starterkits.network;

import org.vicky.core.starterkits.platform.player.PlatformPlayer;

import java.util.Optional;

public interface PacketContext {

    PacketDirection direction();

    Optional<PlatformPlayer> sender();

    void execute(Runnable task);
}