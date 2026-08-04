package org.vicky.core.starterkits.network.packets;

import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.network.*;

import java.util.ArrayList;
import java.util.List;

public record SyncClaimedKitsPacket(List<String> claimedKits) implements NetworkPacket {
    public static final PacketType<SyncClaimedKitsPacket> TYPE = new PacketType<>(
            "sync_claimed_kits_packet",
            SyncClaimedKitsPacket.class,
            PacketDirection.SERVER_TO_CLIENT
    );

    public static final class Codec implements PacketCodec<SyncClaimedKitsPacket> {

        @Override
        public void encode(SyncClaimedKitsPacket msg, PacketBuffer buf) {
            buf.writeInt(msg.claimedKits.size());
            for (String name : msg.claimedKits) {
                buf.writeString(name);
            }
        }

        @Override
        public SyncClaimedKitsPacket decode(PacketBuffer buf) {
            int size = buf.readInt();
            List<String> claimed = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                claimed.add(buf.readString());
            }
            return new SyncClaimedKitsPacket(claimed);
        }
    }

    public static void handle(SyncClaimedKitsPacket msg, PacketContext ctx) {
        ctx.execute(() -> PlatformStarterKits.getInstance().environment().runOnClient(() -> {
            PlatformStarterKits.getInstance().client().getClaimedKitsManager().updateClaimed(msg.claimedKits);
        }));
    }
}
