package org.vicky.core.starterkits.network;


import org.vicky.core.starterkits.network.packets.*;

import static org.vicky.core.starterkits.PlatformStarterKits.getInstance;

public final class StarterKitsNetworkRegistrar {

    private final PlatformNetwork INSTANCE;

    public StarterKitsNetworkRegistrar(
            PlatformNetwork network
    ) {
        this.INSTANCE = network;
    }

    public void init() {
        log("Registering KitListPacket");
        INSTANCE.register(KitListPacket.TYPE, new KitListPacket.Codec(), KitListPacket::handle);
        log("Registering ChooseKitPacket");
        INSTANCE.register(ChooseKitPacket.TYPE, new ChooseKitPacket.Codec(), ChooseKitPacket::handle);
        log("Registering RequestRandomKitPacket");
        INSTANCE.register(RequestRandomKitPacket.TYPE, new RequestRandomKitPacket.Codec(), RequestRandomKitPacket::handle);
        log("Registering CreateKitPacket");
        INSTANCE.register(CreateKitPacket.TYPE, new CreateKitPacket.Codec(), CreateKitPacket::handle);
        log("Registering SyncClaimedKitsPacket");
        INSTANCE.register(SyncClaimedKitsPacket.TYPE, new SyncClaimedKitsPacket.Codec(), SyncClaimedKitsPacket::handle);
        log("Registering SyncConfigPacket");
        INSTANCE.register(SyncConfigPacket.TYPE, new SyncConfigPacket.Codec(), SyncConfigPacket::handle);
        log("Registering OpenKitSelectorScreenPacket");
        INSTANCE.register(OpenKitSelectorScreenPacket.TYPE, new OpenKitSelectorScreenPacket.Codec(),
                OpenKitSelectorScreenPacket::handle);
        log("Registering RandomKitSelectionResultPacket");
        INSTANCE.register(RandomKitSelectionResultPacket.TYPE, new RandomKitSelectionResultPacket.Codec(),
                RandomKitSelectionResultPacket::handle);
        log("Registering AutoRollForUser");
        INSTANCE.register(AutoRollRequest.TYPE, new AutoRollRequest.Codec(), AutoRollRequest::handle);

        INSTANCE.build();
    }

    private void log(String msg) {
        getInstance().getLoggerFactory().create(getClass()).debug("[StarterKits::PacketHandler] " + msg);
    }
}