package org.vicky.starterkits.init;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.vicky.core.starterkits.items.StarterKitsItems;

import static org.vicky.core.starterkits.PlatformStarterKits.MOD_ID;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

    public static final DeferredItem<Item> KIT_SELECTOR = ITEMS.register(StarterKitsItems.KIT_SELECTOR.id(),
            () -> new PlatformRegisterItem(
                    StarterKitsItems.KIT_SELECTOR
            ));
    public static final DeferredItem<Item> KIT_CREATOR = ITEMS.register(StarterKitsItems.KIT_CREATOR.id(),
            () -> new PlatformRegisterItem(
                    StarterKitsItems.KIT_CREATOR
            ));
}
