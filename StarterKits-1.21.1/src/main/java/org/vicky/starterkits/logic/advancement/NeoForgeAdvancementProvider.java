package org.vicky.starterkits.logic.advancement;

import com.mojang.logging.LogUtils;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.ImpossibleTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jspecify.annotations.NonNull;
import org.vicky.core.starterkits.logic.achievement.PlatformAdvancementDefinition;
import org.vicky.core.starterkits.platform.ResourceId;
import org.vicky.starterkits.platform.NeoForgeHacks;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public final class NeoForgeAdvancementProvider
        implements AdvancementProvider.AdvancementGenerator {

    private final NeoForgeAdvancementRegistrar registrar;

    public NeoForgeAdvancementProvider(
            NeoForgeAdvancementRegistrar registrar
    ) {
        this.registrar = registrar;
    }

    @Override
    public void generate(HolderLookup.@NonNull Provider provider, @NonNull Consumer<AdvancementHolder> consumer, @NonNull ExistingFileHelper existingFileHelper) {
        Map<ResourceId, AdvancementHolder> holders = new HashMap<>();
        for (PlatformAdvancementDefinition definition
                : registrar.definitions()) {

            LogUtils.getLogger().info("Registering Advancement {}", definition.id());
            Advancement.Builder root = Advancement.Builder.advancement()
                    .display(
                            BuiltInRegistries.ITEM.get(ResourceLocation.parse(definition.icon().toString())), // Icon
                            NeoForgeHacks.component(definition.title()), // Title
                            NeoForgeHacks.component(definition.description()), // Description
                            ResourceLocation.parse(definition.background().toString()), // Tab background texture
                            switch (definition.frame()) {
                                case TASK -> AdvancementType.TASK;
                                case CHALLENGE -> AdvancementType.CHALLENGE;
                                case GOAL -> AdvancementType.GOAL;
                            },
                            definition.toast(),  // Show toast
                            definition.announce(),  // Announce to chat
                            definition.hidden()  // Hidden
                    );

            for (var criterion : definition.criteria()) {
                root.addCriterion(criterion, CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()));
            }
            if (definition.parent() != null) {
                if (holders.containsKey(definition.parent()))
                    root.parent(holders.get(definition.parent()));

                else root.parent(ResourceLocation.parse(definition.parent().toString()));
            }

            var saved = root.save(consumer, definition.id().toString());
            holders.put(definition.id(), saved);
        }
    }
}