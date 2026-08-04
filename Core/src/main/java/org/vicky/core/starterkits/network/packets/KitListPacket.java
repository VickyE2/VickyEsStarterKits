package org.vicky.core.starterkits.network.packets;

import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.data.Kit;
import org.vicky.core.starterkits.network.*;
import org.vicky.core.starterkits.platform.item.data.SerializedItemStack;
import org.vicky.core.starterkits.platform.tags.ItemDataFormat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public record KitListPacket(List<Kit> kits) implements NetworkPacket {
    public static final PacketType<KitListPacket> TYPE = new PacketType<>(
            "kit_list_packet",
            KitListPacket.class,
            PacketDirection.SERVER_TO_CLIENT
    );

    public static final class Codec implements PacketCodec<KitListPacket> {

        @Override
        public void encode(KitListPacket pkt, PacketBuffer buf) {
            buf.writeInt(pkt.kits.size());
            for (Kit kit : pkt.kits) {
                buf.writeString(kit.name);
                buf.writeString(kit.description);
                buf.writeInt(kit.textColor);
                buf.writeInt(kit.descriptionColor);

                List<SerializedItemStack> items = kit.items != null ? kit.items : Collections.emptyList();
                buf.writeInt(items.size());
                for (SerializedItemStack item : items) {
                    writeItemToBuffer(item, buf);
                }

                List<Kit.KitSlotable> slotables = kit.slotables != null ? kit.slotables : Collections.emptyList();
                buf.writeInt(slotables.size());
                for (Kit.KitSlotable slotable : slotables) {
                    buf.writeString(slotable.slot != null ? slotable.slot : "offhand");
                    writeItemToBuffer(slotable.item, buf);
                }

                List<String> permissions = kit.requiredPermissions != null ? kit.requiredPermissions : Collections.emptyList();
                buf.writeInt(permissions.size());
                for (String perm : permissions) {
                    buf.writeString(perm != null ? perm : "");
                }
            }
        }

        private void writeItemToBuffer(SerializedItemStack item, PacketBuffer buf) {
            buf.writeString(item.item());
            buf.writeInt(item.count());
            buf.writeEnum(item.format());
            buf.writeString(item.payload());
            if (item.dataVersion() != null) {
                buf.writeBoolean(true);
                buf.writeInt(item.dataVersion());
            } else buf.writeBoolean(false);
        }

        private SerializedItemStack readItemFromBuffer(PacketBuffer buf) {
            return new SerializedItemStack(buf.readString(), buf.readInt(), buf.readEnum(ItemDataFormat.class), buf.readString(), buf.readBoolean() ? buf.readInt() : null);
        }

        @Override
        public KitListPacket decode(PacketBuffer buf) {
            int size = buf.readInt();
            List<Kit> kits = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                Kit kit = new Kit();
                kit.name = buf.readString();
                kit.description = buf.readString();
                kit.textColor = buf.readInt();
                kit.descriptionColor = buf.readInt();

                int itemCount = buf.readInt();
                kit.items = new ArrayList<>();
                for (int j = 0; j < itemCount; j++) {
                    kit.items.add(readItemFromBuffer(buf));
                }

                int slotableCount = buf.readInt();
                kit.slotables = new ArrayList<>();
                for (int j = 0; j < slotableCount; j++) {
                    Kit.KitSlotable item = new Kit.KitSlotable();
                    item.slot = buf.readString();
                    item.item = readItemFromBuffer(buf);
                    kit.slotables.add(item);
                }

                int permsCount = buf.readInt();
                kit.requiredPermissions = new ArrayList<>();
                for (int j = 0; j < permsCount; j++) {
                    String perm = buf.readString();
                    kit.requiredPermissions.add(perm);
                }

                kits.add(kit);
                PlatformStarterKits.getInstance().getLogger().info("Received kit: {}, textColor=0x{}", kit.name, String.format("%08X", kit.textColor));
            }
            return new KitListPacket(kits);
        }
    }

    public static void handle(KitListPacket msg, PacketContext ctx) {
        var kitsCopy = msg.kits != null ? msg.kits : new ArrayList<Kit>(); // <— local copy, now "safe"
        ctx.execute(() -> PlatformStarterKits.getInstance().environment().runOnClient(() -> {
            PlatformStarterKits.getInstance().client().getKitManager().clearKits();
            PlatformStarterKits.getInstance().client().getKitManager().acceptKits(kitsCopy);
        }));
    }

}
