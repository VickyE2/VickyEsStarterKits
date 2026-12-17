package org.vicky.starterkits.platform;

import net.kyori.adventure.text.Component;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.vicky.core.starterkits.platform.ResourceId;
import org.vicky.core.starterkits.platform.item.ItemData;
import org.vicky.core.starterkits.platform.item.PlatformItemEditor;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;

import java.util.ArrayList;
import java.util.List;

public record NeoForgeItemStack(ItemStack delegate) implements PlatformItemStack {

    public static final NeoForgeItemStack EMPTY = new NeoForgeItemStack(ItemStack.EMPTY);

    @Override
    public int count() {
        return delegate.getCount();
    }

    @Override
    public void count(int value) {
        delegate.setCount(value);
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
        return ResourceId.parse(BuiltInRegistries.ITEM.getKey(delegate.getItem()).toString());
    }

    @Override
    public PlatformItemEditor edit() {
        return new NeoForgeItemEditor(delegate);
    }

    @Override
    public List<Component> lore() {
        var lore = delegate.getOrDefault(DataComponents.LORE, new ItemLore(new ArrayList<>()));
        return new ArrayList<>(lore.lines().stream().map(NeoForgeHacks::component).toList());
    }

    @Override
    public @NotNull ItemData data() {
        return new NeoForgeItemData(delegate);
    }

    @Override
    public void setTooltipName(Component name) {
        delegate.set(DataComponents.CUSTOM_NAME, NeoForgeHacks.component(name));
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
