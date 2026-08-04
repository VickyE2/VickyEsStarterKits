package org.vicky.starterkits.platform;

import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.vicky.core.starterkits.platform.player.PlatformPlayer;
import org.vicky.core.starterkits.platform.server.PlatformServer;

import java.util.List;

public class NeoForgeServer implements PlatformServer {
    private MinecraftServer delegate = ServerLifecycleHooks.getCurrentServer();

    public NeoForgeServer(MinecraftServer server) {
        delegate = server;
    }

    public NeoForgeServer() {
    }

    @Override
    public List<PlatformPlayer> getPlayers() {
        return delegate.getPlayerList().getPlayers().stream().map(NeoForgePlayer::new)
                .map(PlatformPlayer::cast).toList();
    }

    @Override
    public void executeOnServer(Runnable runnable) {
        delegate.execute(runnable);
    }
}
