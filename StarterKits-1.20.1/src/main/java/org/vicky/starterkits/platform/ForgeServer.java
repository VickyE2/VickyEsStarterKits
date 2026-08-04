package org.vicky.starterkits.platform;

import net.minecraft.server.MinecraftServer;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.vicky.core.starterkits.platform.player.PlatformPlayer;
import org.vicky.core.starterkits.platform.server.PlatformServer;

import java.util.List;

public class ForgeServer implements PlatformServer {
    private MinecraftServer delegate = ServerLifecycleHooks.getCurrentServer();

    public ForgeServer(MinecraftServer server) {
        delegate = server;
    }

    public ForgeServer() {
    }

    @Override
    public List<PlatformPlayer> getPlayers() {
        return delegate.getPlayerList().getPlayers().stream().map(ForgePlayer::new)
                .map(PlatformPlayer::cast).toList();
    }

    @Override
    public void executeOnServer(Runnable runnable) {
        delegate.execute(runnable);
    }
}
