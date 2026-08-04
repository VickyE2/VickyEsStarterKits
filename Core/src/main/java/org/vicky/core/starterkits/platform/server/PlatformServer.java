package org.vicky.core.starterkits.platform.server;

import org.vicky.core.starterkits.platform.player.PlatformPlayer;

import java.util.List;

public interface PlatformServer {

    List<PlatformPlayer> getPlayers();

    void executeOnServer(Runnable runnable);
}