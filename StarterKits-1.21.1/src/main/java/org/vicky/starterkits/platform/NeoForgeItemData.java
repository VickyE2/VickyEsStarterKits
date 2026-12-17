package org.vicky.starterkits.platform;

import com.google.gson.Gson;
import net.minecraft.SharedConstants;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jspecify.annotations.NonNull;
import org.vicky.core.starterkits.platform.item.ItemData;
import org.vicky.core.starterkits.platform.tags.ItemDataFormat;
import org.vicky.core.starterkits.platform.tags.SerializedItemData;

import static org.vicky.starterkits.platform.NeoForgeHacks.itemComponentsToJson;

public record NeoForgeItemData(ItemStack delegate) implements ItemData {
    @Override
    public ItemDataFormat format() {
        return ItemDataFormat.DATA_COMPONENTS;
    }

    @Override
    public boolean isEmpty() {
        return delegate.getComponents().isEmpty();
    }

    @Override
    public @NonNull String toString() {
        return delegate.getComponents().toString();
    }

    @Override
    public ItemData copy() {
        return new NeoForgeItemData(delegate.copy());
    }

    @Override
    public SerializedItemData serialize() {
        return new SerializedItemData(
                this.format(),
                new Gson().toJson(itemComponentsToJson(delegate, ServerLifecycleHooks.getCurrentServer().registryAccess())),
                SharedConstants.getCurrentVersion().getDataVersion().getVersion()
        );
    }
}
