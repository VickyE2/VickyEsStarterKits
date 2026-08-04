package org.vicky.starterkits.platform;

import net.minecraft.world.entity.player.Inventory;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;
import org.vicky.core.starterkits.platform.player.PlatformInventory;

import java.util.ArrayList;
import java.util.List;

public record NeoForgeInventory(Inventory delegate) implements PlatformInventory {

    @Override
    public boolean canFit(PlatformItemStack stack) {
        return delegate.getFreeSlot() > 0;
    }

    @Override
    public void add(PlatformItemStack stack) {
        if (stack instanceof NeoForgeItemStack(net.minecraft.world.item.ItemStack delegate1)) {
            delegate.add(delegate1);
        }
    }

    @Override
    public List<PlatformItemStack> contents() {
        return new ArrayList<>(delegate.items.stream().map(NeoForgeItemStack::new)
                .map(PlatformItemStack::cast).toList());
    }

    @Override
    public List<PlatformItemStack> armor() {
        return new ArrayList<>(delegate.armor.stream().map(NeoForgeItemStack::new)
                .map(PlatformItemStack::cast).toList());
    }

    @Override
    public void setArmor(int slot, PlatformItemStack item) {
        if (item instanceof NeoForgeItemStack(net.minecraft.world.item.ItemStack delegate1))
            delegate.armor.set(slot, delegate1);
    }

    @Override
    public List<PlatformItemStack> offhand() {
        return new ArrayList<>(delegate.offhand.stream().map(NeoForgeItemStack::new)
                .map(PlatformItemStack::cast).toList());
    }

    @Override
    public void setOffHand(int slot, PlatformItemStack item) {
        if (item instanceof NeoForgeItemStack(net.minecraft.world.item.ItemStack delegate1))
            delegate.offhand.set(slot, delegate1);
    }

    @Override
    public int selected() {
        return delegate.selected;
    }

    @Override
    public PlatformItemStack getItem(int selected) {
        return new NeoForgeItemStack(delegate.items.get(selected));
    }

    @Override
    public void setItem(int selected, PlatformItemStack stack) {
        if (stack instanceof NeoForgeItemStack item)
            delegate.setItem(selected, item.delegate());
    }
}
