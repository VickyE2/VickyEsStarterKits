package org.vicky.core.starterkits.commons.slotable_helpers;

import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.client.ComponentUtil;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;
import org.vicky.core.starterkits.platform.player.PlatformPlayer;

// implement placing of objects in slots curios can be added
public abstract class SlotHelper {


    public final void giveToSlot(PlatformPlayer player, String slot,
                                 PlatformItemStack stack) {

        if (giveToAdditionalSlots(player, slot, stack)) return;

        switch (slot.toLowerCase()) {
            case "head", "helmet" -> {
                if (!player.inventory().armor().get(3).isEmpty()) {
                    player.giveItem(player.inventory().armor().get(3)); // give back old helmet
                }
                player.inventory().setArmor(3, stack);
            }
            case "chest", "chestplate" -> {
                if (!player.inventory().armor().get(2).isEmpty()) {
                    player.giveItem(player.inventory().armor().get(2)); // give back old helmet
                }
                player.inventory().setArmor(2, stack);
            }
            case "legs", "leggings" -> {
                if (!player.inventory().armor().get(1).isEmpty()) {
                    player.giveItem(player.inventory().armor().get(1)); // give back old helmet
                }
                player.inventory().setArmor(1, stack);
            }
            case "feet", "boots" -> {
                if (!player.inventory().armor().get(0).isEmpty()) {
                    player.giveItem(player.inventory().armor().get(0)); // give back old helmet
                }
                player.inventory().setArmor(0, stack);
            }
            case "offhand" -> {
                if (!player.inventory().offhand().get(0).isEmpty()) {
                    player.giveItem(player.inventory().offhand().get(0)); // give back old helmet
                }
                player.inventory().setOffHand(0, stack);
            }
            case "mainhand", "hand" -> {
                if (!player.inventory().getItem(player.inventory().selected()).isEmpty()) {
                    player.giveItem(player.inventory().getItem(player.inventory().selected())); // give back old helmet
                }
                player.inventory().setItem(player.inventory().selected(), stack);
            }
            default -> {
                player.sendMessage(ComponentUtil.createTranslated("translations.message.unknown_slot_vanilla", slot));
                PlatformStarterKits.getInstance().getLogger().warn("Unknown vanilla slot '{}'", slot);
                player.giveItem(stack);
            }
        }
    }

    protected abstract boolean giveToAdditionalSlots(PlatformPlayer player, String slot,
                                                     PlatformItemStack stack);
}
