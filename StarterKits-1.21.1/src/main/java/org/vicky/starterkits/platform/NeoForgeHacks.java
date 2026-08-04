package org.vicky.starterkits.platform;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class NeoForgeHacks {
    private static final Gson oneUseableGson = new GsonBuilder().setPrettyPrinting().create();

    public static MutableComponent component(net.kyori.adventure.text.Component component) {
        String jsonString = GsonComponentSerializer.gson().serialize(component);
        return ComponentSerialization.CODEC
                .decode(JsonOps.INSTANCE, oneUseableGson.fromJson(jsonString, JsonElement.class))
                .getOrThrow()
                .getFirst().copy();
    }

    public static net.kyori.adventure.text.Component component(Component component) {
        String jsonString = string(component);
        return GsonComponentSerializer.gson().deserialize(jsonString);
    }

    public static MutableComponent component(String jsonString) {
        return ComponentSerialization.CODEC
                .decode(JsonOps.INSTANCE, oneUseableGson.fromJson(jsonString, JsonElement.class))
                .getOrThrow()
                .getFirst().copy();
    }

    public static String string(Component component) {
        return oneUseableGson.toJson(ComponentSerialization.CODEC
                .encodeStart(JsonOps.INSTANCE, component).getOrThrow());
    }

    public static JsonElement json(Component component) {
        return ComponentSerialization.CODEC
                .encodeStart(JsonOps.INSTANCE, component).getOrThrow();
    }

    public static InteractionHand hand(org.vicky.core.starterkits.platform.item.InteractionHand hand) {
        return switch (hand) {
            case MAIN_HAND -> InteractionHand.MAIN_HAND;
            case OFF_HAND -> InteractionHand.OFF_HAND;
        };
    }

    public static EquipmentSlot slot(org.vicky.core.starterkits.platform.item.InteractionHand hand) {
        return switch (hand) {
            case MAIN_HAND -> EquipmentSlot.MAINHAND;
            case OFF_HAND -> EquipmentSlot.OFFHAND;
        };
    }

    public static JsonElement itemComponentsToJson(ItemStack stack, HolderLookup.Provider registryAccess) {
        DataComponentPatch patch = stack.getComponentsPatch();

        DataResult<JsonElement> result = DataComponentPatch.CODEC.encodeStart(
                registryAccess.createSerializationContext(JsonOps.INSTANCE),
                patch
        );

        return result.getOrThrow(error -> new RuntimeException("Failed to encode ItemStack components patch: " + error));
    }
}
