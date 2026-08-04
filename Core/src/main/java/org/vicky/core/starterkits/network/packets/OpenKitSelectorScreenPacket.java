package org.vicky.core.starterkits.network.packets;

import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.network.*;
import org.vicky.core.starterkits.platform.item.ScreenType;

public record OpenKitSelectorScreenPacket() implements NetworkPacket {
    public static final PacketType<OpenKitSelectorScreenPacket> TYPE = new PacketType<>(
            "open_selector_screen_packet",
            OpenKitSelectorScreenPacket.class,
            PacketDirection.SERVER_TO_CLIENT
    );

    public static final class Codec implements PacketCodec<OpenKitSelectorScreenPacket> {

        @Override
        public void encode(OpenKitSelectorScreenPacket pkt, PacketBuffer buf) {
        }

        @Override
        public OpenKitSelectorScreenPacket decode(PacketBuffer buf) {
            return new OpenKitSelectorScreenPacket();
        }
    }

    public static void handle(OpenKitSelectorScreenPacket pkt, PacketContext ctx) {
        ctx.execute(() -> PlatformStarterKits.getInstance().client().currentPlayer().ifPresent((player) -> {
            PlatformStarterKits.getInstance().environment().runOnClient(() -> PlatformStarterKits.getInstance().client().openScreen(ScreenType.KIT_SELECTION_SCREEN));
        }));
    }
}
