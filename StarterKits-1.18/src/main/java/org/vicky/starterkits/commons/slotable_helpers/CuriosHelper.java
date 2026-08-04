package org.vicky.starterkits.commons.slotable_helpers;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.Set;

public class CuriosHelper {

    /**
     * Safe entry point - will NEVER throw NoClassDefFoundError if Curios is missing.
     */
    public static boolean isPresent() {
        return ModList.get().isLoaded("curios");
    }

    public static boolean isCuriousSlot(String slot) {
        if (!isPresent()) return false;
        // Delegate to inner class so Curios classes are only loaded if ModList check succeeds
        return InternalHandler.isCuriousSlot(slot);
    }

    public static void giveToSlot(ServerPlayer player, String slot, ItemStack stack) {
        if (!isPresent()) return;
        // Delegate to inner class
        InternalHandler.giveToSlot(player, slot, stack);
    }

    public static Set<String> listAllSlots() {
        if (!isPresent()) return Set.of();
        // Delegate to inner class
        return InternalHandler.getAllSlots();
    }

    /**
     * Inner class isolated from JVM classloading until accessed.
     */
    private static class InternalHandler {

        private static Set<String> getAllSlots() {
            return CuriosApi.getSlotHelper().getSlotTypeIds();
        }

        private static boolean isCuriousSlot(String slot) {
            return CuriosApi.getSlotHelper().getSlotType(slot).isPresent();
        }

        private static void giveToSlot(ServerPlayer player, String slot, ItemStack stack) {
            CuriosApi.getCuriosHelper().getCuriosHandler(player).ifPresent(curiosItemHandler -> {
                curiosItemHandler.getStacksHandler(slot).ifPresent(slotHandler -> {
                    var formerTrinket = slotHandler.getStacks().getPreviousStackInSlot(slotHandler.getSlots() - 1);
                    slotHandler.getStacks().setStackInSlot(slotHandler.getSlots() - 1, stack);
                    player.addItem(formerTrinket);
                });
            });
        }
    }
}