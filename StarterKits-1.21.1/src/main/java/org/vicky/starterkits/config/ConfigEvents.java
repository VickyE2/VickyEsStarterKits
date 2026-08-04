package org.vicky.starterkits.config;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import org.vicky.core.starterkits.PlatformStarterKits;

import static org.vicky.core.starterkits.PlatformStarterKits.MOD_ID;
import static org.vicky.core.starterkits.commons.ServerEvents.whenConfigChanged;

@EventBusSubscriber(modid = MOD_ID)
public class ConfigEvents {

    @SubscribeEvent
    public static void onConfigReload(ModConfigEvent.Reloading event) {
        ModConfig config = event.getConfig();

        if (config.getSpec() == PlatformStarterKitsConfig.COMMON_SPEC) {
            if (FMLEnvironment.dist.isDedicatedServer())
                whenConfigChanged();
            PlatformStarterKits.getInstance().getLogger().info("Common config reloaded!");
        }
    }

    @SubscribeEvent
    public static void onConfigLoading(ModConfigEvent.Loading event) {
        ModConfig config = event.getConfig();

        if (config.getSpec() == PlatformStarterKitsConfig.COMMON_SPEC) {
            // whenConfigChanged();
            PlatformStarterKits.getInstance().getLogger().info("Common config loaded!");
        }
    }
}