package org.vicky.starterkits.logic.advancement;

import net.minecraft.data.DataProvider;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import org.vicky.starterkits.Starterkits;

import java.util.List;

import static org.vicky.core.starterkits.PlatformStarterKits.MOD_ID;

@EventBusSubscriber(modid = MOD_ID)
public final class NeoForgeDataGenerators {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        event.getGenerator().addProvider(
                event.includeServer(),
                (DataProvider.Factory<AdvancementProvider>) output -> new AdvancementProvider(
                        output,
                        event.getLookupProvider(),
                        event.getExistingFileHelper(),
                        List.of(new NeoForgeAdvancementProvider(Starterkits.registrar))
                )
        );
    }
}