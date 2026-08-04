package org.vicky.core.starterkits.logic.achievement;

import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.items.StarterKitsItems;
import org.vicky.core.starterkits.platform.ResourceId;

import static org.vicky.core.starterkits.PlatformStarterKits.getInstance;

public final class StarterKitAdvancements {
    public static PlatformAdvancement BABY_STEPS;
    public static PlatformAdvancement RANDOM_KIT;
    public static PlatformAdvancement WELL_PREPARED;
    public static PlatformAdvancement FIRST_CREATION;

    public static void register(PlatformAdvancementRegistrar advancementRegistry) {

        getInstance().getLogger().info("Registering Starter Kit Advancements on Platform");
        getInstance().getLogger().info(StarterKitsItems.KIT_SELECTOR.getResourceId().toString());

        BABY_STEPS =
                advancementRegistry.register(
                        PlatformAdvancementDefinition.builder(new ResourceId(PlatformStarterKits.MOD_ID, "baby_steps"))
                                .announce()
                                .showToast()
                                .setFrame(AdvancementFrame.GOAL)
                                .setIcon(StarterKitsItems.KIT_SELECTOR.getResourceId())
                                .addCriteria("be_a_baby")
                                .build()
                );

        RANDOM_KIT =
                advancementRegistry.register(
                        PlatformAdvancementDefinition.builder(new ResourceId(PlatformStarterKits.MOD_ID, "random_kit"))
                                .announce()
                                .showToast()
                                .setFrame(AdvancementFrame.GOAL)
                                .setParent(BABY_STEPS.id())
                                .setIcon(new ResourceId("minecraft", "diamond"))
                                .addCriteria("become_one_with_gacha")
                                .build()
                );

        FIRST_CREATION =
                advancementRegistry.register(
                        PlatformAdvancementDefinition.builder(new ResourceId(PlatformStarterKits.MOD_ID, "first_creation"))
                                .announce()
                                .showToast()
                                .setFrame(AdvancementFrame.CHALLENGE)
                                .setParent(BABY_STEPS.id())
                                .setIcon(StarterKitsItems.KIT_CREATOR.getResourceId())
                                .addCriteria("open_kit_creation_menu")
                                .build()
                );

        WELL_PREPARED =
                advancementRegistry.register(
                        PlatformAdvancementDefinition.builder(new ResourceId(PlatformStarterKits.MOD_ID, "well_prepared"))
                                .announce()
                                .showToast()
                                .setFrame(AdvancementFrame.GOAL)
                                .setParent(BABY_STEPS.id())
                                .setIcon(new ResourceId("minecraft", "leather_chestplate"))
                                .addCriteria("claim_a_kit")
                                .build()
                );

    }
}