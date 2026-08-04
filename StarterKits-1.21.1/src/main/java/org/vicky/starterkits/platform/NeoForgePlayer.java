package org.vicky.starterkits.platform;

import net.kyori.adventure.text.Component;
import net.minecraft.world.entity.player.Player;
import org.vicky.core.starterkits.platform.item.InteractionHand;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;
import org.vicky.core.starterkits.platform.player.ClaimedKitsStorage;
import org.vicky.core.starterkits.platform.player.PlatformInventory;
import org.vicky.core.starterkits.platform.player.PlatformPlayer;
import org.vicky.core.starterkits.platform.player.PlatformRandom;
import org.vicky.starterkits.logic.ModAttachments;

import java.util.UUID;

public record NeoForgePlayer(Player delegate) implements PlatformPlayer {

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
        return new NeoForgeRandom(delegate.getRandom());
    }

    @Override
    public PlatformItemStack itemInHand(InteractionHand hand) {
        return new NeoForgeItemStack(delegate.getItemInHand(NeoForgeHacks.hand(hand)));
    }

    @Override
    public void setItemInHand(InteractionHand hand, PlatformItemStack stack) {
        if (stack instanceof NeoForgeItemStack item) {
            delegate.setItemInHand(NeoForgeHacks.hand(hand), item.delegate());
        }
    }

    @Override
    public void playItemBreakAnimation(InteractionHand hand) {
        delegate.onEquippedItemBroken(
                delegate.getItemInHand(NeoForgeHacks.hand(hand)).getItem(),
                NeoForgeHacks.slot(hand)
        );
    }

    @Override
    public PlatformInventory inventory() {
        return new NeoForgeInventory(delegate.getInventory());
    }

    @Override
    public void giveItem(PlatformItemStack stack) {
        if (stack instanceof NeoForgeItemStack(net.minecraft.world.item.ItemStack delegate1)) {
            delegate.addItem(delegate1);
        }
    }

    @Override
    public ClaimedKitsStorage getKitsStorage() {
        return delegate.getData(ModAttachments.CLAIMED_KITS_PROVIDER);
    }

    @Override
    public boolean hasPermissions(int level) {
        return delegate.hasPermissions(level);
    }

    @Override
    public void sendMessage(Component message) {
        delegate.sendSystemMessage(NeoForgeHacks.component(message));
    }
}
