package org.vicky.starterkits.platform;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;
import org.vicky.core.starterkits.platform.ResourceId;
import org.vicky.core.starterkits.platform.item.PlatformItemFactory;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;
import org.vicky.core.starterkits.platform.item.data.SerializedItemStack;
import org.vicky.core.starterkits.platform.tags.ItemDataFormat;

public class ForgeItemFactory implements PlatformItemFactory {

    private static final Logger LOGGER = LogManager.getLogger();
    public static final ForgeItemFactory INSTANCE = new ForgeItemFactory();

    private ForgeItemFactory() {
    }

    @Override
    public PlatformItemStack create(ResourceId item, int count, @Nullable String data) throws
            PlatformItemFactory.InvalidItemException {
        LOGGER.debug("Got item {}", item);
        var id = ResourceLocation.parse(item.toString());
        LOGGER.debug("Got item as resource location {}", id);
        if (ForgeRegistries.ITEMS.containsKey(id)) {
            var forgeItem = ForgeRegistries.ITEMS.getValue(id);
            LOGGER.debug("Tried to get item {} got {}", item, forgeItem);
            assert forgeItem != null;
            try {
                if (data != null)
                    return new ForgeItemStack(new ItemStack(forgeItem, count,
                            TagParser.parseTag(data)));
                else return new ForgeItemStack(new ItemStack(forgeItem, count));
            } catch (CommandSyntaxException e) {
                LOGGER.warn("Failed to parse passed SNBT for {}: {}", item.toString(), data);
                return new ForgeItemStack(new ItemStack(forgeItem, count));
            }
        }

        throw new PlatformItemFactory.InvalidItemException(item);
    }

    @Override
    public SerializedItemStack serialize(PlatformItemStack stack) {
        if (stack instanceof ForgeItemStack forgeItemStack) {
            CompoundTag fullTag = forgeItemStack.delegate().save(new CompoundTag());
            return new SerializedItemStack(
                    forgeItemStack.key().toString(),
                    forgeItemStack.delegate().getCount(),
                    ItemDataFormat.LEGACY_NBT,
                    fullTag.getAsString(),
                    null
            );
        }
        return null;
    }

    @Override
    public PlatformItemStack deserialize(SerializedItemStack serialized) {
        try {
            CompoundTag parsed = TagParser.parseTag(serialized.payload());

            ItemStack stack;

            // New format: complete ItemStack NBT.
            if (parsed.contains("id") && parsed.contains("Count")) {
                stack = ItemStack.of(parsed);
                stack.setCount(serialized.count());
            }
            // Old format: raw item NBT.
            else {
                var item = ForgeRegistries.ITEMS.getValue(
                        ResourceLocation.parse(serialized.item())
                );

                stack = new ItemStack(
                        item,
                        serialized.count(),
                        parsed
                );
            }

            return new ForgeItemStack(stack);

        } catch (CommandSyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public PlatformItemStack getEmpty() {
        return ForgeItemStack.EMPTY;
    }
}
