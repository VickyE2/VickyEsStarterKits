package org.vicky.starterkits.platform;

import net.kyori.adventure.text.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.vicky.core.starterkits.client.ComponentUtil;
import org.vicky.core.starterkits.platform.ResourceId;
import org.vicky.core.starterkits.platform.item.ItemData;
import org.vicky.core.starterkits.platform.item.PlatformItemEditor;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;

import java.util.ArrayList;
import java.util.List;

public record ForgeItemStack(ItemStack delegate) implements PlatformItemStack {

    public static final ForgeItemStack EMPTY = new ForgeItemStack(ItemStack.EMPTY);

    @Override
    public int count() {
        return delegate.getCount();
    }

    @Override
    public void count(int value) {
        delegate.setCount(value);
    }

    @Override
    public PlatformItemEditor edit() {
        return new ForgeItemEditor(delegate);
    }

    @Override
    public void setDamageValue(int i) {
        delegate.setDamageValue(i);
    }

    @Override
    public void shrink(int i) {
        delegate.shrink(i);
    }

    @Override
    public ResourceId key() {
        return ResourceId.parse(ForgeRegistries.ITEMS.getKey(delegate.getItem()).toString());
    }

    @Override
    public List<Component> lore() {
        CompoundTag tag = delegate.getOrCreateTag();
        CompoundTag display = tag.getCompound("display");

        if (display.getList("Lore", Tag.TAG_STRING).isEmpty()) return new ArrayList<>();

        return new ArrayList<>(display.getList("Lore", Tag.TAG_STRING).stream()
                .map(it -> (StringTag) it)
                .map(StringTag::getAsString)
                .map(ComponentUtil::createStr).toList());
    }

    @Override
    public @NotNull ItemData data() {
        return new ForgeItemData(delegate);
    }

    @Override
    public void setTooltipName(Component name) {
        delegate.setHoverName(ForgeHacks.component(name));
    }

    @Override
    public boolean isEmpty() {
        return delegate.isEmpty();
    }

    @Override
    public @NonNull String toString() {
        return delegate.toString();
    }
}
