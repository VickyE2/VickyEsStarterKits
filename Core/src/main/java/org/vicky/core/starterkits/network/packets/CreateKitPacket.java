package org.vicky.core.starterkits.network.packets;

import org.jetbrains.annotations.Nullable;
import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.client.ComponentUtil;
import org.vicky.core.starterkits.data.Kit;
import org.vicky.core.starterkits.data.KitDataManager;
import org.vicky.core.starterkits.network.*;
import org.vicky.core.starterkits.platform.Logger;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;
import org.vicky.core.starterkits.platform.item.data.SerializedItemStack;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.vicky.core.starterkits.data.KitDataManager.saveKitToDisk;
import static org.vicky.core.starterkits.data.KitDeserializer.parseHexColor;

public record CreateKitPacket(String kitName, @Nullable String description, List<PlatformItemStack> kitItems,
                              Map<PlatformItemStack, String> slotables, List<String> perms, String texColor,
                              String descriptionColor, int weight) implements NetworkPacket {
    public static final PacketType<CreateKitPacket> TYPE = new PacketType<>(
            "create_kit_packet",
            CreateKitPacket.class,
            PacketDirection.CLIENT_TO_SERVER
    );
    private static final Logger LOGGER = PlatformStarterKits.getInstance().getLoggerFactory().create(CreateKitPacket.class);

    public static final class Codec implements PacketCodec<CreateKitPacket> {

        @Override
        public void encode(CreateKitPacket pkt, PacketBuffer buf) {
            buf.writeString(pkt.kitName);
            buf.writeString(pkt.description != null ? pkt.description : "");
            if (pkt.texColor != null && !pkt.texColor.isEmpty()) {
                buf.writeString(pkt.texColor);
            } else {
                buf.writeString("#FFFFFF");
            }
            if (pkt.descriptionColor != null && !pkt.descriptionColor.isEmpty()) {
                buf.writeString(pkt.descriptionColor);
            } else {
                buf.writeString("#FFFFFF");
            }
            buf.writeInt(pkt.weight);
            buf.writeInt(pkt.kitItems.size());
            for (PlatformItemStack stack : pkt.kitItems) {
                buf.writeItem(stack);
                LOGGER.debug("Serialised item stack: {}: {}", stack.toString(), stack.data());
            }
            buf.writeInt(pkt.slotables.size());
            for (var stack : pkt.slotables.entrySet()) {
                buf.writeItem(stack.getKey());
                buf.writeString(stack.getValue());
            }
            buf.writeInt(pkt.perms.size());
            for (String stack : pkt.perms) {
                buf.writeString(stack);
            }
        }

        @Override
        public CreateKitPacket decode(PacketBuffer buf) {
            String name = buf.readString();
            String desc = buf.readString();
            if (desc.isEmpty()) desc = "";
            String textColor = buf.readString();
            String descColor = buf.readString();
            int weight = buf.readInt();
            int size = buf.readInt();
            List<PlatformItemStack> items = new java.util.ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                var stack = buf.readItem();
                items.add(stack);
                LOGGER.debug("De-serialised item stack: {}: {}", stack.toString(), stack.data());
            }
            int slotablesSize = buf.readInt();
            Map<PlatformItemStack, String> slotables = new java.util.HashMap<>(slotablesSize);
            for (int i = 0; i < slotablesSize; i++) {
                slotables.put(buf.readItem(), buf.readString());
            }
            int permsSize = buf.readInt();
            List<String> perms = new java.util.ArrayList<>(permsSize);
            for (int i = 0; i < permsSize; i++) {
                perms.add(buf.readString());
            }

            return new CreateKitPacket(name, desc, items, slotables, perms, textColor, descColor, weight);
        }
    }

    public static void handle(CreateKitPacket pkt, PacketContext ctx) {
        ctx.execute(() -> {
            Kit toMake = new Kit();

            toMake.name = pkt.kitName;
            toMake.description = pkt.description;
            toMake.textColor = parseHexColor(pkt.texColor);
            toMake.descriptionColor = parseHexColor(pkt.descriptionColor);
            toMake.weight = pkt.weight;
            toMake.createdAt = LocalDateTime.now();
            toMake.format = KitDataManager.CURRENT_FORMAT;
            if (toMake.items == null) toMake.items = new ArrayList<>();
            if (toMake.slotables == null) toMake.slotables = new ArrayList<>();
            if (toMake.requiredPermissions == null) toMake.requiredPermissions = new ArrayList<>();
            for (var item : pkt.kitItems) {
                if (item == null) continue;

                LOGGER.debug("Item stack pre reduction: {}| nbt -> {}", item.toString(), item.data());
                SerializedItemStack kitItem =
                        PlatformStarterKits.getInstance().getItemFactory().serialize(item);
                LOGGER.debug("Item stack post reduction: {}| nbt -> {}", kitItem.toString(), kitItem.payload());

                toMake.items.add(kitItem);
            }
            for (var slotable : pkt.slotables.entrySet()) {
                if (slotable.getKey() == null) continue;
                if (slotable.getValue().isEmpty()) continue;

                Kit.KitSlotable kitSlotable = new Kit.KitSlotable();

                kitSlotable.item = PlatformStarterKits.getInstance().getItemFactory().serialize(slotable.getKey());
                kitSlotable.slot = slotable.getValue();

                toMake.slotables.add(kitSlotable);
            }
            for (var perm : pkt.perms) {
                if (perm.isEmpty()) continue;
                toMake.requiredPermissions.add(perm);
            }

            try {
                saveKitToDisk(toMake);
                ctx.sender().ifPresent(sender -> sender.sendMessage(ComponentUtil.createTranslated("§aKit Created Successfully")));
            } catch (IOException e) {
                PlatformStarterKits.getInstance().getLogger().error("Could not write kit JSON!", e);
                ctx.sender().ifPresent(sender -> sender.sendMessage(ComponentUtil.createTranslated("§sCould not write kit JSON! " + e.getMessage())));
                e.printStackTrace();
            }
        });
    }
}
