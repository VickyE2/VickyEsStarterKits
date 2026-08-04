package org.vicky.core.starterkits.commons;

import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.items.StarterKitsItems;
import org.vicky.core.starterkits.logic.GiveSelectorMode;
import org.vicky.core.starterkits.network.packets.KitListPacket;
import org.vicky.core.starterkits.network.packets.SyncClaimedKitsPacket;
import org.vicky.core.starterkits.network.packets.SyncConfigPacket;
import org.vicky.core.starterkits.platform.ResourceId;
import org.vicky.core.starterkits.platform.item.PlatformItemFactory;
import org.vicky.core.starterkits.platform.item.PlatformItemStack;
import org.vicky.core.starterkits.platform.player.PlatformPlayer;

import java.util.ArrayList;

import static org.vicky.core.starterkits.PlatformStarterKits.MOD_ID;
import static org.vicky.core.starterkits.PlatformStarterKits.getInstance;
import static org.vicky.core.starterkits.init.DefaultInits.makeKitSelectorItem;


public class ServerEvents {
    public static void whenPlayerJoin(PlatformPlayer player) throws PlatformItemFactory.InvalidItemException {
        getInstance().getKitManager().reloadKitsFromConfigFolder();
        getInstance().getLogger().info("Sending kits list to client manager...");
        var kits = getInstance().getKitManager().getAllKits();
        getInstance().network().sendToPlayer(
                player,
                new KitListPacket(new ArrayList<>(kits))
        );
        getInstance().network().sendToPlayer(
                player,
                new SyncConfigPacket(
                        getInstance().getConfig().common().kitSelectorItemName.get(),
                        getInstance().getConfig().common().kitSelectorItemLore.get(),
                        getInstance().getConfig().common().kitMaxUsages.get(),
                        getInstance().getConfig().common().kitIsSelectable.get(),
                        getInstance().getConfig().common().allowRollableKits.get(),
                        getInstance().getConfig().common().autoRollOnRightClick.get(),
                        getInstance().getConfig().common().allowInfiniteKits.get()
                )
        );

        var item = makeKitSelectorItem(
                new ResourceId(MOD_ID, "kit_selector"),
                getInstance().getConfig().common().kitSelectorItemName.get(),
                getInstance().getConfig().common().kitSelectorItemLore.get(),
                getInstance().getConfig().common().kitMaxUsages.get()
        );

        if (getInstance().getConfig().common().giveSelectorMode.get() == GiveSelectorMode.ALWAYS) {
            player.giveItem(item);
        } else if (getInstance().getConfig().common().giveSelectorMode.get() == GiveSelectorMode.ONCE || PlatformStarterKits.getInstance().getConfig().common().giveSelectorMode.get() == GiveSelectorMode.ON_DEATH) {
            player.getKitsStorage().with((storage) -> {
                if (!storage.hasGottenFirstJoinKit()) {
                    storage.setHasGottenFirstJoinKit(true);
                    player.giveItem(item);
                }
            });
        }

        player.getKitsStorage().with((storage) -> {
            var claimed = storage.getClaimedKits();
            getInstance().network().sendToPlayer(
                    player,
                    new SyncClaimedKitsPacket(new ArrayList<>(claimed))
            );
        });
    }

    public static void whenPlayerResurrects(PlatformPlayer player, PlatformPlayer previousPlayer) throws PlatformItemFactory.InvalidItemException {
        var item = makeKitSelectorItem(
                new ResourceId(MOD_ID, StarterKitsItems.KIT_SELECTOR.id()),
                PlatformStarterKits.getInstance().getConfig().common().kitSelectorItemName.get(),
                PlatformStarterKits.getInstance().getConfig().common().kitSelectorItemLore.get(),
                PlatformStarterKits.getInstance().getConfig().common().kitMaxUsages.get()
        );

        // ON_DEATH_NOT_CLAIMED: only give if they haven't rolled+claimed
        if (PlatformStarterKits.getInstance().getConfig().common().giveSelectorMode.get() == GiveSelectorMode.ON_DEATH_NOT_CLAIMED) {
            if (!previousPlayer.getKitsStorage().hasRolledOnceAndClaimed() && playerNotHasSelector(player)) {
                player.inventory().add(item);
            }
        }

        // ON_DEATH or ALWAYS (but for ONCE we do NOT enter here)
        else if (PlatformStarterKits.getInstance().getConfig().common().giveSelectorMode.get() == GiveSelectorMode.ON_DEATH
                || PlatformStarterKits.getInstance().getConfig().common().giveSelectorMode.get() == GiveSelectorMode.ALWAYS) {
            if (playerNotHasSelector(player)) {
                player.inventory().add(item);
            }
        }
    }

    public static void whenConfigChanged() {
        getInstance().network().sendToAll(
                new SyncConfigPacket(
                        getInstance().getConfig().common().kitSelectorItemName.get(),
                        getInstance().getConfig().common().kitSelectorItemLore.get(),
                        getInstance().getConfig().common().kitMaxUsages.get(),
                        getInstance().getConfig().common().kitIsSelectable.get(),
                        getInstance().getConfig().common().allowRollableKits.get(),
                        getInstance().getConfig().common().autoRollOnRightClick.get(),
                        getInstance().getConfig().common().allowInfiniteKits.get()
                )
        );
    }

    private static boolean playerNotHasSelector(PlatformPlayer player) {
        // Check both main inventory and offhand
        var KIT_SELECTOR = new ResourceId(MOD_ID, StarterKitsItems.KIT_SELECTOR.id());

        for (PlatformItemStack stack : player.inventory().contents()) {
            if (stack.key() == KIT_SELECTOR) return false;
        }
        for (PlatformItemStack stack : player.inventory().armor()) { // just in case
            if (stack.key() == KIT_SELECTOR) return false;
        }
        for (PlatformItemStack stack : player.inventory().offhand()) {
            if (stack.key() == KIT_SELECTOR) return false;
        }
        return true;
    }
}
