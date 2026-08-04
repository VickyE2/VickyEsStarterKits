package org.vicky.core.starterkits.network.packets;

import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.client.ComponentUtil;
import org.vicky.core.starterkits.logic.achievement.StarterKitAdvancements;
import org.vicky.core.starterkits.network.*;
import org.vicky.core.starterkits.platform.item.InteractionHand;
import org.vicky.core.starterkits.platform.item.PlatformItemFactory;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;

import java.util.concurrent.atomic.AtomicInteger;

import static org.vicky.core.starterkits.items.StarterKitsItems.updateLore;

public record ChooseKitPacket(String kitName, boolean shouldDegrade, boolean isRandom) implements NetworkPacket {
    public static final PacketType<ChooseKitPacket> TYPE = new PacketType<>(
            "choose_kit_packet",
            ChooseKitPacket.class,
            PacketDirection.CLIENT_TO_SERVER
    );

    public static final class Codec implements PacketCodec<ChooseKitPacket> {

        @Override
        public void encode(ChooseKitPacket packet, PacketBuffer buffer) {
            buffer.writeString(packet.kitName);
            buffer.writeBoolean(packet.shouldDegrade);
            buffer.writeBoolean(packet.isRandom);
        }

        @Override
        public ChooseKitPacket decode(PacketBuffer buffer) {
            return new ChooseKitPacket(
                    buffer.readString(), buffer.readBoolean(), buffer.readBoolean()
            );
        }
    }

    public static void handle(ChooseKitPacket pkt, PacketContext ctx) {
        ctx.execute(() -> ctx.sender().ifPresent(player -> {
            var store = player.getKitsStorage();
            if (!PlatformStarterKits.getInstance().advancements().isCompleted(player, StarterKitAdvancements.WELL_PREPARED)) {
                PlatformStarterKits.getInstance().advancements().grant(player, StarterKitAdvancements.WELL_PREPARED);
            }
            store.setHasRolledOnceAndClaimed(true);
            if (!store.hasClaimed(pkt.kitName)) {
                try {
                    PlatformStarterKits.getInstance().getKitManager().giveKitToPlayer(player, pkt.kitName);
                } catch (PlatformItemFactory.InvalidItemException |
                         PlatformItemFactory.ItemDeserializationException e) {
                    throw new RuntimeException(e);
                }
                PlatformItemStack stack = player.itemInHand(InteractionHand.MAIN_HAND);
                AtomicInteger max = new AtomicInteger();
                AtomicInteger left = new AtomicInteger();
                stack.edit().customData(tag -> {
                    max.set(tag.getInt("MaxUses"));
                    left.set(tag.getInt("UsesLeft"));
                });

                if (pkt.shouldDegrade) {
                    if (left.get() < 0) {
                        left.getAndDecrement();
                        if (PlatformStarterKits.getInstance().getConfig().common().breakKitSelector.get())
                            stack.setDamageValue(left.get() / max.get());
                        stack.edit().customData(tag -> tag.putInt("UsesLeft", left.get()));
                        updateLore(stack, max.get(), left.get());

                        if (left.get() <= 0) {
                            player.playItemBreakAnimation(InteractionHand.MAIN_HAND);
                            player.setItemInHand(InteractionHand.MAIN_HAND, PlatformStarterKits.getInstance().getItemFactory().getEmpty());
                        }
                    }
                }
                if (pkt.isRandom && PlatformStarterKits.getInstance().getConfig().common().breakSelectorOnRandomConfirm.get()) {
                    stack.shrink(1);
                }

                store.claimKit(pkt.kitName);
                PlatformStarterKits.getInstance().network().sendToPlayer(player, new SyncClaimedKitsPacket(store.getClaimedKits().stream().toList()));
            } else {
                player.sendMessage(ComponentUtil.createTranslated("translations.message.claimed_kit"));
            }
        }));
    }
}
