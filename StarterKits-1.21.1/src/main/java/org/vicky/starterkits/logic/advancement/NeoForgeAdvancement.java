package org.vicky.starterkits.logic.advancement;

import org.vicky.core.starterkits.logic.achievement.PlatformAdvancement;
import org.vicky.core.starterkits.platform.ResourceId;

public record NeoForgeAdvancement(ResourceId id)
        implements PlatformAdvancement {
}