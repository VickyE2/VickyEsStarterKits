package org.vicky.starterkits.commons.slotable_helpers;

import net.minecraft.server.level.ServerPlayer;
import org.vicky.core.starterkits.commons.slotable_helpers.SlotHelper;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;
import org.vicky.core.starterkits.platform.player.PlatformPlayer;
import org.vicky.starterkits.platform.NeoForgeItemStack;
import org.vicky.starterkits.platform.NeoForgePlayer;

public class NeoForgeSlotHelper extends SlotHelper {
    @Override
    protected boolean giveToAdditionalSlots(PlatformPlayer platform, String slot, PlatformItemStack platformStack) {
        if (platform instanceof NeoForgePlayer(
                net.minecraft.world.entity.player.Player delegate1
        ) && platformStack instanceof NeoForgeItemStack(
                net.minecraft.world.item.ItemStack delegate
        )) {
            if (CuriosHelper.isCuriousSlot(slot)) {
                CuriosHelper.giveToSlot(((ServerPlayer) delegate1), slot, delegate);
                return true;
            }
        }

        return false;
    }

}
