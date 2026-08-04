package org.vicky.starterkits.platform;

import net.kyori.adventure.text.Component;
import net.minecraft.world.entity.player.Player;
import org.vicky.core.starterkits.platform.item.InteractionHand;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;
import org.vicky.core.starterkits.platform.player.ClaimedKitsStorage;
import org.vicky.core.starterkits.platform.player.PlatformInventory;
import org.vicky.core.starterkits.platform.player.PlatformPlayer;
import org.vicky.core.starterkits.platform.player.PlatformRandom;
import org.vicky.starterkits.logic.ClaimedKitsProvider;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

public record ForgePlayer(Player delegate) implements PlatformPlayer {

    @Override
    public UUID uuid() {
        return delegate.getUUID();
    }

    @Override
    public String name() {
        return delegate.getName().getString();
    }

    @Override
    public PlatformRandom random() {
        return new ForgeRandom(delegate.getRandom());
    }

    @Override
    public PlatformItemStack itemInHand(InteractionHand hand) {
        return new org.vicky.starterkits.platform.ForgeItemStack(delegate.getItemInHand(ForgeHacks.hand(hand)));
    }

    @Override
    public void setItemInHand(InteractionHand hand, PlatformItemStack stack) {
        if (stack instanceof org.vicky.starterkits.platform.ForgeItemStack item) {
            delegate.setItemInHand(ForgeHacks.hand(hand), item.delegate());
        }
    }

    @Override
    public void playItemBreakAnimation(InteractionHand hand) {
        delegate.broadcastBreakEvent(ForgeHacks.hand(hand));
    }

    @Override
    public PlatformInventory inventory() {
        return new ForgeInventory(delegate.getInventory());
    }

    @Override
    public void giveItem(PlatformItemStack stack) {
        if (stack instanceof ForgeItemStack forgeItemStack) {
            delegate.addItem(forgeItemStack.delegate());
        }
    }

    @Override
    public ClaimedKitsStorage getKitsStorage() {
        AtomicReference<ClaimedKitsStorage> capability = new AtomicReference<>();
        delegate.getCapability(ClaimedKitsProvider.CLAIMED_KITS_CAPABILITY).ifPresent(capability::set);
        return capability.get();
    }

    @Override
    public boolean hasPermissions(int level) {
        return delegate.hasPermissions(level);
    }

    @Override
    public void sendMessage(Component message) {
        delegate.sendSystemMessage(ForgeHacks.component(message));
    }
}
