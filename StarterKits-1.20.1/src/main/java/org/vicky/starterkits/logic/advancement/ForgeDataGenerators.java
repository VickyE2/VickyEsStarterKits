package org.vicky.starterkits.logic.advancement;

import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.vicky.starterkits.StarterKits;

@Mod.EventBusSubscriber(
        modid = StarterKits.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD
)
public final class ForgeDataGenerators {

    @SubscribeEvent
    public static void gatherData(
            GatherDataEvent event
    ) {
        if (!event.includeServer()) {
            return;
        }

        event.getGenerator().addProvider(
                true,
                new ForgeAdvancementProvider(
                        event.getGenerator().getPackOutput(),
                        StarterKits.registrar
                )
        );
    }
}