package org.vicky.core.starterkits.platform.item;

import net.kyori.adventure.text.Component;
import org.vicky.core.starterkits.PlatformStarterKits;
import org.vicky.core.starterkits.platform.ResourceId;

import java.util.List;

public record PlatformItemData(String id, boolean glowing, List<Component> tooltip, ItemAction action) {
    public ResourceId getResourceId() {
        return new ResourceId(PlatformStarterKits.MOD_ID, id);
    }
}