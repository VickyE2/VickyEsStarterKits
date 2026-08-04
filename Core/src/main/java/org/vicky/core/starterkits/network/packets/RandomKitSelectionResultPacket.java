package org.vicky.core.starterkits.network.packets;

import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.network.*;

public record RandomKitSelectionResultPacket(String kitName, int rollsLeft) implements NetworkPacket {
    public static final PacketType<RandomKitSelectionResultPacket> TYPE = new PacketType<>(
            "random_selection_result_packet",
            RandomKitSelectionResultPacket.class,
            PacketDirection.SERVER_TO_CLIENT
    );

    public static final class Codec implements PacketCodec<RandomKitSelectionResultPacket> {

        @Override
        public void encode(RandomKitSelectionResultPacket pkt, PacketBuffer buf) {
            buf.writeString(pkt.kitName);
            buf.writeInt(pkt.rollsLeft);
        }

        @Override
        public RandomKitSelectionResultPacket decode(PacketBuffer buf) {
            return new RandomKitSelectionResultPacket(buf.readString(), buf.readInt());
        }
    }

    public static void handle(RandomKitSelectionResultPacket pkt, PacketContext ctx) {
        ctx.execute(() -> PlatformStarterKits.getInstance().environment().runOnClient(() -> PlatformStarterKits.getInstance().client().openRandomKitConfirmation(pkt.kitName, pkt.rollsLeft)));
    }
}
