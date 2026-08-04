package org.vicky.starterkits.config;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.vicky.core.starterkits.PlatformStarterKits;

import static org.vicky.core.starterkits.commons.ServerEvents.whenConfigChanged;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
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