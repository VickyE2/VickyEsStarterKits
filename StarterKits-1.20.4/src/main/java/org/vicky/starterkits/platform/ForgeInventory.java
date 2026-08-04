package org.vicky.starterkits.platform;

import net.minecraft.world.entity.player.Inventory;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;
import org.vicky.core.starterkits.platform.player.PlatformInventory;

import java.util.ArrayList;
import java.util.List;

public record ForgeInventory(Inventory delegate) implements PlatformInventory {

    @Override
    public boolean canFit(PlatformItemStack stack) {
        return delegate.getFreeSlot() > 0;
    }

    @Override
    public void add(PlatformItemStack stack) {
        if (stack instanceof ForgeItemStack item) {
            delegate.add(item.delegate());
        }
    }

    @Override
    public List<PlatformItemStack> contents() {
        return new ArrayList<>(delegate.items.stream().map(ForgeItemStack::new)
                .map(PlatformItemStack::cast).toList());
    }

    @Override
    public List<PlatformItemStack> armor() {
        return new ArrayList<>(delegate.armor.stream().map(ForgeItemStack::new)
                .map(PlatformItemStack::cast).toList());
    }

    @Override
    public void setArmor(int slot, PlatformItemStack item) {
        if (item instanceof ForgeItemStack stack)
            delegate.armor.set(slot, stack.delegate());
    }

    @Override
    public List<PlatformItemStack> offhand() {
        return new ArrayList<>(delegate.offhand.stream().map(ForgeItemStack::new)
                .map(PlatformItemStack::cast).toList());
    }

    @Override
    public void setOffHand(int slot, PlatformItemStack item) {
        if (item instanceof ForgeItemStack stack)
            delegate.offhand.set(slot, stack.delegate());
    }

    @Override
    public int selected() {
        return delegate.selected;
    }

    @Override
    public PlatformItemStack getItem(int selected) {
        return new ForgeItemStack(delegate.items.get(selected));
    }

    @Override
    public void setItem(int selected, PlatformItemStack stack) {
        if (stack instanceof ForgeItemStack item)
            delegate.setItem(selected, item.delegate());
    }
}
