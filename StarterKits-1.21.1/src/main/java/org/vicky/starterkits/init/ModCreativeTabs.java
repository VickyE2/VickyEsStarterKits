package org.vicky.starterkits.init;

import com.mojang.logging.LogUtils;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

import static org.vicky.core.starterkits.PlatformStarterKits.MOD_ID;
import static org.vicky.starterkits.init.ModItems.KIT_CREATOR;
import static org.vicky.starterkits.init.ModItems.KIT_SELECTOR;

@EventBusSubscriber(modid = MOD_ID)
public class ModCreativeTabs {

    @SubscribeEvent
    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            LogUtils.getLogger().debug("Adding Creative Tab Contents to Creative Mode");
            event.accept(KIT_SELECTOR.get());
            event.accept(KIT_CREATOR.get());
        }
    }
}