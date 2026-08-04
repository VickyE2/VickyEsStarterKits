package org.vicky.starterkits.logic.advancement;

import com.mojang.logging.LogUtils;
import org.vicky.core.starterkits.logic.achievement.PlatformAdvancement;
import org.vicky.core.starterkits.logic.achievement.PlatformAdvancementDefinition;
import org.vicky.core.starterkits.logic.achievement.PlatformAdvancementRegistrar;
import org.vicky.core.starterkits.platform.ResourceId;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class NeoForgeAdvancementRegistrar implements PlatformAdvancementRegistrar {

    private final Map<ResourceId, PlatformAdvancementDefinition> definitions =
            new LinkedHashMap<>();

    @Override
    public PlatformAdvancement register(
            PlatformAdvancementDefinition definition
    ) {
        ResourceId id = definition.id();

        if (definitions.putIfAbsent(id, definition) != null) {
            LogUtils.getLogger().warn("There is already a platform advancement with id {}", id);
        }

        return new NeoForgeAdvancement(id);
    }

    public Collection<PlatformAdvancementDefinition> definitions() {
        return Collections.unmodifiableCollection(definitions.values());
    }
}
