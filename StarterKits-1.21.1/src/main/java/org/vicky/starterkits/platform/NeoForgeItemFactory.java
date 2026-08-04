package org.vicky.starterkits.platform;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.vicky.core.starterkits.platform.ResourceId;
import org.vicky.core.starterkits.platform.item.PlatformItemFactory;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;
import org.vicky.core.starterkits.platform.item.data.SerializedItemStack;
import org.vicky.core.starterkits.platform.tags.ItemDataFormat;

import java.util.Objects;

public class NeoForgeItemFactory implements PlatformItemFactory {

    public static final NeoForgeItemFactory INSTANCE =
            new NeoForgeItemFactory();
    public static final Logger LOGGER = LogUtils.getLogger();

    private NeoForgeItemFactory() {
    }

    @Override
    public NeoForgeItemStack create(ResourceId item, int count, @Nullable String data) throws InvalidItemException {
        var id = ResourceLocation.parse(item.toString());
        if (BuiltInRegistries.ITEM.containsKey(id)) {
            var forgeItem = BuiltInRegistries.ITEM.get(id);
            if (data != null) {
                LOGGER.debug("Trying to update legacy item data");
                ItemStack stack = upgradeLegacyItemNbt(id.toString(), count, data, ServerLifecycleHooks.getCurrentServer().registryAccess());
                return new NeoForgeItemStack(stack);
            } else return new NeoForgeItemStack(new ItemStack(forgeItem, count));
        }

        throw new InvalidItemException(item);
    }

    @Override
    public NeoForgeItemStack getEmpty() {
        return NeoForgeItemStack.EMPTY;
    }

    @Override
    public SerializedItemStack serialize(PlatformItemStack platformStack) {
        ItemStack stack = null;
        if (platformStack instanceof NeoForgeItemStack(ItemStack delegate)) stack = delegate;
        var registries = ServerLifecycleHooks.getCurrentServer().registryAccess();

        Objects.requireNonNull(stack, "stack");
        Objects.requireNonNull(registries, "registries");

        return serializeFull(stack, registries);
    }

    public static SerializedItemStack serializeFull(
            ItemStack stack,
            HolderLookup.Provider registries
    ) {
        CompoundTag fullTag = (CompoundTag) stack.save(registries);

        return new SerializedItemStack(
                BuiltInRegistries.ITEM
                        .getKey(stack.getItem())
                        .toString(),
                stack.getCount(),
                ItemDataFormat.DATA_COMPONENTS,
                fullTag.toString(),
                currentDataVersion()
        );
    }

    @Override
    public NeoForgeItemStack deserialize(SerializedItemStack serialized) throws ItemDeserializationException {
        var registries = ServerLifecycleHooks.getCurrentServer().registryAccess();

        Objects.requireNonNull(serialized, "serialized");
        Objects.requireNonNull(registries, "registries");

        if (serialized.count() <= 0 ||
                serialized.item().equals("minecraft:air")) {
            return new NeoForgeItemStack(ItemStack.EMPTY);
        }

        return switch (serialized.format()) {
            case DATA_COMPONENTS -> new NeoForgeItemStack(deserializeFull(serialized, registries));

            case LEGACY_NBT -> new NeoForgeItemStack(deserializeLegacy(serialized, registries));
        };
    }

    public static ItemStack deserializeFull(
            SerializedItemStack serialized,
            HolderLookup.Provider registries
    ) throws ItemDeserializationException {
        CompoundTag fullTag = parseCompoundPayload(
                serialized.payload()
        );

        try {
            ItemStack stack = ItemStack.parseOptional(
                    registries,
                    fullTag
            );

            // just incase that slight glitch happens again
            stack.setCount(serialized.count());

            if (stack.isEmpty() &&
                    !serialized.item().equals("minecraft:air")) {
                throw new ItemDeserializationException(
                        "Decoded stack was unexpectedly empty"
                );
            }

            return stack;
        } catch (RuntimeException exception) {
            throw new ItemDeserializationException(
                    "Failed to decode ItemStack",
                    exception
            );
        }
    }

    private static CompoundTag parseCompoundPayload(
            String payload
    ) throws ItemDeserializationException {
        if (payload == null || payload.isBlank()) {
            return new CompoundTag();
        }

        try {
            return TagParser.parseTag(payload);
        } catch (CommandSyntaxException exception) {
            throw new ItemDeserializationException(
                    "Invalid item data SNBT payload",
                    exception
            );
        }
    }

    /**
     * Legacy NBT requires conversion because the old item tag layout is not the
     * same as the modern data-component layout.
     */
    private static ItemStack deserializeLegacy(
            SerializedItemStack serialized,
            HolderLookup.Provider registries
    ) {
        return upgradeLegacyItemNbt(serialized.item(), serialized.count(), serialized.payload(), registries);
    }

    private static int currentDataVersion() {
        return SharedConstants
                .getCurrentVersion()
                .getDataVersion()
                .getVersion();
    }

    private static ItemStack upgradeLegacyItemNbt(String itemId, int count, String legacyTagSnbt, HolderLookup.Provider provider) {
        try {
            // 1. Parse the old SNBT and fix those unicode escapes
            legacyTagSnbt = legacyTagSnbt.replace("\\u0027", "'");
            CompoundTag legacyTagData = TagParser.parseTag(legacyTagSnbt);

            // 2. Wrap it in the pre-1.20.5 full ItemStack NBT structure
            CompoundTag fullLegacyItemTag = new CompoundTag();
            fullLegacyItemTag.putString("id", itemId);
            fullLegacyItemTag.putByte("Count", (byte) count);
            fullLegacyItemTag.put("tag", legacyTagData);

            // 3. Define the Minecraft version this NBT comes from.
            // 3465 = 1.20.1 | 3700 = 1.20.4 | (1.20.5+ uses components)
            int oldDataVersion = 3465;

            // 4. Feed it into the DataFixerUpper
            Dynamic<Tag> dynamic = new Dynamic<>(NbtOps.INSTANCE, fullLegacyItemTag);

            // This runs Mojang's internal fixes to convert legacy NBT to modern Components
            Dynamic<net.minecraft.nbt.Tag> upgradedDynamic = DataFixers.getDataFixer().update(
                    References.ITEM_STACK,
                    dynamic,
                    oldDataVersion,
                    SharedConstants.getCurrentVersion().getDataVersion().getVersion()
            );

            // 5. Parse the upgraded NBT directly into a modern 1.21.1 ItemStack
            CompoundTag modernItemTag = (CompoundTag) upgradedDynamic.getValue();
            return ItemStack.parseOptional(provider, modernItemTag);

        } catch (Exception e) {
            System.err.println("Failed to upgrade legacy item data via DFU!");
            e.printStackTrace();
            return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(itemId)), count);
        }
    }
}
