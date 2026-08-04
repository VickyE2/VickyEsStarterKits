package org.vicky.starterkits.platform;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.vicky.core.starterkits.config.platform.ConfigValue;

public record NeoForgeConfigValue<T>(ModConfigSpec.ConfigValue<T> configValue) implements ConfigValue<T> {

    @Override
    public T get() {
        return configValue.get();
    }

    @Override
    public void set(T value) {
        configValue.set(value);
    }
}
