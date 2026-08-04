package org.vicky.starterkits.logic;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.vicky.core.starterkits.logic.StarterKitsCommands;

import static org.vicky.core.starterkits.PlatformStarterKits.MOD_ID;

@EventBusSubscriber(modid = MOD_ID)
public class CommandEvents {
    @SubscribeEvent
    public static void onCommandRegister(RegisterCommandsEvent event) {
        var dispatcher = event.getDispatcher();
        StarterKitsCommands.register(new NeoForgeCommandDispatcher(dispatcher));
    }
}