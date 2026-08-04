package org.vicky.core.starterkits.platform.player;

import net.kyori.adventure.text.Component;
import org.vicky.core.starterkits.platform.item.InteractionHand;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;

import java.util.UUID;

public interface PlatformPlayer {

    UUID uuid();

    String name();

    PlatformRandom random();

    PlatformItemStack itemInHand(InteractionHand hand);

    void setItemInHand(InteractionHand hand, PlatformItemStack stack);

    void sendMessage(Component message);

    void playItemBreakAnimation(
            InteractionHand hand
    );

    PlatformInventory inventory();

    void giveItem(PlatformItemStack stack);

    ClaimedKitsStorage getKitsStorage();

    boolean hasPermissions(int level);

    static PlatformPlayer cast(Object item) {
        if (item instanceof PlatformPlayer platformPlayer) {
            return platformPlayer;
        }
        // If it's a Minecraft native ItemStack, wrap or convert it here:
        // return new MyPlatformItemStackWrapper((net.minecraft.world.item.ItemStack) item);
        throw new IllegalArgumentException("Cannot cast " + item + " to PlatformItemStack");
    }
}