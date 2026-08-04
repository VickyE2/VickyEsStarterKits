package org.vicky.starterkits.commons.slotable_helpers;

import net.minecraft.server.level.ServerPlayer;
import org.vicky.core.starterkits.commons.slotable_helpers.SlotHelper;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;
import org.vicky.core.starterkits.platform.player.PlatformPlayer;
import org.vicky.starterkits.platform.ForgeItemStack;
import org.vicky.starterkits.platform.ForgePlayer;

public class ForgeSlotHelper extends SlotHelper {
    @Override
    protected boolean giveToAdditionalSlots(PlatformPlayer platform, String slot, PlatformItemStack platformStack) {
        if (platform instanceof ForgePlayer player && platformStack instanceof ForgeItemStack stack) {
            if (CuriosHelper.isCuriousSlot(slot)) {
                CuriosHelper.giveToSlot(((ServerPlayer) player.delegate()), slot, stack.delegate());
                return true;
            }
        }

        return false;
    }

}
