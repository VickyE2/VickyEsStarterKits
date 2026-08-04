package org.vicky.starterkits.init;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.vicky.core.starterkits.items.StarterKitsItems;
import org.vicky.starterkits.StarterKits;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, StarterKits.MOD_ID);

    public static final RegistryObject<Item> KIT_SELECTOR = ITEMS.register(StarterKitsItems.KIT_SELECTOR.id(),
            () -> new PlatformRegisterItem(
                    StarterKitsItems.KIT_SELECTOR
            ));
    public static final RegistryObject<Item> KIT_CREATOR = ITEMS.register(StarterKitsItems.KIT_CREATOR.id(),
            () -> new PlatformRegisterItem(
                    StarterKitsItems.KIT_CREATOR
            ));
}
