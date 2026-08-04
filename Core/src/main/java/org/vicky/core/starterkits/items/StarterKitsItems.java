package org.vicky.core.starterkits.items;

import net.kyori.adventure.text.Component;
import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.client.ComponentUtil;
import org.vicky.core.starterkits.logic.achievement.StarterKitAdvancements;
import org.vicky.core.starterkits.network.packets.AutoRollRequest;
import org.vicky.core.starterkits.network.packets.OpenKitSelectorScreenPacket;
import org.vicky.core.starterkits.platform.item.PlatformItemData;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;
import org.vicky.core.starterkits.platform.item.ScreenType;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public final class StarterKitsItems {
    private static final String TAG_LEFT = "UsesLeft";

    public static final PlatformItemData KIT_CREATOR =
            new PlatformItemData(
                    "kit_creator",
                    true,
                    List.of(
                            ComponentUtil.createTranslated("translations.item.lore.kit_creator.1"),
                            ComponentUtil.createTranslated("translations.item.lore.kit_creator.2"),
                            ComponentUtil.createTranslated("translations.item.lore.kit_creator.3")
                    ),
                    (player, context) -> {
                        if (context.isClient()) {
                            PlatformStarterKits.getInstance().client().openScreen(ScreenType.KIT_CREATION_SCREEN);
                        } else {
                            if (!PlatformStarterKits.getInstance().advancements().isCompleted(player, StarterKitAdvancements.FIRST_CREATION)) {
                                PlatformStarterKits.getInstance().advancements().grant(player, StarterKitAdvancements.FIRST_CREATION);
                            }
                        }
                    }
            );

    public static final PlatformItemData KIT_SELECTOR =
            new PlatformItemData(
                    "kit_selector",
                    true,
                    List.of(ComponentUtil.createTranslated("translations.item.lore.kit_selector")),
                    (player, context) -> {
                        if (!context.isClient()) {
                            var stack = player.itemInHand(context.hand());

                            if (!PlatformStarterKits.getInstance().advancements().isCompleted(player, StarterKitAdvancements.BABY_STEPS)) {
                                PlatformStarterKits.getInstance().advancements().grant(player, StarterKitAdvancements.BABY_STEPS);
                            }

                            AtomicInteger left = new AtomicInteger();
                            stack.edit().customData(data -> left.set(data.getInt(TAG_LEFT)));

                            if (left.get() > 0) {
                                if (PlatformStarterKits.getInstance().getConfig().common().autoRollOnRightClick.get()) {
                                    PlatformStarterKits.getInstance().network().sendToServer(new AutoRollRequest());
                                } else {
                                    PlatformStarterKits.getInstance().network().sendToPlayer(player, new OpenKitSelectorScreenPacket());
                                }
                            } else {
                                player.sendMessage(ComponentUtil.createTranslated("translations.message.no_usages"));
                            }
                        }
                    }
            );

    public static void updateLore(PlatformItemStack stack, int max, int left) {
        List<Component> loreTag = stack.lore();

        // Defensive check: remove last two if present
        if (loreTag.size() >= 2) {
            loreTag.remove(loreTag.size() - 1); // remove last
            loreTag.remove(loreTag.size() - 1); // remove second last
        }

        float percent = (left / (float) max);

        String color;
        if (percent < 0.6f) {
            color = "§c"; // red
        } else if (percent < 0.8f) {
            color = "§6"; // orange
        } else {
            color = "§a"; // green
        }

        loreTag.add(Component.empty());
        loreTag.add(Component.text(color + "Usages Left: " + left));

        stack.edit().addLore(loreTag);
    }
}