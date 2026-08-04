package org.vicky.starterkits.init;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.vicky.starterkits.StarterKits;

import static org.vicky.starterkits.StarterKits.LOGGER;
import static org.vicky.starterkits.init.ModItems.KIT_CREATOR;
import static org.vicky.starterkits.init.ModItems.KIT_SELECTOR;

@Mod.EventBusSubscriber(modid = StarterKits.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModCreativeTabs {

    @SubscribeEvent
    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            LOGGER.debug("Adding Creative Tab Contents to Creative Mode");
            event.accept(KIT_SELECTOR.get());
            event.accept(KIT_CREATOR.get());
        }
    }
}