package org.vicky.starterkits.platform;

import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.InteractionHand;

public class ForgeHacks {
    public static MutableComponent component(net.kyori.adventure.text.Component component) {
        String jsonString = GsonComponentSerializer.gson().serialize(component);
        MutableComponent forgeComponent = MutableComponent.Serializer.fromJson(jsonString);
        return forgeComponent != null ? forgeComponent : new TextComponent("");
    }

    public static InteractionHand hand(org.vicky.core.starterkits.platform.item.InteractionHand hand) {
        return switch (hand) {
            case MAIN_HAND -> InteractionHand.MAIN_HAND;
            case OFF_HAND -> InteractionHand.OFF_HAND;
        };
    }
}
