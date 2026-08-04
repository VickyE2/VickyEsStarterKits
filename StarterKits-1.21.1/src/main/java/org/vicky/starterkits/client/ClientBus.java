package org.vicky.starterkits.client;

import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import org.vicky.starterkits.platform.NeoForgeClient;

import static org.vicky.core.starterkits.PlatformStarterKits.MOD_ID;

@EventBusSubscriber(value = Dist.CLIENT, modid = MOD_ID)
public class ClientBus {
    @SubscribeEvent
    public static void onClientLeaves(ClientPlayerNetworkEvent.LoggingOut event) {
        LogUtils.getLogger().info("Client disconnected, clearing kits...");
        NeoForgeClient.INSTANCE.getKitManager().clearKits();
        NeoForgeClient.INSTANCE.getClaimedKitsManager().clear();
    }
}