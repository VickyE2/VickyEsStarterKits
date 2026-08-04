package org.vicky.starterkits.logic;

import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.vicky.core.starterkits.logic.StarterKitsCommands;

import static org.vicky.starterkits.StarterKits.MOD_ID;

@Mod.EventBusSubscriber(modid = MOD_ID)
public class CommandEvents {
    @SubscribeEvent
    public static void onCommandRegister(RegisterCommandsEvent event) {
        var dispatcher = event.getDispatcher();
        StarterKitsCommands.register(new ForgeCommandDispatcher(dispatcher));
    }
}