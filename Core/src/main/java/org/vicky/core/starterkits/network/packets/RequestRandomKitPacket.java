package org.vicky.core.starterkits.network.packets;

import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.client.ComponentUtil;
import org.vicky.core.starterkits.data.Kit;
import org.vicky.core.starterkits.logic.achievement.StarterKitAdvancements;
import org.vicky.core.starterkits.network.*;
import org.vicky.core.starterkits.platform.item.InteractionHand;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;

import java.util.concurrent.atomic.AtomicInteger;

import static org.vicky.core.starterkits.items.StarterKitsItems.updateLore;

public record RequestRandomKitPacket() implements NetworkPacket {
    public static final PacketType<RequestRandomKitPacket> TYPE = new PacketType<>(
            "request_random_kit_packet",
            RequestRandomKitPacket.class,
            PacketDirection.CLIENT_TO_SERVER
    );

    public static final class Codec implements PacketCodec<RequestRandomKitPacket> {

        @Override
        public void encode(RequestRandomKitPacket pkt, PacketBuffer buf) {
        }

        @Override
        public RequestRandomKitPacket decode(PacketBuffer buf) {
            return new RequestRandomKitPacket();
        }
    }

    public static void handle(RequestRandomKitPacket pkt, PacketContext ctx) {
        ctx.execute(() -> ctx.sender().ifPresent(player -> {
            PlatformItemStack stack = player.itemInHand(InteractionHand.MAIN_HAND);
            AtomicInteger max = new AtomicInteger();
            AtomicInteger left = new AtomicInteger();
            stack.edit().customData(tag -> {
                max.set(tag.getInt("MaxUses"));
                left.set(tag.getInt("UsesLeft"));
            });
            if (left.get() > 0) {
                Kit kit = PlatformStarterKits.getInstance().getKitManager().getRandomKit(player);
                if (kit != null) {
                    left.decrementAndGet();
                    if (PlatformStarterKits.getInstance().getConfig().common().breakKitSelector.get())
                        stack.setDamageValue(left.get() / max.get());
                    stack.edit().customData(tag -> tag.putInt("UsesLeft", left.get()));
                    updateLore(stack, 0, left.get());
                    if (!PlatformStarterKits.getInstance().advancements().isCompleted(player, StarterKitAdvancements.RANDOM_KIT)) {
                        PlatformStarterKits.getInstance().advancements().grant(player, StarterKitAdvancements.RANDOM_KIT);
                    }
                    PlatformStarterKits.getInstance().network().sendToPlayer(
                            player,
                            new RandomKitSelectionResultPacket(kit.name, left.get())
                    );
                } else {
                    player.sendMessage(ComponentUtil.createTranslated("translations.message.no_kits"));
                }
            } else {
                player.sendMessage(ComponentUtil.createTranslated("translations.message.no_usages"));
            }
        }));
    }
}
