package org.vicky.starterkits.platform;

import net.minecraftforge.common.ForgeConfigSpec;
import org.vicky.core.starterkits.config.platform.ConfigValue;

public record ForgeConfigValue<T>(ForgeConfigSpec.ConfigValue<T> configValue) implements ConfigValue<T> {

    @Override
    public T get() {
        return configValue.get();
    }

    @Override
    public void set(T value) {
        configValue.set(value);
    }
}
