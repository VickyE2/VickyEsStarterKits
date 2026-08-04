package org.vicky.starterkits.commons;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.vicky.core.starterkits.commons.ServerEvents;
import org.vicky.core.starterkits.logic.GiveSelectorMode;
import org.vicky.core.starterkits.platform.item.PlatformItemFactory;
import org.vicky.starterkits.config.PlatformStarterKitsConfig;
import org.vicky.starterkits.platform.NeoForgePlayer;

import static org.vicky.core.starterkits.PlatformStarterKits.MOD_ID;
import static org.vicky.starterkits.init.ModItems.KIT_SELECTOR;


@EventBusSubscriber(modid = MOD_ID)
public class NeoForgeServerEvents {
    private static final Logger LOGGER = LogManager.getLogger();

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer)) return;
        if (!(PlatformStarterKitsConfig.COMMON.giveSelectorMode.get().equals(GiveSelectorMode.ON_DEATH) ||
                PlatformStarterKitsConfig.COMMON.giveSelectorMode.get().equals(GiveSelectorMode.ALWAYS) ||
                PlatformStarterKitsConfig.COMMON.giveSelectorMode.get().equals(GiveSelectorMode.ON_DEATH_NOT_CLAIMED))
        ) return;
        event.getDrops().removeIf(itemEntity -> KIT_SELECTOR.get() == itemEntity.getItem().getItem());
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.isWasDeath()) {
            try {
                if (event.getEntity() instanceof ServerPlayer player)
                    ServerEvents.whenPlayerResurrects(new NeoForgePlayer(player),
                            new NeoForgePlayer(event.getOriginal()));
            } catch (PlatformItemFactory.InvalidItemException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @SubscribeEvent
    public static void onClientJoin(PlayerEvent.PlayerLoggedInEvent event) {
        try {
            ServerEvents.whenPlayerJoin(new NeoForgePlayer(event.getEntity()));
        } catch (PlatformItemFactory.InvalidItemException e) {
            throw new RuntimeException(e);
        }
    }
}
