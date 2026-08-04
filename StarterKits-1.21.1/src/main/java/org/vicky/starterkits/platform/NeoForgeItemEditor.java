package org.vicky.starterkits.platform;

import net.kyori.adventure.text.Component;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.vicky.core.starterkits.platform.item.PlatformItemEditor;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;
import org.vicky.core.starterkits.platform.tags.CompoundData;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public record NeoForgeItemEditor(ItemStack delegate) implements PlatformItemEditor {
    @Override
    public PlatformItemEditor customName(Component name) {
        delegate.set(DataComponents.CUSTOM_NAME, NeoForgeHacks.component(name));
        return this;
    }

    @Override
    public PlatformItemEditor customData(Consumer<CompoundData> consume) {
        var customData = delegate.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.of(new CompoundTag()));
        var usedTag = new NeoForgeCompoundData(customData.copyTag());
        consume.accept(usedTag);
        delegate.set(DataComponents.CUSTOM_DATA, CustomData.of(usedTag.delegate()));
        return this;
    }

    @Override
    public PlatformItemEditor clearCustomName() {
        delegate.remove(DataComponents.CUSTOM_NAME);
        return this;
    }

    @Override
    public PlatformItemEditor addLore(List<Component> lines) {
        var lore = delegate.getOrDefault(DataComponents.LORE, new ItemLore(new ArrayList<>()));
        for (Component line : lines) {
            lore = lore.withLineAdded(NeoForgeHacks.component(line));
        }
        delegate.set(DataComponents.LORE, lore);
        return this;
    }

    @Override
    public PlatformItemEditor addLore(Component line) {
        var lore = delegate.getOrDefault(DataComponents.LORE, new ItemLore(new ArrayList<>()));
        lore = lore.withLineAdded(NeoForgeHacks.component(line));
        delegate.set(DataComponents.LORE, lore);
        return this;
    }

    @Override
    public PlatformItemEditor clearLore() {
        delegate.remove(DataComponents.LORE);
        return this;
    }

    @Override
    public PlatformItemEditor damage(int damage) {
        delegate.setDamageValue(damage);
        return this;
    }

    @Override
    public PlatformItemEditor unbreakable(boolean unbreakable) {
        delegate.set(DataComponents.UNBREAKABLE, new Unbreakable(true));
        return this;
    }

    @Override
    public PlatformItemEditor customModelData(int value) {
        delegate.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(value));
        return this;
    }

    static final RegistryAccess access = ServerLifecycleHooks.getCurrentServer().registryAccess();

    @Override
    public PlatformItemEditor enchantment(String enchantmentId, int level) {
        EnchantmentHelper.updateEnchantments(delegate, mutable -> {
            ResourceLocation location = ResourceLocation.parse(enchantmentId);
            ResourceKey<Enchantment> enchantmentKey = ResourceKey.create(Registries.ENCHANTMENT, location);
            mutable.set(
                    access.lookupOrThrow(Registries.ENCHANTMENT)
                            .getOrThrow(enchantmentKey),
                    level
            );
        });
        return this;
    }

    @Override
    public PlatformItemEditor removeEnchantment(String enchantmentId) {
        EnchantmentHelper.updateEnchantments(delegate, mutable -> {
            ResourceLocation location = ResourceLocation.parse(enchantmentId);
            ResourceKey<Enchantment> enchantmentKey = ResourceKey.create(Registries.ENCHANTMENT, location);
            mutable.set(
                    access.lookupOrThrow(Registries.ENCHANTMENT)
                            .getOrThrow(enchantmentKey),
                    0
            );
        });
        return this;
    }

    @Override
    public PlatformItemEditor customString(String key, String value) {
        var data = delegate.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        data.putString(key, value);
        delegate.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
        return this;
    }

    @Override
    public PlatformItemEditor customInt(String key, int value) {
        var data = delegate.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        data.putInt(key, value);
        delegate.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
        return this;
    }

    @Override
    public PlatformItemStack apply() {
        return new NeoForgeItemStack(delegate);
    }
}
