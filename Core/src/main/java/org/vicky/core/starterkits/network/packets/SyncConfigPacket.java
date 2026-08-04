package org.vicky.core.starterkits.network.packets;

import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.network.*;

import java.util.List;

public record SyncConfigPacket(
        String itemName,
        List<String> itemLore,
        int kitMaxUsages,
        boolean kitIsSelectable,
        boolean allowRollableKits,
        boolean autoRollOnRightClick,
        boolean allowInfiniteKits) implements NetworkPacket {

    public static final PacketType<SyncConfigPacket> TYPE = new PacketType<>(
            "sync_config_packet",
            SyncConfigPacket.class,
            PacketDirection.SERVER_TO_CLIENT
    );

    public static final class Codec implements PacketCodec<SyncConfigPacket> {

        @Override
        public void encode(SyncConfigPacket pkt, PacketBuffer buf) {
            buf.writeString(pkt.itemName);
            buf.writeVarInt(pkt.itemLore.size());
            pkt.itemLore.forEach(buf::writeString);
            buf.writeInt(pkt.kitMaxUsages);
            buf.writeBoolean(pkt.kitIsSelectable);
            buf.writeBoolean(pkt.allowRollableKits);
            buf.writeBoolean(pkt.autoRollOnRightClick);
            buf.writeBoolean(pkt.allowInfiniteKits);
        }

        @Override
        public SyncConfigPacket decode(PacketBuffer buf) {
            String itemName = buf.readString();
            int loreSize = buf.readVarInt();
            List<String> lore = new java.util.ArrayList<>();
            for (int i = 0; i < loreSize; i++) {
                lore.add(buf.readString());
            }
            int maxUsages = buf.readInt();
            boolean isSelectable = buf.readBoolean();
            boolean allowRollableKits = buf.readBoolean();
            boolean autoRollOnRightClick = buf.readBoolean();
            boolean allowInfiniteKits = buf.readBoolean();
            return new SyncConfigPacket(itemName, lore, maxUsages, isSelectable, allowRollableKits, autoRollOnRightClick, allowInfiniteKits);
        }
    }

    public SyncConfigPacket(String itemName, List<String> itemLore, int kitMaxUsages, boolean kitIsSelectable, boolean allowRollableKits, boolean autoRollOnRightClick, boolean allowInfiniteKits) {
        this.itemName = itemName;
        this.itemLore = itemLore;
        this.kitMaxUsages = kitMaxUsages;
        this.kitIsSelectable = kitIsSelectable;
        this.allowRollableKits = allowRollableKits;
        this.autoRollOnRightClick = autoRollOnRightClick;
        this.allowInfiniteKits = allowInfiniteKits;
    }

    public static void handle(SyncConfigPacket pkt, PacketContext ctx) {
        ctx.execute(() -> PlatformStarterKits.getInstance().environment().runOnClient(() -> {
            PlatformStarterKits.getInstance().client().getConfigHolder().kitSelectorItemName = pkt.itemName;
            PlatformStarterKits.getInstance().client().getConfigHolder().kitSelectorItemLore = pkt.itemLore;
            PlatformStarterKits.getInstance().client().getConfigHolder().kitMaxUsages = pkt.kitMaxUsages;
            PlatformStarterKits.getInstance().client().getConfigHolder().kitIsSelectable = pkt.kitIsSelectable;
            PlatformStarterKits.getInstance().client().getConfigHolder().allowRollableKits = pkt.allowRollableKits;
            PlatformStarterKits.getInstance().client().getConfigHolder().autoRollOnRightClick = pkt.autoRollOnRightClick;
            PlatformStarterKits.getInstance().client().getConfigHolder().allowInfiniteKits = pkt.allowInfiniteKits;
        }));
    }
}
