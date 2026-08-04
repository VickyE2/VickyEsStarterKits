package org.vicky.core.starterkits.network.packets;

import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.client.ComponentUtil;
import org.vicky.core.starterkits.data.Kit;
import org.vicky.core.starterkits.network.*;
import org.vicky.core.starterkits.platform.Logger;
import org.vicky.core.starterkits.platform.item.InteractionHand;
import org.vicky.core.starterkits.platform.item.PlatformItemFactory;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;

import java.util.concurrent.atomic.AtomicInteger;

import static org.vicky.core.starterkits.items.StarterKitsItems.updateLore;

public record AutoRollRequest() implements NetworkPacket {
    private final static Logger LOGGER = PlatformStarterKits.getInstance().getLoggerFactory().create(AutoRollRequest.class);
    public static final PacketType<AutoRollRequest> TYPE = new PacketType<>(
            "auto_roll_packet",
            AutoRollRequest.class,
            PacketDirection.CLIENT_TO_SERVER
    );

    public static final class Codec implements PacketCodec<AutoRollRequest> {

        @Override
        public void encode(AutoRollRequest packet, PacketBuffer buffer) {
        }

        @Override
        public AutoRollRequest decode(PacketBuffer buffer) {
            return new AutoRollRequest();
        }
    }

    public static void handle(AutoRollRequest pkt, PacketContext ctx) {
        ctx.sender().ifPresent(player ->
                ctx.execute(() -> {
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
                            var store = player.getKitsStorage();
                            store.setHasRolledOnceAndClaimed(true);
                            if (!store.hasClaimed(kit.name)) {
                                store.claimKit(kit.name);
                                LOGGER.info("Sending sync packet");
                                PlatformStarterKits.getInstance().network().sendToPlayer(player, new SyncClaimedKitsPacket(store.getClaimedKits().stream().toList()));
                                try {
                                    PlatformStarterKits.getInstance().getKitManager().giveKitToPlayer(player, kit.name);
                                } catch (PlatformItemFactory.InvalidItemException |
                                         PlatformItemFactory.ItemDeserializationException e) {
                                    throw new RuntimeException(e);
                                }
                                if (PlatformStarterKits.getInstance().getConfig().common().breakSelectorOnRandomConfirm.get()) {
                                    stack.shrink(1);
                                }
                            } else {
                                player.sendMessage(ComponentUtil.createTranslated("translations.message.claimed_kit"));
                            }
                        } else {
                            player.sendMessage(ComponentUtil.createTranslated("translations.message.no_kits"));
                        }
                    } else {
                        player.sendMessage(ComponentUtil.createTranslated("translations.message.no_usages"));
                    }
                })
        );
    }
}
