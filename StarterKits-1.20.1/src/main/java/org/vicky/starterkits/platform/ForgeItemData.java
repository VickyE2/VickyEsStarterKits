package org.vicky.starterkits.platform;

import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.vicky.core.starterkits.platform.item.ItemData;
import org.vicky.core.starterkits.platform.tags.ItemDataFormat;
import org.vicky.core.starterkits.platform.tags.SerializedItemData;

public record ForgeItemData(ItemStack delegate) implements ItemData {
    @Override
    public ItemDataFormat format() {
        return ItemDataFormat.LEGACY_NBT;
    }

    @Override
    public boolean isEmpty() {
        return delegate.getOrCreateTag().isEmpty();
    }

    @Override
    public @NonNull String toString() {
        return delegate.getOrCreateTag().toString();
    }

    @Override
    public ItemData copy() {
        return new ForgeItemData(delegate.copy());
    }

    @Override
    public SerializedItemData serialize() {
        return SerializedItemData.legacy(delegate.getOrCreateTag().getAsString());
    }
}
