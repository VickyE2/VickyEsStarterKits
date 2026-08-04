package org.vicky.starterkits.commons;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.vicky.core.starterkits.commons.ServerEvents;
import org.vicky.core.starterkits.logic.GiveSelectorMode;
import org.vicky.core.starterkits.platform.item.PlatformItemFactory;
import org.vicky.starterkits.config.PlatformStarterKitsConfig;
import org.vicky.starterkits.logic.ClaimedKitsProvider;
import org.vicky.starterkits.platform.ForgePlayer;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.vicky.starterkits.StarterKits.MOD_ID;
import static org.vicky.starterkits.init.ModItems.KIT_SELECTOR;


@Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeServerEvents {
    public static final ConcurrentMap<String, CompoundTag> STASH = new ConcurrentHashMap<>();
    private static final Logger LOGGER = LogManager.getLogger();
    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "claimed_kits");

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        player.getCapability(ClaimedKitsProvider.CLAIMED_KITS_CAPABILITY).ifPresent(store -> {
            CompoundTag nbt = store.saveNBT();
            STASH.put(player.getUUID().toString(), nbt);
            LOGGER.debug("Saved kits in STASH for {} - {}", player.getName().getString(), nbt);
        });
    }

    @SubscribeEvent
    public static void onAttachCapabilitiesPlayer(AttachCapabilitiesEvent<Entity> event) {
        if (!(event.getObject() instanceof Player player)) return;
        if (player.getLevel().isClientSide()) return;

        LOGGER.debug("Attaching Claimed Kits Capability to player with id {} and uuid {}", ID, event.getObject().getUUID());
        event.addCapability(ID, new ClaimedKitsProvider());
    }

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
        LOGGER.debug("STASH keys before remove: {} - {}", STASH.keySet(), event.getOriginal().getUUID());
        CompoundTag stash = STASH.remove(event.getOriginal().getUUID().toString());
        if (stash != null) {
            LOGGER.debug("Restoring kits from STASH for {}", event.getOriginal().getName().getString());

            event.getEntity().getCapability(ClaimedKitsProvider.CLAIMED_KITS_CAPABILITY).ifPresent(newStore -> {
                newStore.loadNBT(stash);
                LOGGER.debug("Restored kits from old player on clone: {}", stash);
            });
        }

        if(event.isWasDeath()) {
            try {
                if (event.getEntity() instanceof ServerPlayer player)
                    ServerEvents.whenPlayerResurrects(new ForgePlayer(player),
                            new ForgePlayer(event.getOriginal()));
            } catch (PlatformItemFactory.InvalidItemException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @SubscribeEvent
    public static void onClientJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        try {
            org.vicky.core.starterkits.commons.ServerEvents.whenPlayerJoin(new ForgePlayer(player));
        } catch (PlatformItemFactory.InvalidItemException e) {
            throw new RuntimeException(e);
        }
    }
}
